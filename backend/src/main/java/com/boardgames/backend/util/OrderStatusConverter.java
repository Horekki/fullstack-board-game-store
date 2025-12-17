package com.boardgames.backend.util;

import com.boardgames.backend.entity.Order;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class OrderStatusConverter implements AttributeConverter<Order.OrderStatus, String> {

    @Override
    public String convertToDatabaseColumn(Order.OrderStatus attribute) {
        if (attribute == null) {
            return null;
        }
        // Преобразуем "В_обработке" в "В обработке" для БД
        return attribute.name().replace("_", " ");
    }

    @Override
    public Order.OrderStatus convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        // Преобразуем "В обработке" из БД в "В_обработке" для enum
        try {
            return Order.OrderStatus.valueOf(dbData.replace(" ", "_"));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
