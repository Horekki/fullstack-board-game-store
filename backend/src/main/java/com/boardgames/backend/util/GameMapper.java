package com.boardgames.backend.util;

import com.boardgames.backend.dto.response.CategoryResponse;
import com.boardgames.backend.dto.response.GameResponse;
import com.boardgames.backend.entity.Game;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Маппер для преобразования Game Entity в DTO
 */
@Component
public class GameMapper {

    public static GameResponse toResponse(Game game, Double averageRating, Integer reviewCount) {
        if (game == null) {
            return null;
        }

        GameResponse response = new GameResponse();
        response.setId(game.getId());
        response.setName(game.getName());
        response.setDescription(game.getDescription());
        response.setImageUrl(game.getImageUrl());
        response.setPrice(game.getPrice());
        response.setStock(game.getStock());
        response.setIsAvailable(game.getStock() != null && game.getStock() > 0);
        response.setMinAge(game.getMinAge());
        response.setMinPlayers(game.getMinPlayers());
        response.setMaxPlayers(game.getMaxPlayers());
        response.setPublisher(game.getPublisher());
        response.setDifficultyLevel(game.getDifficultyLevel());
        response.setCreatedAt(game.getCreatedAt());
        response.setUpdatedAt(game.getUpdatedAt());

        // Маппинг категорий
        if (game.getCategories() != null && !game.getCategories().isEmpty()) {
            List<CategoryResponse> categories = game.getCategories().stream()
                    .filter(category -> category != null)
                    .map(CategoryMapper::toResponse)
                    .filter(categoryResponse -> categoryResponse != null)
                    .collect(Collectors.toList());
            response.setCategories(categories);
        } else {
            response.setCategories(List.of());
        }

        // Средний рейтинг и количество отзывов
        response.setAverageRating(averageRating);
        response.setReviewCount(reviewCount);

        return response;
    }

    public static GameResponse toResponse(Game game) {
        return toResponse(game, null, null);
    }

    public static List<GameResponse> toResponseList(List<Game> games) {
        if (games == null) {
            return null;
        }
        return games.stream()
                .map(GameMapper::toResponse)
                .collect(Collectors.toList());
    }
}

