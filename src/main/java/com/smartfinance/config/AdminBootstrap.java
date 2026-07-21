package com.smartfinance.config;

import com.smartfinance.entity.Role;
import com.smartfinance.entity.User;
import com.smartfinance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class AdminBootstrap {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner initAdmin() {
        return args -> {

            String email = "admin@smartfinance.com";

            if (userRepository.findByEmail(email).isEmpty()) {

                User admin = User.builder()
                        .name("Administrador")
                        .email(email)
                        .password(passwordEncoder.encode("Admin@123"))
                        .role(Role.ADMIN)
                        .build();

                userRepository.save(admin);

                System.out.println("=====================================");
                System.out.println("Usuário administrador criado");
                System.out.println("Email: admin@smartfinance.com");
                System.out.println("Senha: Admin@123");
                System.out.println("=====================================");
            }
        };
    }
}