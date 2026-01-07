package fit.se.springdatathymleafshopping.rest;

import fit.se.springdatathymleafshopping.entities.Booking;
import fit.se.springdatathymleafshopping.entities.BookingDetail;
import fit.se.springdatathymleafshopping.entities.Tour;
import fit.se.springdatathymleafshopping.repositories.BookingRepository;
import fit.se.springdatathymleafshopping.repositories.TourRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal; // Quan trọng để tính tiền
import java.time.LocalDateTime; // Quan trọng để lấy giờ
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/bookings")
public class BookingRestController {

    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private TourRepository tourRepository;

    @PostMapping("/create")
    public ResponseEntity<?> createBooking(@RequestBody Map<String, Object> payload) {
        try {
            // 1. Lấy dữ liệu từ App gửi lên
            Integer tourId = Integer.parseInt(payload.get("tourId").toString());
            String customerName = payload.get("fullName").toString();
            String customerPhone = payload.get("phone").toString();
            Integer adults = Integer.parseInt(payload.get("adults").toString());
            Integer children = Integer.parseInt(payload.get("children").toString());

            // 2. Tìm Tour
            Tour tour = tourRepository.findById(tourId)
                    .orElseThrow(() -> new RuntimeException("Tour không tồn tại!"));

            // 3. Tính tổng tiền (Dùng BigDecimal để không bị lỗi kiểu dữ liệu)
            // Giá vé người lớn
            BigDecimal price = tour.getPrice(); // tour.getPrice() trả về BigDecimal

            // Tính tiền: (Giá * Người lớn) + (Giá * 0.5 * Trẻ em)
            BigDecimal adultCost = price.multiply(new BigDecimal(adults));
            BigDecimal childCost = price.multiply(new BigDecimal("0.5")).multiply(new BigDecimal(children));
            BigDecimal total = adultCost.add(childCost);

            // 4. Tạo Booking (Đơn hàng)
            Booking booking = new Booking();
            booking.setBookingDate(LocalDateTime.now()); // Sửa LocalDate -> LocalDateTime
            booking.setStatus("PENDING");

            // Ép kiểu về Double nếu database của bạn lưu Double, hoặc giữ BigDecimal nếu Entity dùng BigDecimal
            // Ở đây tôi dùng phương án an toàn nhất: Set theo kiểu của Entity
            booking.setTotalPrice(total.doubleValue());

            // Lưu thông tin khách vào Notes (Nhớ làm Bước 1 thêm trường notes nhé)
            booking.setNotes("Khách: " + customerName + " - SĐT: " + customerPhone);

            // 5. Tạo Chi tiết đơn (BookingDetail)
            BookingDetail detail = new BookingDetail();
            detail.setTour(tour);
            detail.setBooking(booking);
            detail.setAdults(adults);
            detail.setChildren(children);
            detail.setPrice(total.doubleValue()); // Lưu giá chốt tại thời điểm đặt

            // Gắn chi tiết vào đơn và Lưu
            booking.setBookingDetails(List.of(detail));
            bookingRepository.save(booking);

            return ResponseEntity.ok(Map.of("message", "Đặt tour thành công!", "bookingId", booking.getId()));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}