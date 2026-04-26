package com.example.tasker.config;

import com.example.tasker.model.auth.Role;
import com.example.tasker.model.auth.User;
import com.example.tasker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


    @Value("${app.admin.username}")
    private String username;

    @Value("${app.admin.password}")
    private String password;


    @Override
    public void run(String... args) {
        if (!userRepository.existsByUsername(username)) {
            User admin = User.builder()
                    .username(username)
                    .email("admin@example.com")
//                    .password(passwordEncoder.encode(password))
                    .password(password)
                    .role(Role.ADMIN)
                    .build();

            userRepository.save(admin);
        }
    }
}
