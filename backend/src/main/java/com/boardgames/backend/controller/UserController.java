package com.boardgames.backend.controller;

import com.boardgames.backend.dto.request.UpdateUserRequest;
import com.boardgames.backend.dto.response.UserResponse;
import com.boardgames.backend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST контроллер для управления аккаунтом пользователя
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * Получить информацию о текущем пользователе
     * GET /api/user/me
     */
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser() {
        UserResponse user = userService.getCurrentUserInfo();
        return ResponseEntity.ok(user);
    }

    /**
     * Обновить данные пользователя
     * PUT /api/user/me
     */
    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateUser(@Valid @RequestBody UpdateUserRequest request) {
        UserResponse user = userService.updateUser(request);
        return ResponseEntity.ok(user);
    }
}

