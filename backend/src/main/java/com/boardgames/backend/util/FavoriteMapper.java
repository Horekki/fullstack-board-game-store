package com.boardgames.backend.util;

import com.boardgames.backend.dto.response.FavoriteResponse;
import com.boardgames.backend.dto.response.GameResponse;
import com.boardgames.backend.entity.Favorite;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Маппер для преобразования Favorite Entity в DTO
 */
@Component
public class FavoriteMapper {

    public static FavoriteResponse toResponse(Favorite favorite, GameResponse gameResponse) {
        if (favorite == null) {
            return null;
        }

        FavoriteResponse response = new FavoriteResponse();
        response.setId(favorite.getId());
        response.setGame(gameResponse);
        response.setCreatedAt(favorite.getCreatedAt());
        return response;
    }

    public static FavoriteResponse toResponse(Favorite favorite) {
        if (favorite == null || favorite.getGame() == null) {
            return null;
        }
        GameResponse gameResponse = GameMapper.toResponse(favorite.getGame());
        return toResponse(favorite, gameResponse);
    }

    public static List<FavoriteResponse> toResponseList(List<Favorite> favorites) {
        if (favorites == null) {
            return null;
        }
        return favorites.stream()
                .map(FavoriteMapper::toResponse)
                .collect(Collectors.toList());
    }
}

