package com.boardgames.backend.service;

import com.boardgames.backend.dto.request.CreateReviewRequest;
import com.boardgames.backend.dto.response.ReviewResponse;
import com.boardgames.backend.entity.Game;
import com.boardgames.backend.entity.Review;
import com.boardgames.backend.entity.User;
import com.boardgames.backend.exception.BadRequestException;
import com.boardgames.backend.exception.ResourceNotFoundException;
import com.boardgames.backend.exception.UnauthorizedException;
import com.boardgames.backend.repository.GameRepository;
import com.boardgames.backend.repository.ReviewRepository;
import com.boardgames.backend.repository.UserRepository;
import com.boardgames.backend.util.ReviewMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Сервис для работы с отзывами
 * BR-09: Отзыв содержит текст и оценку от 1 до 5
 * BR-10: Запрещено оставлять более одного отзыва о товаре
 */
@Service
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Получить текущего пользователя из Security Context
     */
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserDetails)) {
            throw new BadRequestException("Пользователь не аутентифицирован");
        }
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));
    }

    /**
     * Проверить, является ли пользователь админом
     */
    private boolean isAdmin(User user) {
        return user.getRole() == User.UserRole.Администратор;
    }

    /**
     * Получить все отзывы на игру с пагинацией
     */
    public Page<ReviewResponse> getReviewsByGameId(Long gameId, int page, int size) {
        if (!gameRepository.existsById(gameId)) {
            throw new ResourceNotFoundException("Игра не найдена с ID: " + gameId);
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<Review> reviews = reviewRepository.findByGameId(gameId, pageable);
        return reviews.map(ReviewMapper::toResponse);
    }

    /**
     * Получить отзыв по ID
     */
    public ReviewResponse getReviewById(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Отзыв не найден с ID: " + id));
        return ReviewMapper.toResponse(review);
    }

    /**
     * Создать отзыв на игру
     * BR-09: Рейтинг от 1 до 5
     * BR-10: Один отзыв на игру от пользователя
     */
    @Transactional
    public ReviewResponse createReview(Long gameId, CreateReviewRequest request) {
        User user = getCurrentUser();
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new ResourceNotFoundException("Игра не найдена с ID: " + gameId));

        // Проверка, не оставлен ли уже отзыв на эту игру
        if (reviewRepository.existsByUserAndGame(user, game)) {
            throw new BadRequestException("Вы уже оставили отзыв на эту игру");
        }

        Review review = new Review();
        review.setUser(user);
        review.setGame(game);
        review.setRating(request.getRating());
        review.setText(request.getText());

        review = reviewRepository.save(review);
        return ReviewMapper.toResponse(review);
    }

    /**
     * Обновить отзыв
     * Пользователь может обновить только свой отзыв
     */
    @Transactional
    public ReviewResponse updateReview(Long reviewId, CreateReviewRequest request) {
        User user = getCurrentUser();
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Отзыв не найден с ID: " + reviewId));

        // Проверка прав: пользователь может обновить только свой отзыв
        if (!review.getUser().getId().equals(user.getId()) && !isAdmin(user)) {
            throw new UnauthorizedException("Вы не можете обновить этот отзыв");
        }

        review.setRating(request.getRating());
        review.setText(request.getText());

        review = reviewRepository.save(review);
        return ReviewMapper.toResponse(review);
    }

    /**
     * Удалить отзыв
     * Пользователь может удалить только свой отзыв, админ - любой
     */
    @Transactional
    public void deleteReview(Long reviewId) {
        User user = getCurrentUser();
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Отзыв не найден с ID: " + reviewId));

        // Проверка прав: пользователь может удалить только свой отзыв, админ - любой
        if (!review.getUser().getId().equals(user.getId()) && !isAdmin(user)) {
            throw new UnauthorizedException("Вы не можете удалить этот отзыв");
        }

        reviewRepository.delete(review);
    }

    /**
     * Получить отзыв пользователя на игру
     */
    public ReviewResponse getMyReviewForGame(Long gameId) {
        User user = getCurrentUser();
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new ResourceNotFoundException("Игра не найдена с ID: " + gameId));

        Review review = reviewRepository.findByUserAndGame(user, game)
                .orElse(null);

        if (review == null) {
            return null;
        }

        return ReviewMapper.toResponse(review);
    }
}

