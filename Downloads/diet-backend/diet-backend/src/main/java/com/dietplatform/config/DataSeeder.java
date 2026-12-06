package com.dietplatform.config;

import com.dietplatform.entity.Category;
import com.dietplatform.entity.Role;
import com.dietplatform.entity.User;
import com.dietplatform.repository.CategoryRepository;
import com.dietplatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/** Creates the first admin and a few diet categories so the app is usable right away. */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepo;
    private final CategoryRepository categoryRepo;
    private final PasswordEncoder encoder;

    @Value("${app.admin.name}")     private String adminName;
    @Value("${app.admin.email}")    private String adminEmail;
    @Value("${app.admin.password}") private String adminPassword;

    @Override
    public void run(String... args) {
        if (!userRepo.existsByRole(Role.ADMIN)) {
            User admin = new User();
            admin.setFullName(adminName);
            admin.setEmail(adminEmail.trim().toLowerCase());
            admin.setPassword(encoder.encode(adminPassword));
            admin.setRole(Role.ADMIN);
            userRepo.save(admin);
        }

        if (categoryRepo.count() == 0) {
            for (String name : List.of("Keto", "Vegan", "Low-carb", "High-protein", "Balanced")) {
                Category c = new Category();
                c.setName(name);
                categoryRepo.save(c);
            }
        }
    }
}
