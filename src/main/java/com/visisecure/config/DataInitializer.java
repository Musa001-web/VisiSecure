package com.visisecure.config;

import com.visisecure.entity.Role;
import com.visisecure.entity.User;
import com.visisecure.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    @Profile("!test")
    public CommandLineRunner initializeData() {
        return args -> {
            // Create default SUPER_ADMIN if no users exist
            if (userRepository.count() == 0) {
                log.info("No users found. Creating default SUPER_ADMIN...");
                
                User superAdmin = User.builder()
                        .fullName("System Administrator")
                        .email("admin@visisecure.com")
                        .password(passwordEncoder.encode("admin123"))
                        .phone("+1234567890")
                        .role(Role.SUPER_ADMIN)
                        .build();
                
                userRepository.save(superAdmin);
                log.info("Default SUPER_ADMIN created: admin@visisecure.com / admin123");
            }
        };
    }
}
