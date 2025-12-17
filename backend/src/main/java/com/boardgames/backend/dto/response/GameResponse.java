package com.boardgames.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO для ответа с информацией об игре
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GameResponse {

    private Long id;
    private String name;
    private String description;
    private String imageUrl;
    private BigDecimal price;
    private Integer stock;
    private Boolean isAvailable; // true если stock > 0
    private Integer minAge;
    private Integer minPlayers;
    private Integer maxPlayers;
    private String publisher;
    private String difficultyLevel;
    private List<CategoryResponse> categories;
    private Double averageRating; // Средний рейтинг из отзывов
    private Integer reviewCount; // Количество отзывов
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

