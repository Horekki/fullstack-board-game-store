package com.boardgames.backend.entity;

import jakarta.persistence.*;
import jakarta.persistence.Convert;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "Пользователь обязателен")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pickup_point_id", nullable = false)
    @NotNull(message = "Пункт выдачи обязателен")
    private PickupPoint pickupPoint;

    @Column(nullable = false, columnDefinition = "ENUM('В обработке', 'Доставляется', 'Готов', 'Получен', 'Отменен')")
    @Convert(converter = com.boardgames.backend.util.OrderStatusConverter.class)
    private OrderStatus status = OrderStatus.В_обработке;

    @Column(name = "payment_status", nullable = false, columnDefinition = "ENUM('Онлайн', 'При получении')")
    @Convert(converter = com.boardgames.backend.util.PaymentStatusConverter.class)
    private PaymentStatus paymentStatus = PaymentStatus.При_получении;

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    @NotNull(message = "Общая сумма обязательна")
    private BigDecimal totalAmount;

    @Column(name = "pickup_code", length = 6, unique = true)
    private String pickupCode;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> orderItems = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum OrderStatus {
        В_обработке,  // В БД будет "В обработке"
        Доставляется,
        Готов,
        Получен,
        Отменен
    }

    public enum PaymentStatus {
        Онлайн,
        При_получении  // В БД будет "При получении"
    }
}
