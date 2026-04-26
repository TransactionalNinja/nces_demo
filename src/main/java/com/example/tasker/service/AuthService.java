package com.example.tasker.service;

import com.example.tasker.model.auth.Role;
import com.example.tasker.model.auth.User;
import com.example.tasker.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.example.tasker.config.JwtUtils;

import com.example.tasker.auth.RegisterRequest;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    @Transactional
    public String register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            return "Не удалось создать аккаунт";
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            return "Не удалось создать аккаунт";
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.USER)
                .build();

        userRepository.save(user);
        return "Аккаунт успешно создан";
    }

    public String login(String username, String password) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        return jwtUtils.generateJwtToken(authentication);
    }
    @Transactional
    public String promoteToAdmin(Long userId) {
        Optional<User> user = userRepository.findById(userId);
        if(user.isEmpty()){
            return "Пользователь не найден";
        }

        User get = user.get();
        get.setRole(Role.ADMIN);
        userRepository.save(get);
        return "Пользователю повышены права";
    }
}
