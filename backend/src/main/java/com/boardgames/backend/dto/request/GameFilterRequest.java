package com.boardgames.backend.dto.request;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO для фильтрации и поиска игр
 * Поиск, фильтрация, сортировка: название, категории, цена от и до, возраст, количество игроков от и до
 */
@Data
public class GameFilterRequest {

    private String name; // Поиск по названию
    private List<Long> categoryIds; // Фильтр по категориям
    private BigDecimal minPrice; // Цена от
    private BigDecimal maxPrice; // Цена до
    private Integer maxAge; // Максимальный возраст (игры с minAge <= maxAge)
    private Integer minPlayers; // Минимальное количество игроков
    private Integer maxPlayers; // Максимальное количество игроков
    private Boolean inStock; // Только в наличии (stock > 0)
    private String sortBy; // Сортировка: "price", "name", "rating", "createdAt"
    private String sortDirection = "ASC"; // "ASC" или "DESC"
    private Integer page = 0; // Номер страницы (начиная с 0)
    private Integer size = 20; // Размер страницы
}

