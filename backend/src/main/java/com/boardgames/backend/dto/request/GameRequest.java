package com.boardgames.backend.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO для создания/обновления игры
 * BR-07: Все атрибуты обязательны при добавлении нового товара
 */
@Data
public class GameRequest {

    @NotBlank(message = "Название игры обязательно")
    @Size(max = 255, message = "Название не должно превышать 255 символов")
    private String name;

    @NotBlank(message = "Описание обязательно")
    private String description;

    @Size(max = 500, message = "URL изображения не должен превышать 500 символов")
    private String imageUrl;

    @NotNull(message = "Цена обязательна")
    @Min(value = 0, message = "Цена не может быть отрицательной")
    private BigDecimal price;

    @NotNull(message = "Количество на складе обязательно")
    @Min(value = 0, message = "Количество не может быть отрицательным")
    private Integer stock;

    @Min(value = 0, message = "Минимальный возраст не может быть отрицательным")
    private Integer minAge;

    @Min(value = 1, message = "Минимальное количество игроков должно быть не менее 1")
    private Integer minPlayers;

    @Min(value = 1, message = "Максимальное количество игроков должно быть не менее 1")
    private Integer maxPlayers;

    @NotBlank(message = "Издатель обязателен")
    @Size(max = 255, message = "Название издателя не должно превышать 255 символов")
    private String publisher;

    @NotBlank(message = "Уровень сложности обязателен")
    @Size(max = 50, message = "Уровень сложности не должен превышать 50 символов")
    private String difficultyLevel;

    private List<Long> categoryIds; // ID категорий для привязки
}

