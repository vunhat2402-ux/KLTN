package fit.se.springdatathymleafshopping.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "bookings")
@Data
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private LocalDateTime bookingDate; // Ngày đặt

    private Double totalPrice; // Tổng tiền

    private String status; // PENDING, CONFIRMED, CANCELLED
    private String paymentMethod; // CASH, VNPAY

    @ManyToOne
    @JoinColumn(name = "customer_id")
    @JsonIgnore
    private Customer customer;

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL)
    @ToString.Exclude
    private List<BookingDetail> bookingDetails;
    @Column(length = 500)
    private String notes;

    @PrePersist
    public void prePersist() {
        this.bookingDate = LocalDateTime.now();
        if (this.status == null) this.status = "PENDING";
    }
}