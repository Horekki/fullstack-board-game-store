package com.boardgames.backend.util;

import com.boardgames.backend.dto.response.OrderItemResponse;
import com.boardgames.backend.dto.response.OrderResponse;
import com.boardgames.backend.dto.response.PickupPointResponse;
import com.boardgames.backend.dto.response.UserResponse;
import com.boardgames.backend.entity.Order;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Маппер для преобразования Order Entity в DTO
 */
@Component
public class OrderMapper {

    public static OrderResponse toResponse(Order order, UserResponse userResponse, 
                                          PickupPointResponse pickupPointResponse,
                                          List<OrderItemResponse> orderItems) {
        if (order == null) {
            return null;
        }

        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setUser(userResponse);
        response.setPickupPoint(pickupPointResponse);
        response.setStatus(order.getStatus().name().replace("_", " "));
        response.setPaymentStatus(order.getPaymentStatus().name().replace("_", " "));
        response.setTotalAmount(order.getTotalAmount());
        response.setPickupCode(order.getPickupCode());
        response.setOrderItems(orderItems);
        response.setCreatedAt(order.getCreatedAt());
        response.setUpdatedAt(order.getUpdatedAt());
        return response;
    }

    public static OrderResponse toResponse(Order order) {
        if (order == null) {
            return null;
        }
        UserResponse userResponse = order.getUser() != null ? UserMapper.toResponse(order.getUser()) : null;
        PickupPointResponse pickupPointResponse = order.getPickupPoint() != null 
                ? PickupPointMapper.toResponse(order.getPickupPoint()) : null;
        List<OrderItemResponse> orderItems = order.getOrderItems() != null 
                ? OrderItemMapper.toResponseList(order.getOrderItems()) : null;
        return toResponse(order, userResponse, pickupPointResponse, orderItems);
    }

    public static List<OrderResponse> toResponseList(List<Order> orders) {
        if (orders == null) {
            return null;
        }
        return orders.stream()
                .map(OrderMapper::toResponse)
                .collect(Collectors.toList());
    }
}

