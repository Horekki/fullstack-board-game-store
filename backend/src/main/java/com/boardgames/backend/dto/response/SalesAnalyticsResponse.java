package com.boardgames.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO для аналитики продаж
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SalesAnalyticsResponse {

    private Long gameId;
    private String gameName;
    private Long totalSold; // Общее количество проданных экземпляров
    private BigDecimal totalRevenue; // Общая выручка
}

