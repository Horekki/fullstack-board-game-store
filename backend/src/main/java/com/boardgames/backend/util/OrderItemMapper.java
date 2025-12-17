package com.boardgames.backend.util;

import com.boardgames.backend.dto.response.GameResponse;
import com.boardgames.backend.dto.response.OrderItemResponse;
import com.boardgames.backend.entity.OrderItem;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Маппер для преобразования OrderItem Entity в DTO
 */
@Component
public class OrderItemMapper {

    public static OrderItemResponse toResponse(OrderItem orderItem, GameResponse gameResponse) {
        if (orderItem == null) {
            return null;
        }

        OrderItemResponse response = new OrderItemResponse();
        response.setId(orderItem.getId());
        response.setGame(gameResponse);
        response.setQuantity(orderItem.getQuantity());
        response.setPriceAtPurchase(orderItem.getPriceAtPurchase());

        // Вычисление общей цены
        if (orderItem.getPriceAtPurchase() != null && orderItem.getQuantity() != null) {
            BigDecimal totalPrice = orderItem.getPriceAtPurchase()
                    .multiply(BigDecimal.valueOf(orderItem.getQuantity()));
            response.setTotalPrice(totalPrice);
        }

        return response;
    }

    public static OrderItemResponse toResponse(OrderItem orderItem) {
        if (orderItem == null || orderItem.getGame() == null) {
            return null;
        }
        GameResponse gameResponse = GameMapper.toResponse(orderItem.getGame());
        return toResponse(orderItem, gameResponse);
    }

    public static List<OrderItemResponse> toResponseList(List<OrderItem> orderItems) {
        if (orderItems == null) {
            return null;
        }
        return orderItems.stream()
                .map(OrderItemMapper::toResponse)
                .collect(Collectors.toList());
    }
}

