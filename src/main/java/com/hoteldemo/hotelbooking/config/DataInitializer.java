package com.hoteldemo.hotelbooking.config;

import com.hoteldemo.hotelbooking.entity.User;
import com.hoteldemo.hotelbooking.enums.Role;
import com.hoteldemo.hotelbooking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Kiểm tra xem đã có admin chưa
        if (!userRepository.existsByRole(Role.ADMIN)) {
            User admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .fullName("Administrator")
                    .email("admin@hotel.com")
                    .phone("0123456789")
                    .role(Role.ADMIN)
                    .active(true)
                    .build();
            
            userRepository.save(admin);
            log.info("===========================================");
            log.info("Đã tạo tài khoản Admin mặc định:");
            log.info("Username: admin");
            log.info("Password: admin123");
            log.info("Vui lòng đổi mật khẩu sau khi đăng nhập!");
            log.info("===========================================");
        } else {
            log.info("Admin đã tồn tại, bỏ qua khởi tạo.");
        }
    }
}
