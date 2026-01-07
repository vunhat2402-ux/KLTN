package fit.se.springdatathymleafshopping.entities;

import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;
import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "tours")
@Data
public class Tour {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name; // Tên Tour

    private BigDecimal price; // Giá vé cơ bản (Người lớn)

    private String image; // Ảnh bìa

    // --- NGHIỆP VỤ DU LỊCH ---
    private String destination; // Địa điểm (Đà Nẵng, Sapa...)
    private String duration;    // Thời gian (3N2Đ)

    @Column(columnDefinition = "TEXT")
    private String itinerary;   // Lịch trình chi tiết

    private Integer availableSlots; // Số chỗ còn nhận khách
    @Column(length = 2000) // Cho độ dài lớn chút để viết mô tả dài
    private String description;

    private String transport; // Máy bay, Xe khách...
    // ------------------------------------------
    @Column(columnDefinition = "TEXT") // Cho phép lưu văn bản dài
    private String gallery; // Lưu nhiều link ảnh, mỗi link 1 dòng

    @OneToMany(mappedBy = "tour")
    @ToString.Exclude
    private List<BookingDetail> bookingDetails;
}