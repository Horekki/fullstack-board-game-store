package com.boardgames.backend.controller;

import com.boardgames.backend.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST контроллер для работы с платежами
 */
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    /**
     * Создать платеж для заказа
     * POST /api/payments/create/{orderId}
     */
    @PostMapping("/create/{orderId}")
    public ResponseEntity<Map<String, String>> createPayment(@PathVariable Long orderId) {
        Map<String, String> response = paymentService.createPayment(orderId);
        return ResponseEntity.ok(response);
    }

    /**
     * Подтвердить оплату заказа
     * POST /api/payments/confirm
     */
    @PostMapping("/confirm")
    public ResponseEntity<Map<String, String>> confirmPayment(
            @RequestParam Long orderId,
            @RequestParam String paymentIntentId) {
        paymentService.confirmPayment(orderId, paymentIntentId);
        return ResponseEntity.ok(Map.of("message", "Платеж успешно подтвержден"));
    }

    /**
     * Webhook от Stripe для обработки событий платежей
     * POST /api/payments/webhook
     */
    @PostMapping("/webhook")
    public ResponseEntity<String> handleWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sigHeader) {
        paymentService.handleWebhook(payload, sigHeader);
        return ResponseEntity.ok("Webhook обработан");
    }
}

