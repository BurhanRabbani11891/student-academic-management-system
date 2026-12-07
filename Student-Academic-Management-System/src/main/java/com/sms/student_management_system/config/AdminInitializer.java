package com.sms.student_management_system.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminInitializer {
    @Bean
    ApplicationRunner initializeAdmin(JdbcTemplate jdbc, PasswordEncoder encoder) {
        return args -> {
            String password = System.getenv("INITIAL_ADMIN_PASSWORD");
            if (password == null || password.isBlank()) return;
            Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM users WHERE username = ?", Integer.class, "admin");
            if (count != null && count == 0) {
                jdbc.update("INSERT INTO users (username, password_hash, role, enabled) VALUES (?, ?, ?, ?)",
                    "admin", encoder.encode(password), "ADMIN", true);
                System.out.println("Initial Admin account created.");
            }
        };
    }
}
