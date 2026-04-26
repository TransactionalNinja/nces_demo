package com.example.tasker.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Ответ на регистрацию нового пользователя")
public class RegisterResponse extends MessageResponse {
    public RegisterResponse(@NotBlank String message) {
        super(message);
    }
}