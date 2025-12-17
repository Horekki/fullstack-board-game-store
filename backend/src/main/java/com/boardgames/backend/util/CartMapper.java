package com.boardgames.backend.util;

import com.boardgames.backend.dto.response.CartResponse;
import com.boardgames.backend.dto.response.GameResponse;
import com.boardgames.backend.entity.Cart;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Маппер для преобразования Cart Entity в DTO
 */
@Component
public class CartMapper {

    public static CartResponse toResponse(Cart cart, GameResponse gameResponse) {
        if (cart == null) {
            return null;
        }

        CartResponse response = new CartResponse();
        response.setId(cart.getId());
        response.setGame(gameResponse);
        response.setQuantity(cart.getQuantity());
        response.setCreatedAt(cart.getCreatedAt());

        // Вычисление общей цены
        if (gameResponse != null && gameResponse.getPrice() != null && cart.getQuantity() != null) {
            BigDecimal totalPrice = gameResponse.getPrice().multiply(BigDecimal.valueOf(cart.getQuantity()));
            response.setTotalPrice(totalPrice);
        }

        return response;
    }

    public static CartResponse toResponse(Cart cart) {
        if (cart == null || cart.getGame() == null) {
            return null;
        }
        GameResponse gameResponse = GameMapper.toResponse(cart.getGame());
        return toResponse(cart, gameResponse);
    }

    public static List<CartResponse> toResponseList(List<Cart> cartItems) {
        if (cartItems == null) {
            return null;
        }
        return cartItems.stream()
                .map(CartMapper::toResponse)
                .collect(Collectors.toList());
    }
}

