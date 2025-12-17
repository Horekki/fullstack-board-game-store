package com.boardgames.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO для ответа с информацией об отзыве
 * BR-09: Отзыв содержит текст и оценку от 1 до 5
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReviewResponse {

    private Long id;
    private UserResponse user;
    private GameResponse game;
    private Integer rating;
    private String text;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

