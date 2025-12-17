package com.boardgames.backend.repository;

import com.boardgames.backend.entity.Game;
import com.boardgames.backend.entity.Review;
import com.boardgames.backend.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    
    // Получить все отзывы на игру
    List<Review> findByGame(Game game);
    
    // Получить все отзывы на игру по ID
    List<Review> findByGameId(Long gameId);
    
    // Получить все отзывы на игру с пагинацией
    Page<Review> findByGameId(Long gameId, Pageable pageable);
    
    // Получить все отзывы пользователя
    List<Review> findByUser(User user);
    
    // Получить все отзывы пользователя по ID
    List<Review> findByUserId(Long userId);
    
    // Найти отзыв пользователя на конкретную игру
    Optional<Review> findByUserAndGame(User user, Game game);
    
    // Найти отзыв пользователя на конкретную игру по ID
    Optional<Review> findByUserIdAndGameId(Long userId, Long gameId);
    
    // Проверить, существует ли отзыв пользователя на игру
    boolean existsByUserAndGame(User user, Game game);
    
    // Получить отзывы по рейтингу
    List<Review> findByRating(Integer rating);
    
    // Получить отзывы на игру по рейтингу
    List<Review> findByGameAndRating(Game game, Integer rating);
    
    // Подсчитать средний рейтинг игры
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.game = :game")
    Double getAverageRatingByGame(@Param("game") Game game);
    
    // Подсчитать средний рейтинг игры по ID
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.game.id = :gameId")
    Double getAverageRatingByGameId(@Param("gameId") Long gameId);
    
    // Подсчитать количество отзывов на игру
    long countByGame(Game game);
    
    // Подсчитать количество отзывов на игру по ID
    long countByGameId(Long gameId);
}

