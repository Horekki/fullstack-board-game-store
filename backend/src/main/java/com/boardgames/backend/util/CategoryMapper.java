package com.boardgames.backend.util;

import com.boardgames.backend.dto.response.CategoryResponse;
import com.boardgames.backend.entity.Category;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Маппер для преобразования Category Entity в DTO
 */
@Component
public class CategoryMapper {

    public static CategoryResponse toResponse(Category category) {
        if (category == null) {
            return null;
        }

        CategoryResponse response = new CategoryResponse();
        response.setId(category.getId());
        response.setNameRu(category.getNameRu());
        response.setCreatedAt(category.getCreatedAt());
        return response;
    }

    public static List<CategoryResponse> toResponseList(List<Category> categories) {
        if (categories == null) {
            return null;
        }
        return categories.stream()
                .map(CategoryMapper::toResponse)
                .collect(Collectors.toList());
    }
}

