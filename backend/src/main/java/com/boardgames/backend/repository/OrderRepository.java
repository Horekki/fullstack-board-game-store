package com.boardgames.backend.repository;

import com.boardgames.backend.entity.Order;
import com.boardgames.backend.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    // Получить все заказы пользователя
    List<Order> findByUser(User user);
    
    // Получить все заказы пользователя по ID
    List<Order> findByUserId(Long userId);
    
    // Получить все заказы пользователя с пагинацией
    Page<Order> findByUser(User user, Pageable pageable);
    
    // Получить все заказы пользователя по ID с пагинацией
    Page<Order> findByUserId(Long userId, Pageable pageable);
    
    // Получить заказы по статусу
    List<Order> findByStatus(Order.OrderStatus status);
    
    // Получить заказы по статусу оплаты
    List<Order> findByPaymentStatus(Order.PaymentStatus paymentStatus);
    
    // Получить заказы пользователя по статусу
    List<Order> findByUserAndStatus(User user, Order.OrderStatus status);
    
    // Получить заказы за период
    List<Order> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    // Получить все заказы (для админа) с пагинацией
    Page<Order> findAll(Pageable pageable);
    
    // Подсчитать количество заказов пользователя
    long countByUser(User user);
    
    // Подсчитать общую сумму заказов пользователя
    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.user = :user")
    Double getTotalAmountByUser(@Param("user") User user);
    
    // Проверить существование заказа по коду самовывоза
    boolean existsByPickupCode(String pickupCode);
}

