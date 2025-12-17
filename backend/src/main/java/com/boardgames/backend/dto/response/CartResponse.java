package com.boardgames.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO для ответа с информацией о товаре в корзине
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartResponse {

    private Long id;
    private GameResponse game;
    private Integer quantity;
    private BigDecimal totalPrice; // price * quantity
    private LocalDateTime createdAt;
}

