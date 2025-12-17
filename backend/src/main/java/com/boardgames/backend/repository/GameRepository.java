package com.boardgames.backend.repository;

import com.boardgames.backend.entity.Game;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface GameRepository extends JpaRepository<Game, Long> {
    
    // Поиск игры по названию (точное совпадение)
    Optional<Game> findByName(String name);
    
    // Поиск игр по названию (частичное совпадение, без учета регистра)
    List<Game> findByNameContainingIgnoreCase(String name);
    
    // Поиск игр с фильтрацией по цене
    List<Game> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);
    
    // Поиск игр с фильтрацией по возрасту
    List<Game> findByMinAgeLessThanEqual(Integer maxAge);
    
    // Поиск игр с фильтрацией по количеству игроков
    @Query("SELECT g FROM Game g WHERE g.minPlayers <= :players AND g.maxPlayers >= :players")
    List<Game> findByPlayerCount(@Param("players") Integer players);
    
    // Поиск игр по наличию на складе
    List<Game> findByStockGreaterThan(Integer stock);
    
    // Поиск игр по категории
    @Query("SELECT g FROM Game g JOIN g.categories c WHERE c.id = :categoryId")
    List<Game> findByCategoryId(@Param("categoryId") Long categoryId);
    
    // Поиск игр с пагинацией
    Page<Game> findAll(Pageable pageable);
    
    // Поиск игр по названию с пагинацией
    Page<Game> findByNameContainingIgnoreCase(String name, Pageable pageable);
}

