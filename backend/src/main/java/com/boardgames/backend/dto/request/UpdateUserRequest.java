package com.boardgames.backend.dto.request;

import com.boardgames.backend.util.ValidPassword;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO для обновления данных пользователя
 * Управление аккаунтом: смена ника, пароля
 */
@Data
public class UpdateUserRequest {

    @Size(max = 30, message = "Имя пользователя не должно превышать 30 символов")
    private String username;

    @ValidPassword
    private String password;

    private String confirmPassword;
}

