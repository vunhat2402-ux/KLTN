package fit.se.springdatathymleafshopping.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.util.HashSet;
import java.util.Set;

@Entity
@Data
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // 1. Thêm Email (Tên đăng nhập)
    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    // 2. Quan hệ với Role (Chỉ khai báo 1 lần duy nhất ở đây)
    @ManyToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinTable(
            name = "users_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();

    // Hàm phụ trợ để thêm quyền
    public void addRole(Role role) {
        this.roles.add(role);
    }
}