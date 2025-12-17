package com.boardgames.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO для создания/обновления пункта выдачи
 */
@Data
public class PickupPointRequest {

    @NotBlank(message = "Название пункта выдачи обязательно")
    @Size(max = 255, message = "Название не должно превышать 255 символов")
    private String name;

    @NotBlank(message = "Адрес обязателен")
    @Size(max = 500, message = "Адрес не должен превышать 500 символов")
    private String address;

    @Size(max = 100, message = "Часы работы не должны превышать 100 символов")
    private String workingHours;
}

