package com.boardgames.backend.controller;

import com.boardgames.backend.dto.request.UpdateUserRoleRequest;
import com.boardgames.backend.dto.response.*;
import com.boardgames.backend.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST контроллер для админ-панели
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    /**
     * Получить всех пользователей
     * GET /api/admin/users?page=0&size=10
     */
    @GetMapping("/users")
    @PreAuthorize("hasAuthority('ROLE_Администратор')")
    public ResponseEntity<Page<UserResponse>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<UserResponse> users = adminService.getAllUsers(page, size);
        return ResponseEntity.ok(users);
    }

    /**
     * Получить пользователя по ID
     * GET /api/admin/users/{id}
     */
    @GetMapping("/users/{id}")
    @PreAuthorize("hasAuthority('ROLE_Администратор')")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        UserResponse user = adminService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    /**
     * Заблокировать/разблокировать пользователя
     * PUT /api/admin/users/{id}/block
     */
    @PutMapping("/users/{id}/block")
    @PreAuthorize("hasAuthority('ROLE_Администратор')")
    public ResponseEntity<UserResponse> toggleUserBlock(
            @PathVariable Long id,
            @RequestParam Boolean isBlocked) {
        UserResponse user = adminService.toggleUserBlock(id, isBlocked);
        return ResponseEntity.ok(user);
    }

    /**
     * Обновить роль пользователя
     * PUT /api/admin/users/{id}/role
     */
    @PutMapping("/users/{id}/role")
    @PreAuthorize("hasAuthority('ROLE_Администратор')")
    public ResponseEntity<UserResponse> updateUserRole(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRoleRequest request) {
        UserResponse user = adminService.updateUserRole(id, request);
        return ResponseEntity.ok(user);
    }

    /**
     * Аналитика продаж - какие игры чаще всего покупают
     * GET /api/admin/analytics/sales
     */
    @GetMapping("/analytics/sales")
    @PreAuthorize("hasAuthority('ROLE_Администратор')")
    public ResponseEntity<List<SalesAnalyticsResponse>> getSalesAnalytics() {
        List<SalesAnalyticsResponse> analytics = adminService.getSalesAnalytics();
        return ResponseEntity.ok(analytics);
    }

    /**
     * Аналитика отзывов - на какие игры больше всего отзывов
     * GET /api/admin/analytics/reviews
     */
    @GetMapping("/analytics/reviews")
    @PreAuthorize("hasAuthority('ROLE_Администратор')")
    public ResponseEntity<List<ReviewAnalyticsResponse>> getReviewAnalytics() {
        List<ReviewAnalyticsResponse> analytics = adminService.getReviewAnalytics();
        return ResponseEntity.ok(analytics);
    }

    /**
     * Аналитика оплаты - каким способом чаще оплачивают
     * GET /api/admin/analytics/payments
     */
    @GetMapping("/analytics/payments")
    @PreAuthorize("hasAuthority('ROLE_Администратор')")
    public ResponseEntity<List<PaymentAnalyticsResponse>> getPaymentAnalytics() {
        List<PaymentAnalyticsResponse> analytics = adminService.getPaymentAnalytics();
        return ResponseEntity.ok(analytics);
    }
}

