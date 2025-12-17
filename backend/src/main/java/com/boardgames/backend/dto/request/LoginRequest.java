package com.boardgames.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * DTO для запроса входа
 * Вход по email или username
 */
@Data
public class LoginRequest {

    @NotBlank(message = "Email или имя пользователя обязательны")
    private String emailOrUsername;

    @NotBlank(message = "Пароль обязателен")
    private String password;
}

