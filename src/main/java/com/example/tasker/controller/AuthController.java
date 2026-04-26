package com.example.tasker.controller;

import com.example.tasker.auth.*;
import com.example.tasker.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Authentication", description = "Auth flow")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @Operation(summary = "Регистрация нового пользователя")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Пользователь создан",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = RegisterResponse.class))}),
            @ApiResponse(responseCode = "404", description = "Пользователь не может быть создан",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = RegisterResponse.class))})
    })
    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        String result = authService.register(request);
        return ResponseEntity.status(200).body(new RegisterResponse(result));
    }

    @Operation(summary = "Вход в систему и получение JWT")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Получен токен",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = LoginResponse.class))}),
            @ApiResponse(responseCode = "404", description = "Вход не удался")
    })
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        String token = authService.login(request.getUsername(), request.getPassword());
        return ResponseEntity.status(200).body(new LoginResponse(token));
    }

    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Пользователь стал админом"),
            @ApiResponse(responseCode = "404", description = "Пользователя не существует"),
            @ApiResponse(responseCode = "401", description = "Не авторизован как админ")
    })
    @Operation(summary = "Увеличение полномочий у пользователя")
    @PatchMapping("/promote/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MessageResponse> promoteToAdmin(@PathVariable Long userId) {
        String result = authService.promoteToAdmin(userId);
        return ResponseEntity.status(200).body(new MessageResponse(result));
    }
}
