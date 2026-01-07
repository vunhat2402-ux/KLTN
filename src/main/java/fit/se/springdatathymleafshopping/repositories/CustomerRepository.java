package fit.se.springdatathymleafshopping.repositories;

import fit.se.springdatathymleafshopping.entities.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Integer> {

    // Tìm khách hàng bằng email (Dùng khi check khách cũ/mới)
    Optional<Customer> findByEmail(String email);

    // Kiểm tra xem email đã tồn tại chưa
    boolean existsByEmail(String email);
}