package com.boardgames.backend.util;

import com.boardgames.backend.dto.response.GameResponse;
import com.boardgames.backend.dto.response.ReviewResponse;
import com.boardgames.backend.dto.response.UserResponse;
import com.boardgames.backend.entity.Review;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Маппер для преобразования Review Entity в DTO
 */
@Component
public class ReviewMapper {

    public static ReviewResponse toResponse(Review review, UserResponse userResponse, GameResponse gameResponse) {
        if (review == null) {
            return null;
        }

        ReviewResponse response = new ReviewResponse();
        response.setId(review.getId());
        response.setUser(userResponse);
        response.setGame(gameResponse);
        response.setRating(review.getRating());
        response.setText(review.getText());
        response.setCreatedAt(review.getCreatedAt());
        response.setUpdatedAt(review.getUpdatedAt());
        return response;
    }

    public static ReviewResponse toResponse(Review review) {
        if (review == null) {
            return null;
        }
        UserResponse userResponse = review.getUser() != null ? UserMapper.toResponse(review.getUser()) : null;
        GameResponse gameResponse = review.getGame() != null ? GameMapper.toResponse(review.getGame()) : null;
        return toResponse(review, userResponse, gameResponse);
    }

    public static List<ReviewResponse> toResponseList(List<Review> reviews) {
        if (reviews == null) {
            return null;
        }
        return reviews.stream()
                .map(ReviewMapper::toResponse)
                .collect(Collectors.toList());
    }
}

