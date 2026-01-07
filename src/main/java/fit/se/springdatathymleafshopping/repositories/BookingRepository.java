package fit.se.springdatathymleafshopping.repositories;

import fit.se.springdatathymleafshopping.entities.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Integer> {
    // Lịch sử đặt vé của khách hàng
    List<Booking> findByCustomerIdOrderByBookingDateDesc(Integer customerId);
}