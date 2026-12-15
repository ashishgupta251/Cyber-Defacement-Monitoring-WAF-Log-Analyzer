package com.ashish.defacementmonitor.config;

import com.ashish.defacementmonitor.entity.User;
import com.ashish.defacementmonitor.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.findByUsername("admin").isEmpty()) {
            User user = new User();
            user.setUsername("admin");
            user.setEmail("admin@aegis.local");
            user.setPassword(passwordEncoder.encode("admin123"));
            user.setRole("USER");
            userRepository.save(user);
            System.out.println("✅ Default user created: admin / admin123");
        } else {
            System.out.println("Default user already exists, skipping seed.");
        }
    }
}
