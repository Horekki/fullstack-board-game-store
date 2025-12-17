package com.boardgames.backend.service;

import com.boardgames.backend.entity.Order;
import com.boardgames.backend.exception.BadRequestException;
import com.boardgames.backend.exception.ResourceNotFoundException;
import com.boardgames.backend.repository.OrderRepository;
import com.stripe.Stripe;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.net.Webhook;
import com.stripe.param.PaymentIntentCreateParams;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * Сервис для работы с платежами через Stripe
 * BR-06: Статус оплаты меняется только после успешного подтверждения платежа
 */
@Service
public class PaymentService {

    @Autowired
    private OrderRepository orderRepository;

    @Value("${stripe.secret-key}")
    private String stripeSecretKey;

    @Value("${stripe.webhook-secret}")
    private String webhookSecret;

    /**
     * Создать платеж для заказа
     */
    public Map<String, String> createPayment(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Заказ не найден с ID: " + orderId));

        // Проверка, что заказ еще не оплачен
        if (order.getPaymentStatus() == Order.PaymentStatus.Онлайн) {
            throw new BadRequestException("Заказ уже оплачен");
        }

        // Проверка, что заказ не отменен
        if (order.getStatus() == Order.OrderStatus.Отменен) {
            throw new BadRequestException("Нельзя оплатить отмененный заказ");
        }

        try {
            Stripe.apiKey = stripeSecretKey;

            // Конвертируем сумму в центы (Stripe работает с центами)
            long amountInCents = order.getTotalAmount().multiply(BigDecimal.valueOf(100)).longValue();

            // Создаем PaymentIntent
            PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                    .setAmount(amountInCents)
                    .setCurrency("rub") // Российский рубль
                    .setDescription("Заказ #" + order.getId())
                    .putMetadata("orderId", order.getId().toString())
                    .build();

            PaymentIntent paymentIntent = PaymentIntent.create(params);

            // Возвращаем client_secret для фронтенда
            Map<String, String> response = new HashMap<>();
            response.put("clientSecret", paymentIntent.getClientSecret());
            response.put("paymentIntentId", paymentIntent.getId());

            return response;

        } catch (StripeException e) {
            throw new BadRequestException("Ошибка при создании платежа: " + e.getMessage());
        }
    }

    /**
     * Обработать webhook от Stripe
     * BR-06: Обновление статуса оплаты только после успешного подтверждения
     */
    @Transactional
    public void handleWebhook(String payload, String sigHeader) {
        try {
            Stripe.apiKey = stripeSecretKey;

            Event event;

            // Проверка подписи webhook (для безопасности)
            // В тестовом режиме можно пропустить проверку подписи, но лучше использовать правильную проверку
            try {
                event = Webhook.constructEvent(payload, sigHeader, webhookSecret);
            } catch (SignatureVerificationException e) {
                throw new BadRequestException("Неверная подпись webhook: " + e.getMessage());
            }

            // Обработка события payment_intent.succeeded
            if ("payment_intent.succeeded".equals(event.getType())) {
                PaymentIntent paymentIntent = (PaymentIntent) event.getDataObjectDeserializer()
                        .getObject()
                        .orElseThrow(() -> new BadRequestException("Не удалось десериализовать PaymentIntent"));

                // Получаем orderId из метаданных
                String orderIdStr = paymentIntent.getMetadata().get("orderId");
                if (orderIdStr != null) {
                    Long orderId = Long.parseLong(orderIdStr);
                    updateOrderPaymentStatus(orderId, Order.PaymentStatus.Онлайн);
                }
            }

        } catch (BadRequestException e) {
            throw e; // Пробрасываем BadRequestException дальше
        } catch (Exception e) {
            throw new BadRequestException("Ошибка при обработке webhook: " + e.getMessage());
        }
    }

    /**
     * Обновить статус оплаты заказа
     */
    @Transactional
    public void updateOrderPaymentStatus(Long orderId, Order.PaymentStatus paymentStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Заказ не найден с ID: " + orderId));

        order.setPaymentStatus(paymentStatus);
        orderRepository.save(order);
    }

    /**
     * Подтвердить оплату заказа (вызывается после успешной оплаты на фронтенде)
     */
    @Transactional
    public void confirmPayment(Long orderId, String paymentIntentId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Заказ не найден с ID: " + orderId));

        try {
            Stripe.apiKey = stripeSecretKey;
            PaymentIntent paymentIntent = PaymentIntent.retrieve(paymentIntentId);

            // Проверяем статус платежа
            if ("succeeded".equals(paymentIntent.getStatus())) {
                order.setPaymentStatus(Order.PaymentStatus.Онлайн);
                orderRepository.save(order);
            } else {
                throw new BadRequestException("Платеж не подтвержден. Статус: " + paymentIntent.getStatus());
            }

        } catch (StripeException e) {
            throw new BadRequestException("Ошибка при подтверждении платежа: " + e.getMessage());
        }
    }
}

