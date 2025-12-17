package com.boardgames.backend.controller;

import com.boardgames.backend.dto.request.AddToCartRequest;
import com.boardgames.backend.dto.response.CartResponse;
import com.boardgames.backend.service.CartService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST контроллер для работы с корзиной
 */
@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    /**
     * Получить все товары в корзине текущего пользователя
     * GET /api/cart
     */
    @GetMapping
    public ResponseEntity<List<CartResponse>> getCart() {
        List<CartResponse> cartItems = cartService.getCart();
        return ResponseEntity.ok(cartItems);
    }

    /**
     * Добавить товар в корзину
     * POST /api/cart
     */
    @PostMapping
    public ResponseEntity<CartResponse> addToCart(@Valid @RequestBody AddToCartRequest request) {
        CartResponse cartItem = cartService.addToCart(request);
        return new ResponseEntity<>(cartItem, HttpStatus.CREATED);
    }

    /**
     * Обновить количество товара в корзине
     * PUT /api/cart/{cartItemId}
     */
    @PutMapping("/{cartItemId}")
    public ResponseEntity<CartResponse> updateCartItem(
            @PathVariable Long cartItemId,
            @RequestParam Integer quantity) {
        CartResponse cartItem = cartService.updateCartItem(cartItemId, quantity);
        return ResponseEntity.ok(cartItem);
    }

    /**
     * Удалить товар из корзины
     * DELETE /api/cart/{cartItemId}
     */
    @DeleteMapping("/{cartItemId}")
    public ResponseEntity<Void> removeFromCart(@PathVariable Long cartItemId) {
        cartService.removeFromCart(cartItemId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Очистить корзину
     * DELETE /api/cart
     */
    @DeleteMapping
    public ResponseEntity<Void> clearCart() {
        cartService.clearCart();
        return ResponseEntity.noContent().build();
    }
}

