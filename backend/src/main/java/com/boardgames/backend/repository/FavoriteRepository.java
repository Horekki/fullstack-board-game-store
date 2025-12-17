package com.boardgames.backend.repository;

import com.boardgames.backend.entity.Favorite;
import com.boardgames.backend.entity.Game;
import com.boardgames.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    
    // Получить все избранные игры пользователя
    List<Favorite> findByUser(User user);
    
    // Получить все избранные игры пользователя по ID
    List<Favorite> findByUserId(Long userId);
    
    // Найти конкретную игру в избранном пользователя
    Optional<Favorite> findByUserAndGame(User user, Game game);
    
    // Найти конкретную игру в избранном пользователя по ID
    Optional<Favorite> findByUserIdAndGameId(Long userId, Long gameId);
    
    // Проверить, есть ли игра в избранном пользователя
    boolean existsByUserAndGame(User user, Game game);
    
    // Удалить игру из избранного пользователя
    void deleteByUserAndGame(User user, Game game);
    
    // Удалить игру из избранного пользователя по ID
    void deleteByUserIdAndGameId(Long userId, Long gameId);
}

