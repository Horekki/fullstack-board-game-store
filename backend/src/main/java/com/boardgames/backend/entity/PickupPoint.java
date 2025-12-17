package com.boardgames.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "pickup_points")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PickupPoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @NotBlank(message = "Название пункта выдачи обязательно")
    private String name;

    @Column(nullable = false, length = 500)
    @NotBlank(message = "Адрес обязателен")
    private String address;

    @Column(name = "working_hours", length = 100)
    private String workingHours;
}
