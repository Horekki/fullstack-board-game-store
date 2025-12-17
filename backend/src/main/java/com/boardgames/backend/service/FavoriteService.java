package com.boardgames.backend.service;

import com.boardgames.backend.dto.response.FavoriteResponse;
import com.boardgames.backend.entity.Favorite;
import com.boardgames.backend.entity.Game;
import com.boardgames.backend.entity.User;
import com.boardgames.backend.exception.BadRequestException;
import com.boardgames.backend.exception.ResourceNotFoundException;
import com.boardgames.backend.repository.FavoriteRepository;
import com.boardgames.backend.repository.GameRepository;
import com.boardgames.backend.repository.UserRepository;
import com.boardgames.backend.util.FavoriteMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Сервис для работы с избранным пользователя
 */
@Service
public class FavoriteService {

    @Autowired
    private FavoriteRepository favoriteRepository;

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
     * Получить все избранные игры текущего пользователя
     */
    public List<FavoriteResponse> getFavorites() {
        User user = getCurrentUser();
        List<Favorite> favorites = favoriteRepository.findByUser(user);
        return FavoriteMapper.toResponseList(favorites);
    }

    /**
     * Добавить игру в избранное
     */
    @Transactional
    public FavoriteResponse addToFavorites(Long gameId) {
        User user = getCurrentUser();
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new ResourceNotFoundException("Игра не найдена с ID: " + gameId));

        // Проверка, не добавлена ли уже игра в избранное
        if (favoriteRepository.existsByUserAndGame(user, game)) {
            throw new BadRequestException("Игра уже добавлена в избранное");
        }

        Favorite favorite = new Favorite();
        favorite.setUser(user);
        favorite.setGame(game);
        favorite = favoriteRepository.save(favorite);
        return FavoriteMapper.toResponse(favorite);
    }

    /**
     * Удалить игру из избранного
     */
    @Transactional
    public void removeFromFavorites(Long gameId) {
        User user = getCurrentUser();
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new ResourceNotFoundException("Игра не найдена с ID: " + gameId));

        Favorite favorite = favoriteRepository.findByUserAndGame(user, game)
                .orElseThrow(() -> new ResourceNotFoundException("Игра не найдена в избранном"));

        favoriteRepository.delete(favorite);
    }

    /**
     * Проверить, добавлена ли игра в избранное
     */
    public boolean isFavorite(Long gameId) {
        User user = getCurrentUser();
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new ResourceNotFoundException("Игра не найдена с ID: " + gameId));
        return favoriteRepository.existsByUserAndGame(user, game);
    }
}

