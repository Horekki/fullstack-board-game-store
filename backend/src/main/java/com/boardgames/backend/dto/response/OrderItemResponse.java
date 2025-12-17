package com.boardgames.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO для ответа с информацией о позиции заказа
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemResponse {

    private Long id;
    private GameResponse game;
    private Integer quantity;
    private BigDecimal priceAtPurchase;
    private BigDecimal totalPrice; // priceAtPurchase * quantity
}

