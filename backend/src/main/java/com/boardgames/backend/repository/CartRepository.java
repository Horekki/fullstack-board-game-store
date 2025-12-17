package com.boardgames.backend.repository;

import com.boardgames.backend.entity.Cart;
import com.boardgames.backend.entity.Game;
import com.boardgames.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {
    
    // Получить все товары в корзине пользователя
    List<Cart> findByUser(User user);
    
    // Получить все товары в корзине пользователя по ID
    List<Cart> findByUserId(Long userId);
    
    // Найти конкретный товар в корзине пользователя
    Optional<Cart> findByUserAndGame(User user, Game game);
    
    // Найти конкретный товар в корзине пользователя по ID
    Optional<Cart> findByUserIdAndGameId(Long userId, Long gameId);
    
    // Проверить, есть ли товар в корзине пользователя
    boolean existsByUserAndGame(User user, Game game);
    
    // Удалить все товары из корзины пользователя
    void deleteByUser(User user);
    
    // Удалить все товары из корзины пользователя по ID
    void deleteByUserId(Long userId);
    
    // Подсчитать количество товаров в корзине пользователя
    long countByUser(User user);
    
    // Подсчитать количество товаров в корзине пользователя по ID
    long countByUserId(Long userId);
}

