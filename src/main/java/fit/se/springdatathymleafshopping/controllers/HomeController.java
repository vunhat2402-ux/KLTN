package fit.se.springdatathymleafshopping.controllers; // Sửa lại package của bạn

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String root() {
        // Chuyển hướng ngay lập tức vào trang Admin
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/home")
    public String home() {
        // Nếu lỡ có ai vào /home thì cũng đá về admin luôn
        return "redirect:/admin/dashboard";
    }
}