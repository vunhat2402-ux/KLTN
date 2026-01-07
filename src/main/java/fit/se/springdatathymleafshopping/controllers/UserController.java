package fit.se.springdatathymleafshopping.controllers;

import fit.se.springdatathymleafshopping.entities.Role;
import fit.se.springdatathymleafshopping.entities.User;
import fit.se.springdatathymleafshopping.repositories.RoleRepository;
import fit.se.springdatathymleafshopping.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;

@Controller
@RequestMapping("/admin/users")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository; // Để gán quyền

    @Autowired
    private PasswordEncoder passwordEncoder; // Để mã hóa mật khẩu

    // 1. DANH SÁCH NHÂN VIÊN
    @GetMapping("")
    public String listUsers(Model model) {
        model.addAttribute("users", userRepository.findAll());
        return "admin/user-list";
    }

    // 2. HIỆN FORM THÊM MỚI
    @GetMapping("/add")
    public String showAddUserForm(Model model) {
        model.addAttribute("user", new User());
        // Lấy danh sách Role để chọn (ADMIN/STAFF)
        model.addAttribute("listRoles", roleRepository.findAll());
        return "admin/user-form";
    }

    // 3. LƯU NHÂN VIÊN
    @PostMapping("/save")
    public String saveUser(@ModelAttribute("user") User user, @RequestParam("roleId") Integer roleId) {
        // Mã hóa mật khẩu trước khi lưu
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Tìm Role theo ID từ form gửi lên
        Role role = roleRepository.findById(roleId).orElse(null);
        if (role != null) {
            user.setRoles(new HashSet<>(Collections.singletonList(role))); // Gán quyền
        }

        userRepository.save(user);
        return "redirect:/admin/users";
    }

    // 4. XÓA NHÂN VIÊN
    // Lưu ý: Kiểm tra ID của bạn là Long hay Integer để sửa chỗ này cho khớp
    @GetMapping("/delete/{id}")
    public String deleteUser(@PathVariable("id") Integer id) {
        userRepository.deleteById(id);
        return "redirect:/admin/users";
    }
}