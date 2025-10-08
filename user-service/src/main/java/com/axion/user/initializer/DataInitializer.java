package com.axion.user.initializer;

import com.axion.common.enums.UserRole;
import com.axion.common.enums.UserStatus;
import com.axion.user.model.User;
import com.axion.user.repository.UserRepository;
import com.axion.user.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

// Mostly AI Generated

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner init(UserRepository userRepository,
                           UserService userService,
                           PasswordEncoder passwordEncoder) {
        return args -> {

            System.out.println("Running DataInitializer...");

            // Admin
            if (userRepository.findByEmail("admin@axion.com").isEmpty()) {
                User admin = new User();
                admin.setEmail("admin@axion.com");
                admin.setFullName("Axion Admin");
                admin.setNormalizedName("axionadmin");
                admin.setUserRole(UserRole.ADMIN);
                admin.setStatus(UserStatus.ACTIVE);
                admin.setPassword(passwordEncoder.encode("12345"));
                admin.setCreatedBy(UserService.SYSTEM_USER_ID);
                admin.setUpdatedBy(UserService.SYSTEM_USER_ID);
                userRepository.save(admin);
            }

            // Default user 1
            if (userRepository.findByEmail("user1@axion.com").isEmpty()) {
                User user1 = new User();
                user1.setEmail("user1@axion.com");
                user1.setFullName("User One");
                user1.setNormalizedName("userone");
                user1.setUserRole(UserRole.USER);
                user1.setStatus(UserStatus.ACTIVE);
                user1.setPassword(passwordEncoder.encode("user123"));
                user1.setCreatedBy(UserService.SYSTEM_USER_ID);
                user1.setUpdatedBy(UserService.SYSTEM_USER_ID);
                userRepository.save(user1);
            }

            // Default user 2
            if (userRepository.findByEmail("user2@axion.com").isEmpty()) {
                User user2 = new User();
                user2.setEmail("user2@axion.com");
                user2.setFullName("User Two");
                user2.setNormalizedName("usertwo");
                user2.setUserRole(UserRole.USER);
                user2.setStatus(UserStatus.ACTIVE);
                user2.setPassword(passwordEncoder.encode("user123"));
                user2.setCreatedBy(UserService.SYSTEM_USER_ID);
                user2.setUpdatedBy(UserService.SYSTEM_USER_ID);
                userRepository.save(user2);
            }
        };
    }
}
