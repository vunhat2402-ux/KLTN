package fit.se.springdatathymleafshopping.controllers;

import fit.se.springdatathymleafshopping.entities.Booking;
import fit.se.springdatathymleafshopping.entities.Tour;
import fit.se.springdatathymleafshopping.repositories.BookingRepository;
import fit.se.springdatathymleafshopping.repositories.TourRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile; // <-- Import quan trọng

import java.io.IOException;
import java.nio.file.*;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private TourRepository tourRepository;

    @Autowired
    private BookingRepository bookingRepository; // (Để dùng cho dashboard nếu cần)

    // --- 1. DASHBOARD ---
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        // Thống kê số lượng
        model.addAttribute("totalTours", tourRepository.count());
        model.addAttribute("totalBookings", bookingRepository.count());
        model.addAttribute("totalRevenue", 15000000); // Tạm thời để số cứng hoặc query sum() từ DB sau

        // Lấy 5 đơn hàng mới nhất để hiện ở Dashboard (Cần thêm logic sort desc id)
        // Tạm thời lấy findAll, lát nữa dùng Thymeleaf cắt lấy 5 cái đầu
        model.addAttribute("recentBookings", bookingRepository.findAll());

        return "admin/dashboard";
    }
    // --- 2. FORM THÊM MỚI ---
    @GetMapping("/tours/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String showAddTourForm(Model model) {
        model.addAttribute("tour", new Tour());
        return "admin/tour-form";
    }

    // --- 3. FORM CHỈNH SỬA ---
    @GetMapping("/tours/edit/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String showEditTourForm(@PathVariable("id") Integer id, Model model) {
        Tour tour = tourRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid tour Id:" + id));
        model.addAttribute("tour", tour);
        return "admin/tour-form";
    }

    // --- 4. LƯU TOUR (XỬ LÝ ẢNH LOCAL) ---
    @PostMapping("/tours/save")
    @PreAuthorize("hasRole('ADMIN')")
    public String saveTour(@ModelAttribute("tour") Tour tour,
                           @RequestParam("imageFile") MultipartFile imageFile) throws IOException {

        // Nếu người dùng có chọn ảnh mới
        if (!imageFile.isEmpty()) {
            String fileName = imageFile.getOriginalFilename(); // Lấy tên file gốc (vd: hinh1.jpg)

            // 1. Lưu tên file vào Database
            tour.setImage(fileName);

            // 2. Lưu file vật lý vào thư mục uploads
            saveFileToLocal(imageFile, fileName);
        }
        // Nếu không chọn ảnh mới -> Giữ nguyên ảnh cũ (nhờ input hidden trong form)

        tourRepository.save(tour);
        return "redirect:/admin/tours";
    }

    // --- 5. XÓA TOUR ---
    @GetMapping("/tours/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteTour(@PathVariable("id") Integer id) {
        tourRepository.deleteById(id);
        return "redirect:/admin/tours";
    }

    // --- HÀM PHỤ TRỢ: LƯU FILE ---
    private void saveFileToLocal(MultipartFile file, String fileName) throws IOException {
        Path uploadPath = Paths.get("./uploads");
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath); // Tạo thư mục nếu chưa có
        }
        try {
            Path filePath = uploadPath.resolve(fileName);
            // Copy file đè lên nếu trùng tên
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ioe) {
            throw new IOException("Lỗi lưu file: " + fileName, ioe);
        }
    }
    @GetMapping("/tours")
    public String listTours(Model model, @Param("keyword") String keyword) {
        List<Tour> listTours;
        if (keyword != null) {
            // Nếu có từ khóa -> Tìm kiếm
            listTours = tourRepository.search(keyword);
        } else {
            // Nếu không -> Lấy hết
            listTours = tourRepository.findAll();
        }

        model.addAttribute("tours", listTours);
        model.addAttribute("keyword", keyword); // Để giữ lại chữ vừa gõ trên ô tìm kiếm
        return "admin/tour-list";
    }
    // --- 7. QUẢN LÝ BOOKING ---
    @GetMapping("/bookings")
    public String listBookings(Model model) {
        model.addAttribute("bookings", bookingRepository.findAll());
        return "admin/booking-list";
    }
    // --- XỬ LÝ HỦY ĐƠN (Logic thực tế) ---
    @GetMapping("/bookings/cancel/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')") // Staff cũng được hủy nếu khách gọi báo
    public String cancelBooking(@PathVariable("id") Integer id) {
        Booking booking = bookingRepository.findById(id).orElse(null);

        if (booking != null && !"CANCELLED".equals(booking.getStatus())) {
            // 1. Đổi trạng thái đơn hàng
            booking.setStatus("CANCELLED");
            bookingRepository.save(booking);

            // 2. LOGIC THỰC TẾ: Trả lại số chỗ (Slot) cho Tour
            // Lấy danh sách chi tiết (thường đơn tour chỉ có 1 tour, nhưng cứ lặp cho chắc)
            for (var detail : booking.getBookingDetails()) {
                Tour tour = detail.getTour();
                // Số người = Người lớn + Trẻ em (Logic của mình lúc tạo đơn)
                int quantityToReturn = detail.getAdults() + detail.getChildren();

                // Cộng lại vào kho
                tour.setAvailableSlots(tour.getAvailableSlots() + quantityToReturn);
                tourRepository.save(tour);
            }
        }
        return "redirect:/admin/bookings";
    }
}