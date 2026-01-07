package fit.se.springdatathymleafshopping.services;

import fit.se.springdatathymleafshopping.dtos.BookingRequestDTO;
import fit.se.springdatathymleafshopping.entities.*;
import fit.se.springdatathymleafshopping.repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {
    @Autowired private BookingRepository bookingRepo;
    @Autowired private TourRepository tourRepo;
    @Autowired private CustomerRepository customerRepo;
    @Autowired private BookingDetailRepository detailRepo;

    @Transactional
    public Booking bookTour(BookingRequestDTO req) {
        // 1. Kiểm tra Tour & Chỗ trống
        Tour tour = tourRepo.findById(req.getTourId())
                .orElseThrow(() -> new RuntimeException("Tour không tồn tại"));

        int totalGuest = req.getAdults() + req.getChildren();
        if (tour.getAvailableSlots() < totalGuest) {
            throw new RuntimeException("Chỉ còn " + tour.getAvailableSlots() + " chỗ!");
        }

        // 2. Xử lý khách hàng
        Customer customer = customerRepo.findByEmail(req.getCustomerEmail())
                .orElseGet(() -> {
                    Customer newCus = new Customer();
                    newCus.setName(req.getCustomerName());
                    newCus.setEmail(req.getCustomerEmail());
                    return customerRepo.save(newCus);
                });

        // 3. Tính tiền: Trẻ em giảm 30%
        double priceAdult = tour.getPrice().doubleValue();
        double priceChild = priceAdult * 0.7;
        double total = (priceAdult * req.getAdults()) + (priceChild * req.getChildren());

        // 4. Lưu Booking
        Booking booking = new Booking();
        booking.setCustomer(customer);
        booking.setTotalPrice(total);
        booking.setPaymentMethod(req.getPaymentMethod());
        Booking saved = bookingRepo.save(booking);

        // 5. Lưu chi tiết
        BookingDetail detail = new BookingDetail();
        detail.setBooking(saved);
        detail.setTour(tour);
        detail.setAdults(req.getAdults());
        detail.setChildren(req.getChildren());
        detail.setPrice(total);
        detailRepo.save(detail);

        // 6. Trừ chỗ trống (Update Inventory)
        tour.setAvailableSlots(tour.getAvailableSlots() - totalGuest);
        tourRepo.save(tour);

        return saved;
    }
}