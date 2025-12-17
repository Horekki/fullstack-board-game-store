package com.boardgames.backend.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * DTO для добавления товара в корзину
 * BR-04: Нельзя добавить товар со статусом "Нет в наличии" (stock = 0)
 */
@Data
public class AddToCartRequest {

    @NotNull(message = "ID игры обязателен")
    private Long gameId;

    @NotNull(message = "Количество обязательно")
    @Min(value = 1, message = "Количество должно быть не менее 1")
    private Integer quantity;
}

