package com.example.tasker.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Запрос на регистрацию нового пользователя")
public class RegisterRequest {

    @NotBlank
    @Schema(description = "Уникальное имя пользователя", example = "ivan_ivanov", minLength = 3, maxLength = 20)
    private String username;

    @NotBlank
    @Email
    @Schema(description = "Электронная почта", example = "ivan@example.com")
    private String email;

    @NotBlank
    @Schema(description = "Пароль", example = "Secret123!", minLength = 6)
    private String password;
}