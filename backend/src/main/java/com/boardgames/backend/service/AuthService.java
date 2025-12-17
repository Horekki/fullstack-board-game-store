package com.boardgames.backend.service;

import com.boardgames.backend.dto.request.LoginRequest;
import com.boardgames.backend.dto.request.RegisterRequest;
import com.boardgames.backend.dto.response.AuthResponse;
import com.boardgames.backend.entity.User;
import com.boardgames.backend.exception.BadRequestException;
import com.boardgames.backend.exception.ResourceNotFoundException;
import com.boardgames.backend.repository.UserRepository;
import com.boardgames.backend.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Сервис для аутентификации и регистрации пользователей
 */
@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuthenticationManager authenticationManager;

    /**
     * Регистрация нового пользователя
     * BR-01: Проверка уникальности email и username
     * BR-02: Валидация пароля (через @ValidPassword)
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Проверка уникальности email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Пользователь с таким email уже существует");
        }

        // Проверка уникальности username
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Пользователь с таким именем уже существует");
        }

        // Проверка совпадения паролей
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("Пароли не совпадают");
        }

        // Создание нового пользователя
        User user = new User();
        user.setEmail(request.getEmail());
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(User.UserRole.Пользователь);
        user.setIsBlocked(false);

        user = userRepository.save(user);

        // Генерация JWT токена
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

        // Создание ответа
        AuthResponse response = new AuthResponse();
        response.setToken(token);
        response.setTokenType("Bearer");
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole().name());

        return response;
    }

    /**
     * Вход пользователя
     * Вход по email или username
     */
    public AuthResponse login(LoginRequest request) {
        try {
            // Аутентификация через Spring Security
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmailOrUsername(),
                            request.getPassword()
                    )
            );

            // Получение пользователя из БД
            User user = userRepository.findByEmailOrUsername(
                    request.getEmailOrUsername(),
                    request.getEmailOrUsername()
            ).orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));

            // Проверка блокировки
            if (user.getIsBlocked()) {
                throw new BadRequestException("Пользователь заблокирован");
            }

            // Генерация JWT токена
            String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

            // Создание ответа
            AuthResponse response = new AuthResponse();
            response.setToken(token);
            response.setTokenType("Bearer");
            response.setUserId(user.getId());
            response.setUsername(user.getUsername());
            response.setEmail(user.getEmail());
            response.setRole(user.getRole().name());

            return response;

        } catch (BadCredentialsException e) {
            throw new BadRequestException("Неверный email/username или пароль");
        }
    }
}

