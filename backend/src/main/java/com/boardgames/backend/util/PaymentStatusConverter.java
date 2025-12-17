package com.boardgames.backend.util;

import com.boardgames.backend.entity.Order;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class PaymentStatusConverter implements AttributeConverter<Order.PaymentStatus, String> {

    @Override
    public String convertToDatabaseColumn(Order.PaymentStatus attribute) {
        if (attribute == null) {
            return null;
        }
        // Преобразуем "При_получении" в "При получении" для БД
        return attribute.name().replace("_", " ");
    }

    @Override
    public Order.PaymentStatus convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        // Преобразуем "При получении" из БД в "При_получении" для enum
        try {
            return Order.PaymentStatus.valueOf(dbData.replace(" ", "_"));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
