package com.boardgames.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * DTO для обновления роли пользователя (для админа)
 */
@Data
public class UpdateUserRoleRequest {

    @NotBlank(message = "Роль обязательна")
    private String role; // "Пользователь" или "Администратор"
}

