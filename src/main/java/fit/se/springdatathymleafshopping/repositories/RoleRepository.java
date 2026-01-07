package fit.se.springdatathymleafshopping.repositories;

import fit.se.springdatathymleafshopping.entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Integer> {
    // Hàm tìm quyền theo tên (ví dụ tìm "ADMIN")
    Role findByName(String name);
}