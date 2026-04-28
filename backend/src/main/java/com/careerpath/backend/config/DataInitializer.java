package com.careerpath.backend.config;

import com.careerpath.backend.entity.Role;
import com.careerpath.backend.entity.Status;
import com.careerpath.backend.entity.User;
import com.careerpath.backend.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = Logger.getLogger(DataInitializer.class.getName());

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // Create default admin if it doesn't exist
        String adminEmail = "admin@careerpath.com";

        if (!userRepository.existsByEmail(adminEmail)) {
            User admin = User.builder()
                    .name("Admin")
                    .email(adminEmail)
                    .password(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .status(Status.APPROVED)
                    .build();

            userRepository.save(admin);
            log.info("✅ Default admin account created: admin@careerpath.com / admin123");
        } else {
            log.info("ℹ️ Default admin account already exists.");
        }
    }
}
