package com.boardgames.backend.service;

import com.boardgames.backend.dto.request.UpdateUserRequest;
import com.boardgames.backend.dto.response.UserResponse;
import com.boardgames.backend.entity.User;
import com.boardgames.backend.exception.BadRequestException;
import com.boardgames.backend.exception.ResourceNotFoundException;
import com.boardgames.backend.repository.UserRepository;
import com.boardgames.backend.util.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Сервис для управления аккаунтом пользователя
 * Управление аккаунтом: смена ника, пароля
 */
@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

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
     * Получить информацию о текущем пользователе
     */
    public UserResponse getCurrentUserInfo() {
        User user = getCurrentUser();
        return UserMapper.toResponse(user);
    }

    /**
     * Обновить данные пользователя (username, пароль)
     */
    @Transactional
    public UserResponse updateUser(UpdateUserRequest request) {
        User user = getCurrentUser();

        // Обновление username
        if (request.getUsername() != null && !request.getUsername().isEmpty()) {
            // Проверка уникальности username (если изменился)
            if (!user.getUsername().equals(request.getUsername())) {
                if (userRepository.existsByUsername(request.getUsername())) {
                    throw new BadRequestException("Пользователь с таким именем уже существует");
                }
                user.setUsername(request.getUsername());
            }
        }

        // Обновление пароля
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            // Проверка совпадения паролей
            if (request.getConfirmPassword() == null || !request.getPassword().equals(request.getConfirmPassword())) {
                throw new BadRequestException("Пароли не совпадают");
            }
            // Хеширование нового пароля
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        user = userRepository.save(user);
        return UserMapper.toResponse(user);
    }
}

