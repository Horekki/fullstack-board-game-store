package com.boardgames.backend.util;

import com.boardgames.backend.dto.response.UserResponse;
import com.boardgames.backend.entity.User;
import org.springframework.stereotype.Component;

/**
 * Маппер для преобразования User Entity в DTO
 */
@Component
public class UserMapper {

    public static UserResponse toResponse(User user) {
        if (user == null) {
            return null;
        }

        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setEmail(user.getEmail());
        response.setUsername(user.getUsername());
        response.setRole(user.getRole().name());
        response.setIsBlocked(user.getIsBlocked());
        response.setCreatedAt(user.getCreatedAt());
        return response;
    }
}

