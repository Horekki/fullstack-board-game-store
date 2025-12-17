package com.boardgames.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO для создания/обновления категории
 */
@Data
public class CategoryRequest {

    @NotBlank(message = "Название категории обязательно")
    @Size(max = 255, message = "Название категории не должно превышать 255 символов")
    private String nameRu;
}

