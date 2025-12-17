package com.boardgames.backend.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * DTO для создания/обновления отзыва
 * BR-09: Отзыв содержит текст и оценку от 1 до 5
 * BR-10: Запрещено оставлять более одного отзыва о товаре
 */
@Data
public class CreateReviewRequest {

    @NotNull(message = "Рейтинг обязателен")
    @Min(value = 1, message = "Рейтинг должен быть от 1 до 5")
    @Max(value = 5, message = "Рейтинг должен быть от 1 до 5")
    private Integer rating;

    private String text;
}

