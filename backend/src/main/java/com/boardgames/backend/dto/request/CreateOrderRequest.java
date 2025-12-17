package com.boardgames.backend.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * DTO для создания заказа
 * BR-08: Заказ связан с пользователем и содержит одну или несколько игр
 * Игры берутся из корзины пользователя
 */
@Data
public class CreateOrderRequest {

    @NotNull(message = "ID пункта выдачи обязателен")
    private Long pickupPointId;

    // Оплата: "Онлайн" (через Stripe) или "При получении" (наличные)
    // Если не указано, по умолчанию "При получении"
    private String paymentMethod = "При получении";
}

