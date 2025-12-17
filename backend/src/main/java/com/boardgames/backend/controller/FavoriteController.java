package com.boardgames.backend.controller;

import com.boardgames.backend.dto.response.FavoriteResponse;
import com.boardgames.backend.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST контроллер для работы с избранным
 */
@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    /**
     * Получить все избранные игры текущего пользователя
     * GET /api/favorites
     */
    @GetMapping
    public ResponseEntity<List<FavoriteResponse>> getFavorites() {
        List<FavoriteResponse> favorites = favoriteService.getFavorites();
        return ResponseEntity.ok(favorites);
    }

    /**
     * Добавить игру в избранное
     * POST /api/favorites/{gameId}
     */
    @PostMapping("/{gameId}")
    public ResponseEntity<FavoriteResponse> addToFavorites(@PathVariable Long gameId) {
        FavoriteResponse favorite = favoriteService.addToFavorites(gameId);
        return new ResponseEntity<>(favorite, HttpStatus.CREATED);
    }

    /**
     * Удалить игру из избранного
     * DELETE /api/favorites/{gameId}
     */
    @DeleteMapping("/{gameId}")
    public ResponseEntity<Void> removeFromFavorites(@PathVariable Long gameId) {
        favoriteService.removeFromFavorites(gameId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Проверить, добавлена ли игра в избранное
     * GET /api/favorites/check/{gameId}
     */
    @GetMapping("/check/{gameId}")
    public ResponseEntity<Map<String, Boolean>> isFavorite(@PathVariable Long gameId) {
        boolean isFavorite = favoriteService.isFavorite(gameId);
        return ResponseEntity.ok(Map.of("isFavorite", isFavorite));
    }
}

