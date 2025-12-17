package com.boardgames.backend.controller;

import com.boardgames.backend.dto.request.PickupPointRequest;
import com.boardgames.backend.dto.response.PickupPointResponse;
import com.boardgames.backend.service.PickupPointService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST контроллер для работы с пунктами выдачи
 */
@RestController
@RequestMapping("/api/pickup-points")
public class PickupPointController {

    @Autowired
    private PickupPointService pickupPointService;

    /**
     * Получить все пункты выдачи
     * GET /api/pickup-points
     */
    @GetMapping
    public ResponseEntity<List<PickupPointResponse>> getAllPickupPoints() {
        List<PickupPointResponse> pickupPoints = pickupPointService.getAllPickupPoints();
        return ResponseEntity.ok(pickupPoints);
    }

    /**
     * Получить пункт выдачи по ID
     * GET /api/pickup-points/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<PickupPointResponse> getPickupPointById(@PathVariable Long id) {
        PickupPointResponse pickupPoint = pickupPointService.getPickupPointById(id);
        return ResponseEntity.ok(pickupPoint);
    }

    /**
     * Создать новый пункт выдачи (только для админа)
     * POST /api/pickup-points
     */
    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_Администратор')")
    public ResponseEntity<PickupPointResponse> createPickupPoint(@Valid @RequestBody PickupPointRequest request) {
        PickupPointResponse pickupPoint = pickupPointService.createPickupPoint(request);
        return new ResponseEntity<>(pickupPoint, HttpStatus.CREATED);
    }

    /**
     * Обновить пункт выдачи (только для админа)
     * PUT /api/pickup-points/{id}
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_Администратор')")
    public ResponseEntity<PickupPointResponse> updatePickupPoint(
            @PathVariable Long id,
            @Valid @RequestBody PickupPointRequest request) {
        PickupPointResponse pickupPoint = pickupPointService.updatePickupPoint(id, request);
        return ResponseEntity.ok(pickupPoint);
    }

    /**
     * Удалить пункт выдачи (только для админа)
     * DELETE /api/pickup-points/{id}
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_Администратор')")
    public ResponseEntity<Void> deletePickupPoint(@PathVariable Long id) {
        pickupPointService.deletePickupPoint(id);
        return ResponseEntity.noContent().build();
    }
}

