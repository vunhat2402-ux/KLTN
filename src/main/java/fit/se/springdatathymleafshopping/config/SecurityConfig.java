package fit.se.springdatathymleafshopping.config;

import fit.se.springdatathymleafshopping.services.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.factory.PasswordEncoderFactories; // <-- Nhớ Import cái này
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests((requests) -> requests
                        // 1. MỞ CỬA CHO CÁC TRANG NÀY (Quan trọng)
                        .requestMatchers("/login", "/register", "/error", "/css/**", "/js/**", "/images/**", "/uploads/**", "/api/**").permitAll()

                        // 2. CÁC TRANG ADMIN CẦN QUYỀN
                        .requestMatchers("/admin/**").hasAnyAuthority("ADMIN", "STAFF", "ROLE_ADMIN", "ROLE_STAFF")

                        // 3. CÁC TRANG KHÁC PHẢI ĐĂNG NHẬP
                        .anyRequest().authenticated()
                )
                .formLogin((form) -> form
                        .loginPage("/login")             // Đường dẫn tới LoginController
                        .loginProcessingUrl("/login")    // Link submit form (trùng với action trong HTML)
                        .defaultSuccessUrl("/admin/dashboard", true) // Đăng nhập xong vào đây
                        .failureUrl("/login?error=true") // Sai pass thì về đây
                        .permitAll()
                )
                .logout((logout) -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .csrf(csrf -> csrf.disable()); // Tắt CSRF để dễ test

        return http.build();
    }
}