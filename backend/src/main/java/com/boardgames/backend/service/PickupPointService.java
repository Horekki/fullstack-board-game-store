package com.boardgames.backend.service;

import com.boardgames.backend.dto.request.PickupPointRequest;
import com.boardgames.backend.dto.response.PickupPointResponse;
import com.boardgames.backend.entity.PickupPoint;
import com.boardgames.backend.exception.ResourceNotFoundException;
import com.boardgames.backend.repository.PickupPointRepository;
import com.boardgames.backend.util.PickupPointMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Сервис для работы с пунктами выдачи
 */
@Service
public class PickupPointService {

    @Autowired
    private PickupPointRepository pickupPointRepository;

    /**
     * Получить все пункты выдачи
     */
    public List<PickupPointResponse> getAllPickupPoints() {
        List<PickupPoint> pickupPoints = pickupPointRepository.findAll();
        return PickupPointMapper.toResponseList(pickupPoints);
    }

    /**
     * Получить пункт выдачи по ID
     */
    public PickupPointResponse getPickupPointById(Long id) {
        PickupPoint pickupPoint = pickupPointRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Пункт выдачи не найден с ID: " + id));
        return PickupPointMapper.toResponse(pickupPoint);
    }

    /**
     * Создать новый пункт выдачи (только для админа)
     */
    @Transactional
    public PickupPointResponse createPickupPoint(PickupPointRequest request) {
        PickupPoint pickupPoint = new PickupPoint();
        pickupPoint.setName(request.getName());
        pickupPoint.setAddress(request.getAddress());
        pickupPoint.setWorkingHours(request.getWorkingHours());
        pickupPoint = pickupPointRepository.save(pickupPoint);
        return PickupPointMapper.toResponse(pickupPoint);
    }

    /**
     * Обновить пункт выдачи (только для админа)
     */
    @Transactional
    public PickupPointResponse updatePickupPoint(Long id, PickupPointRequest request) {
        PickupPoint pickupPoint = pickupPointRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Пункт выдачи не найден с ID: " + id));

        pickupPoint.setName(request.getName());
        pickupPoint.setAddress(request.getAddress());
        pickupPoint.setWorkingHours(request.getWorkingHours());
        pickupPoint = pickupPointRepository.save(pickupPoint);
        return PickupPointMapper.toResponse(pickupPoint);
    }

    /**
     * Удалить пункт выдачи (только для админа)
     */
    @Transactional
    public void deletePickupPoint(Long id) {
        if (!pickupPointRepository.existsById(id)) {
            throw new ResourceNotFoundException("Пункт выдачи не найден с ID: " + id);
        }
        pickupPointRepository.deleteById(id);
    }
}

