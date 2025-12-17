package com.boardgames.backend.dto.request;

import com.boardgames.backend.util.ValidPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO для запроса регистрации
 * BR-01: Уникальный email и username
 * BR-02: Пароль минимум 8 символов, верхний и нижний регистр
 */
@Data
public class RegisterRequest {

    @NotBlank(message = "Email обязателен")
    @Email(message = "Email должен быть валидным")
    private String email;

    @NotBlank(message = "Имя пользователя обязательно")
    @Size(max = 30, message = "Имя пользователя не должно превышать 30 символов")
    private String username;

    @NotBlank(message = "Пароль обязателен")
    @ValidPassword
    private String password;

    @NotBlank(message = "Подтверждение пароля обязательно")
    private String confirmPassword;
}

