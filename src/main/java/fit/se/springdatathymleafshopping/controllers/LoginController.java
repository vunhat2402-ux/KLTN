package fit.se.springdatathymleafshopping.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    // Đây là hàm giải cứu vòng lặp redirect
    @GetMapping("/login")
    public String showLoginForm() {
        return "admin/login"; // Trả về file login.html
    }

    // Thêm cái này để xử lý lỗi 403 (Không có quyền)
    @GetMapping("/403")
    public String accessDenied() {
        return "403"; // Bạn có thể tạo file 403.html sau
    }
}