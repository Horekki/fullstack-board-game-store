package com.boardgames.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * DTO для обновления статуса заказа (для админа)
 */
@Data
public class UpdateOrderStatusRequest {

    @NotBlank(message = "Статус заказа обязателен")
    private String status; // "В обработке", "Доставляется", "Готов", "Получен", "Отменен"
}

