package com.faunatracker.fauna.config;

import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.faunatracker.fauna.model.Role;
import com.faunatracker.fauna.model.User;
import com.faunatracker.fauna.repository.RoleRepository;
import com.faunatracker.fauna.repository.UserRepository;



@Configuration
public class StartupConfig {
    
    @Bean
    CommandLineRunner init(RoleRepository roleRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            Role adminRole = new Role();
            adminRole.setName("ROLE_ADMIN");
            Role userRole = new Role();
            userRole.setName("ROLE_USER");

            if (roleRepository.count() == 0) {
                roleRepository.save(adminRole);
                roleRepository.save(userRole);
            }

            if (userRepository.count() == 0) {
                User adminUser = new User();
                adminUser.setUsername("admin");
                adminUser.setEmail("admin@example.com");
                adminUser.setPassword(passwordEncoder.encode("admin"));
                adminUser.setRoles(Set.of(adminRole));
                userRepository.save(adminUser);

                User regularUser = new User();
                regularUser.setUsername("user");
                regularUser.setEmail("user@example.com");
                regularUser.setPassword(passwordEncoder.encode("user"));
                regularUser.setRoles(Set.of(userRole));
                userRepository.save(regularUser);
            }
        };
    }
}
