package com.jewellery.config;

import com.jewellery.model.User;
import com.jewellery.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner initDatabase(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder) {
        return args -> {
            System.out.println("--- DATA SEEDER STARTING ---");
            // Reset Admin
            User admin = userRepository.findByUsername("admin").orElse(new User());
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole("ADMIN");
            admin.setActive(true);
            User savedAdmin = userRepository.save(admin);
            System.out.println("ADMIN User Reset: username=admin, password=admin123, id=" + savedAdmin.getId());

            // Reset Staff
            User staff = userRepository.findByUsername("staff").orElse(new User());
            staff.setUsername("staff");
            staff.setPassword(passwordEncoder.encode("staff123"));
            staff.setRole("STAFF");
            staff.setActive(true);
            User savedStaff = userRepository.save(staff);
            System.out.println("STAFF User Reset: username=staff, password=staff123, id=" + savedStaff.getId());
        };
    }
}
