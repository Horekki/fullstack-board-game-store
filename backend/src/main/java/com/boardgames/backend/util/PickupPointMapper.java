package com.boardgames.backend.util;

import com.boardgames.backend.dto.response.PickupPointResponse;
import com.boardgames.backend.entity.PickupPoint;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Маппер для преобразования PickupPoint Entity в DTO
 */
@Component
public class PickupPointMapper {

    public static PickupPointResponse toResponse(PickupPoint pickupPoint) {
        if (pickupPoint == null) {
            return null;
        }

        PickupPointResponse response = new PickupPointResponse();
        response.setId(pickupPoint.getId());
        response.setName(pickupPoint.getName());
        response.setAddress(pickupPoint.getAddress());
        response.setWorkingHours(pickupPoint.getWorkingHours());
        return response;
    }

    public static List<PickupPointResponse> toResponseList(List<PickupPoint> pickupPoints) {
        if (pickupPoints == null) {
            return null;
        }
        return pickupPoints.stream()
                .map(PickupPointMapper::toResponse)
                .collect(Collectors.toList());
    }
}

