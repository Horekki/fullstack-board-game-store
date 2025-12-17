package com.boardgames.backend.service;

import com.boardgames.backend.dto.request.UpdateUserRoleRequest;
import com.boardgames.backend.dto.response.*;
import com.boardgames.backend.entity.Game;
import com.boardgames.backend.entity.Order;
import com.boardgames.backend.entity.User;
import com.boardgames.backend.exception.BadRequestException;
import com.boardgames.backend.exception.ResourceNotFoundException;
import com.boardgames.backend.exception.UnauthorizedException;
import com.boardgames.backend.repository.*;
import com.boardgames.backend.util.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Сервис для админ-панели
 * BR-03: Администратор назначает роли "Администратор" и "Пользователь"
 * Управление пользователями: Запрещено блокировать собственную учетную запись
 */
@Service
public class AdminService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    /**
     * Получить текущего пользователя из Security Context
     */
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserDetails)) {
            throw new BadRequestException("Пользователь не аутентифицирован");
        }
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));
    }

    /**
     * Проверить, является ли пользователь админом
     */
    private void checkAdmin() {
        User user = getCurrentUser();
        if (user.getRole() != User.UserRole.Администратор) {
            throw new UnauthorizedException("Только администратор может выполнять это действие");
        }
    }

    /**
     * Получить всех пользователей с пагинацией
     */
    public Page<UserResponse> getAllUsers(int page, int size) {
        checkAdmin();
        Pageable pageable = PageRequest.of(page, size);
        return userRepository.findAll(pageable).map(UserMapper::toResponse);
    }

    /**
     * Получить пользователя по ID
     */
    public UserResponse getUserById(Long id) {
        checkAdmin();
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден с ID: " + id));
        return UserMapper.toResponse(user);
    }

    /**
     * Заблокировать/разблокировать пользователя
     * Управление пользователями: Запрещено блокировать собственную учетную запись
     */
    @Transactional
    public UserResponse toggleUserBlock(Long userId, Boolean isBlocked) {
        checkAdmin();
        User currentUser = getCurrentUser();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден с ID: " + userId));

        // Проверка: нельзя блокировать администраторов
        if (user.getRole() == User.UserRole.Администратор) {
            throw new BadRequestException("Нельзя блокировать администраторов");
        }

        // Проверка: нельзя блокировать себя
        if (user.getId().equals(currentUser.getId()) && isBlocked) {
            throw new BadRequestException("Вы не можете заблокировать свою учетную запись");
        }

        user.setIsBlocked(isBlocked);
        user = userRepository.save(user);
        return UserMapper.toResponse(user);
    }

    /**
     * Обновить роль пользователя
     * BR-03: Только администратор может назначать роли
     */
    @Transactional
    public UserResponse updateUserRole(Long userId, UpdateUserRoleRequest request) {
        checkAdmin();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден с ID: " + userId));

        // Преобразуем строку роли в enum
        User.UserRole newRole;
        try {
            newRole = User.UserRole.valueOf(request.getRole());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Неверная роль: " + request.getRole() + ". Доступные роли: Пользователь, Администратор");
        }

        user.setRole(newRole);
        user = userRepository.save(user);
        return UserMapper.toResponse(user);
    }

    /**
     * Аналитика продаж - какие игры чаще всего покупают
     * Учитывает все заказы кроме отмененных (онлайн и при получении)
     */
    @Transactional(readOnly = true)
    public List<SalesAnalyticsResponse> getSalesAnalytics() {
        checkAdmin();

        // Получаем все заказы кроме отмененных (учитываем все заказы: онлайн и при получении)
        // Включаем заказы со статусами: В_обработке, Доставляется, Готов, Получен
        List<Order> allOrders = orderRepository.findAll();
        List<Order> completedOrders = allOrders.stream()
                .filter(order -> order.getStatus() != Order.OrderStatus.Отменен)
                .collect(Collectors.toList());

        // Явно загружаем orderItems и game для каждого заказа, чтобы избежать LazyInitializationException
        completedOrders.forEach(order -> {
            order.getOrderItems().size(); // Инициализируем коллекцию
            order.getOrderItems().forEach(item -> {
                item.getGame().getName(); // Инициализируем связанную игру
            });
        });

        // Группируем по играм и считаем статистику
        Map<Game, SalesAnalyticsData> salesData = completedOrders.stream()
                .flatMap(order -> order.getOrderItems().stream())
                .collect(Collectors.groupingBy(
                        orderItem -> orderItem.getGame(),
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                items -> {
                                    long totalSold = items.stream()
                                            .mapToLong(item -> item.getQuantity())
                                            .sum();
                                    BigDecimal totalRevenue = items.stream()
                                            .map(item -> item.getPriceAtPurchase()
                                                    .multiply(BigDecimal.valueOf(item.getQuantity())))
                                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                                    return new SalesAnalyticsData(totalSold, totalRevenue);
                                }
                        )
                ));

        // Преобразуем в DTO и сортируем по количеству продаж
        return salesData.entrySet().stream()
                .map(entry -> new SalesAnalyticsResponse(
                        entry.getKey().getId(),
                        entry.getKey().getName(),
                        entry.getValue().totalSold,
                        entry.getValue().totalRevenue
                ))
                .sorted((a, b) -> Long.compare(b.getTotalSold(), a.getTotalSold()))
                .collect(Collectors.toList());
    }

    /**
     * Вспомогательный класс для группировки данных о продажах
     */
    private static class SalesAnalyticsData {
        long totalSold;
        BigDecimal totalRevenue;

        SalesAnalyticsData(long totalSold, BigDecimal totalRevenue) {
            this.totalSold = totalSold;
            this.totalRevenue = totalRevenue;
        }
    }

    /**
     * Аналитика отзывов - на какие игры больше всего отзывов и средний рейтинг
     */
    public List<ReviewAnalyticsResponse> getReviewAnalytics() {
        checkAdmin();

        List<Game> allGames = gameRepository.findAll();

        return allGames.stream()
                .map(game -> {
                    Double avgRating = reviewRepository.getAverageRatingByGameId(game.getId());
                    Long reviewCount = reviewRepository.countByGameId(game.getId());
                    return new ReviewAnalyticsResponse(
                            game.getId(),
                            game.getName(),
                            avgRating != null ? avgRating : 0.0,
                            reviewCount != null ? reviewCount : 0L
                    );
                })
                .filter(analytics -> analytics.getReviewCount() > 0) // Только игры с отзывами
                .sorted((a, b) -> Long.compare(b.getReviewCount(), a.getReviewCount())) // Сортировка по количеству отзывов
                .collect(Collectors.toList());
    }

    /**
     * Аналитика оплаты - каким способом чаще оплачивают (Онлайн или При получении)
     */
    public List<PaymentAnalyticsResponse> getPaymentAnalytics() {
        checkAdmin();

        List<Order> allOrders = orderRepository.findAll();
        long totalCount = allOrders.size();

        // Группируем по способу оплаты
        Map<Order.PaymentStatus, Long> paymentCounts = allOrders.stream()
                .collect(Collectors.groupingBy(
                        Order::getPaymentStatus,
                        Collectors.counting()
                ));

        // Преобразуем в DTO
        return paymentCounts.entrySet().stream()
                .map(entry -> {
                    String paymentMethod = entry.getKey().name().replace("_", " ");
                    long orderCount = entry.getValue();
                    double percentage = totalCount > 0 ? (orderCount * 100.0 / totalCount) : 0.0;
                    return new PaymentAnalyticsResponse(
                            paymentMethod,
                            orderCount,
                            totalCount,
                            percentage
                    );
                })
                .collect(Collectors.toList());
    }
}

