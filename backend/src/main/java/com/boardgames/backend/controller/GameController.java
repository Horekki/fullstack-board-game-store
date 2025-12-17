package com.boardgames.backend.controller;

import com.boardgames.backend.dto.request.GameFilterRequest;
import com.boardgames.backend.dto.request.GameRequest;
import com.boardgames.backend.dto.response.GameResponse;
import com.boardgames.backend.service.GameService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST контроллер для работы с играми
 */
@RestController
@RequestMapping("/api/games")
public class GameController {

    @Autowired
    private GameService gameService;

    /**
     * Получить все игры с пагинацией
     * GET /api/games?page=0&size=20
     */
    @GetMapping
    public ResponseEntity<Page<GameResponse>> getAllGames(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<GameResponse> games = gameService.getAllGames(page, size);
        return ResponseEntity.ok(games);
    }

    /**
     * Получить игру по ID
     * GET /api/games/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<GameResponse> getGameById(@PathVariable Long id) {
        GameResponse game = gameService.getGameById(id);
        return ResponseEntity.ok(game);
    }

    /**
     * Поиск и фильтрация игр
     * POST /api/games/search
     */
    @PostMapping("/search")
    public ResponseEntity<Page<GameResponse>> searchAndFilterGames(@RequestBody GameFilterRequest filterRequest) {
        Page<GameResponse> games = gameService.searchAndFilterGames(filterRequest);
        return ResponseEntity.ok(games);
    }

    /**
     * Создать новую игру (только для админа)
     * POST /api/games
     */
    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_Администратор')")
    public ResponseEntity<GameResponse> createGame(@Valid @RequestBody GameRequest request) {
        GameResponse game = gameService.createGame(request);
        return new ResponseEntity<>(game, HttpStatus.CREATED);
    }

    /**
     * Обновить игру (только для админа)
     * PUT /api/games/{id}
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_Администратор')")
    public ResponseEntity<GameResponse> updateGame(
            @PathVariable Long id,
            @Valid @RequestBody GameRequest request) {
        GameResponse game = gameService.updateGame(id, request);
        return ResponseEntity.ok(game);
    }

    /**
     * Удалить игру (только для админа)
     * DELETE /api/games/{id}
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_Администратор')")
    public ResponseEntity<Void> deleteGame(@PathVariable Long id) {
        gameService.deleteGame(id);
        return ResponseEntity.noContent().build();
    }
}

