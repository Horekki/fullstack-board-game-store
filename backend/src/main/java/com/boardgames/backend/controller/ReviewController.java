package com.boardgames.backend.controller;

import com.boardgames.backend.dto.request.CreateReviewRequest;
import com.boardgames.backend.dto.response.ReviewResponse;
import com.boardgames.backend.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST контроллер для работы с отзывами
 */
@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    /**
     * Получить все отзывы на игру с пагинацией
     * GET /api/reviews/game/{gameId}?page=0&size=10
     */
    @GetMapping("/game/{gameId}")
    public ResponseEntity<Page<ReviewResponse>> getReviewsByGameId(
            @PathVariable Long gameId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ReviewResponse> reviews = reviewService.getReviewsByGameId(gameId, page, size);
        return ResponseEntity.ok(reviews);
    }

    /**
     * Получить отзыв по ID
     * GET /api/reviews/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ReviewResponse> getReviewById(@PathVariable Long id) {
        ReviewResponse review = reviewService.getReviewById(id);
        return ResponseEntity.ok(review);
    }

    /**
     * Получить свой отзыв на игру
     * GET /api/reviews/my/game/{gameId}
     */
    @GetMapping("/my/game/{gameId}")
    public ResponseEntity<ReviewResponse> getMyReviewForGame(@PathVariable Long gameId) {
        ReviewResponse review = reviewService.getMyReviewForGame(gameId);
        if (review == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(review);
    }

    /**
     * Создать отзыв на игру
     * POST /api/reviews/game/{gameId}
     */
    @PostMapping("/game/{gameId}")
    public ResponseEntity<ReviewResponse> createReview(
            @PathVariable Long gameId,
            @Valid @RequestBody CreateReviewRequest request) {
        ReviewResponse review = reviewService.createReview(gameId, request);
        return new ResponseEntity<>(review, HttpStatus.CREATED);
    }

    /**
     * Обновить отзыв
     * PUT /api/reviews/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<ReviewResponse> updateReview(
            @PathVariable Long id,
            @Valid @RequestBody CreateReviewRequest request) {
        ReviewResponse review = reviewService.updateReview(id, request);
        return ResponseEntity.ok(review);
    }

    /**
     * Удалить отзыв
     * DELETE /api/reviews/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReview(@PathVariable Long id) {
        reviewService.deleteReview(id);
        return ResponseEntity.noContent().build();
    }
}

