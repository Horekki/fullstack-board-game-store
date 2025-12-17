package com.boardgames.backend.repository;

import com.boardgames.backend.entity.Order;
import com.boardgames.backend.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    
    // Получить все позиции заказа
    List<OrderItem> findByOrder(Order order);
    
    // Получить все позиции заказа по ID
    List<OrderItem> findByOrderId(Long orderId);
}

