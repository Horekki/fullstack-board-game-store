package com.boardgames.backend.service;

import com.boardgames.backend.dto.request.AddToCartRequest;
import com.boardgames.backend.dto.response.CartResponse;
import com.boardgames.backend.entity.Cart;
import com.boardgames.backend.entity.Game;
import com.boardgames.backend.entity.User;
import com.boardgames.backend.exception.BadRequestException;
import com.boardgames.backend.exception.ResourceNotFoundException;
import com.boardgames.backend.repository.CartRepository;
import com.boardgames.backend.repository.GameRepository;
import com.boardgames.backend.repository.UserRepository;
import com.boardgames.backend.util.CartMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Сервис для работы с корзиной пользователя
 */
@Service
public class CartService {

    @Autowired
    private CartRepository cartRepository;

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
     * Получить все товары в корзине текущего пользователя
     */
    public List<CartResponse> getCart() {
        User user = getCurrentUser();
        List<Cart> cartItems = cartRepository.findByUser(user);
        return CartMapper.toResponseList(cartItems);
    }

    /**
     * Добавить товар в корзину
     * BR-04: Нельзя добавить товар со статусом "Нет в наличии" (stock = 0)
     */
    @Transactional
    public CartResponse addToCart(AddToCartRequest request) {
        User user = getCurrentUser();
        Game game = gameRepository.findById(request.getGameId())
                .orElseThrow(() -> new ResourceNotFoundException("Игра не найдена с ID: " + request.getGameId()));

        // Проверка наличия товара на складе
        if (game.getStock() == null || game.getStock() == 0) {
            throw new BadRequestException("Товар отсутствует на складе");
        }

        // Проверка, есть ли уже этот товар в корзине
        Cart existingCartItem = cartRepository.findByUserAndGame(user, game).orElse(null);

        if (existingCartItem != null) {
            // Увеличиваем количество
            int newQuantity = existingCartItem.getQuantity() + request.getQuantity();
            
            // Проверка, не превышает ли количество доступный stock
            if (newQuantity > game.getStock()) {
                throw new BadRequestException("Недостаточно товара на складе. Доступно: " + game.getStock());
            }
            
            existingCartItem.setQuantity(newQuantity);
            existingCartItem = cartRepository.save(existingCartItem);
            return CartMapper.toResponse(existingCartItem);
        } else {
            // Проверка количества при добавлении нового товара
            if (request.getQuantity() > game.getStock()) {
                throw new BadRequestException("Недостаточно товара на складе. Доступно: " + game.getStock());
            }

            // Создаем новую запись в корзине
            Cart cartItem = new Cart();
            cartItem.setUser(user);
            cartItem.setGame(game);
            cartItem.setQuantity(request.getQuantity());
            cartItem = cartRepository.save(cartItem);
            return CartMapper.toResponse(cartItem);
        }
    }

    /**
     * Обновить количество товара в корзине
     */
    @Transactional
    public CartResponse updateCartItem(Long cartItemId, Integer quantity) {
        User user = getCurrentUser();
        Cart cartItem = cartRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Товар в корзине не найден с ID: " + cartItemId));

        // Проверка, что товар принадлежит текущему пользователю
        if (!cartItem.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Товар не принадлежит текущему пользователю");
        }

        Game game = cartItem.getGame();
        
        // Проверка наличия товара на складе
        if (game.getStock() == null || game.getStock() == 0) {
            throw new BadRequestException("Товар отсутствует на складе");
        }

        // Проверка количества
        if (quantity > game.getStock()) {
            throw new BadRequestException("Недостаточно товара на складе. Доступно: " + game.getStock());
        }

        cartItem.setQuantity(quantity);
        cartItem = cartRepository.save(cartItem);
        return CartMapper.toResponse(cartItem);
    }

    /**
     * Удалить товар из корзины
     */
    @Transactional
    public void removeFromCart(Long cartItemId) {
        User user = getCurrentUser();
        Cart cartItem = cartRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Товар в корзине не найден с ID: " + cartItemId));

        // Проверка, что товар принадлежит текущему пользователю
        if (!cartItem.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Товар не принадлежит текущему пользователю");
        }

        cartRepository.delete(cartItem);
    }

    /**
     * Очистить корзину текущего пользователя
     */
    @Transactional
    public void clearCart() {
        User user = getCurrentUser();
        cartRepository.deleteByUser(user);
    }
}

