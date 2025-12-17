package com.boardgames.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO для аналитики оплаты
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentAnalyticsResponse {

    private String paymentMethod; // "Онлайн" или "При получении"
    private Long orderCount; // Количество заказов
    private Long totalCount; // Общее количество заказов
    private Double percentage; // Процент от общего количества
}

