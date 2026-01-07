package fit.se.springdatathymleafshopping.dtos;
import lombok.Data;

@Data
public class BookingRequestDTO {
    private Integer tourId;
    private String customerName;
    private String customerEmail;
    private Integer adults;
    private Integer children;
    private String paymentMethod;
}