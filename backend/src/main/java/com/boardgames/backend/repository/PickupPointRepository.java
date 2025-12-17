package com.boardgames.backend.repository;

import com.boardgames.backend.entity.PickupPoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PickupPointRepository extends JpaRepository<PickupPoint, Long> {
    // Базовые методы JpaRepository достаточны для работы с пунктами выдачи
}

