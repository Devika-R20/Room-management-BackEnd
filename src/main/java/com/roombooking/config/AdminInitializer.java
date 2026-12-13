package com.roombooking.config;

import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;

import com.roombooking.model.User;
import com.roombooking.model.enums.Role;
import com.roombooking.repository.UserRepository;

@Configuration
public class AdminInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.name:}")
    private String adminName;

    @Value("${app.admin.email:}")
    private String adminEmail;

    @Value("${app.admin.password:}")
    private String adminPassword;

    public AdminInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Bean
    public CommandLineRunner createInitialAdmin() {
        return args -> {
            if (!StringUtils.hasText(adminName)
                    || !StringUtils.hasText(adminEmail)
                    || !StringUtils.hasText(adminPassword)) {
                System.out.println("Initial admin not configured. Set ADMIN_NAME, ADMIN_EMAIL and ADMIN_PASSWORD.");
                return;
            }

            String normalizedEmail = adminEmail.trim().toLowerCase(Locale.ROOT);
            User admin = userRepository.findByEmail(normalizedEmail).orElseGet(User::new);

            boolean isNew = admin.getId() == null;
            admin.setName(adminName.trim());
            admin.setEmail(normalizedEmail);
            admin.setRole(Role.ADMIN);
            admin.setEnabled(true);

            // Keep the configured admin password in sync and always store its BCrypt hash.
            boolean updatePassword = isNew || !StringUtils.hasText(admin.getPasswordHash());
            if (!updatePassword) {
                try {
                    updatePassword = !passwordEncoder.matches(adminPassword, admin.getPasswordHash());
                } catch (IllegalArgumentException invalidStoredHash) {
                    updatePassword = true;
                }
            }
            if (updatePassword) {
                admin.setPasswordHash(passwordEncoder.encode(adminPassword));
            }

            userRepository.save(admin);
            System.out.println(isNew
                    ? "Initial admin created successfully."
                    : "Configured admin account verified and updated.");
        };
    }
}
