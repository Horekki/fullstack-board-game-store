package com.boardgames.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO для аналитики отзывов
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReviewAnalyticsResponse {

    private Long gameId;
    private String gameName;
    private Double averageRating; // Средний рейтинг
    private Long reviewCount; // Количество отзывов
}

