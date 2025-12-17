package com.boardgames.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO для ответа с информацией о пункте выдачи
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PickupPointResponse {

    private Long id;
    private String name;
    private String address;
    private String workingHours;
}

