package com.example.tasker.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Запрос на аутентификацию")
public class LoginRequest {

    @NotBlank
    @Schema(description = "Имя пользователя", example = "ivan_ivanov")
    private String username;

    @NotBlank
    @Schema(description = "Пароль", example = "Secret123!")
    private String password;
}