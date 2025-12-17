package com.boardgames.backend.service;

import com.boardgames.backend.dto.request.CreateOrderRequest;
import com.boardgames.backend.dto.request.UpdateOrderStatusRequest;
import com.boardgames.backend.dto.response.OrderResponse;
import com.boardgames.backend.entity.*;
import com.boardgames.backend.exception.BadRequestException;
import com.boardgames.backend.exception.ResourceNotFoundException;
import com.boardgames.backend.exception.UnauthorizedException;
import com.boardgames.backend.repository.*;
import com.boardgames.backend.util.OrderMapper;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * Сервис для работы с заказами
 * BR-05: После оформления заказа количество игр на складе уменьшается
 * BR-06: Статус оплаты меняется только после успешного подтверждения платежа
 * BR-08: Заказ связан с пользователем и содержит одну или несколько игр
 */
@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private PickupPointRepository pickupPointRepository;

    @Autowired
    private UserRepository userRepository;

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
    private boolean isAdmin(User user) {
        return user.getRole() == User.UserRole.Администратор;
    }

    /**
     * Генерирует уникальный 6-значный код для самовывоза заказа
     */
    private String generateUniquePickupCode() {
        Random random = new Random();
        String code;
        int attempts = 0;
        do {
            // Генерируем 6-значный код (от 100000 до 999999)
            int codeNumber = 100000 + random.nextInt(900000);
            code = String.valueOf(codeNumber);
            attempts++;
            
            // Проверяем уникальность (на случай коллизии)
            if (attempts > 10) {
                // Если не удалось сгенерировать за 10 попыток, используем временную метку
                code = String.format("%06d", System.currentTimeMillis() % 1000000);
                break;
            }
        } while (orderRepository.existsByPickupCode(code));
        
        return code;
    }

    /**
     * Получить все заказы текущего пользователя с пагинацией
     */
    @Transactional(readOnly = true)
    public Page<OrderResponse> getMyOrders(int page, int size) {
        User user = getCurrentUser();
        Pageable pageable = PageRequest.of(page, size);
        Page<Order> orders = orderRepository.findByUser(user, pageable);
        
        // Преобразуем все заказы в DTO внутри транзакции
        List<OrderResponse> orderResponses = orders.getContent().stream()
                .map(order -> {
                    // Принудительно загружаем связанные данные
                    if (order.getOrderItems() != null) {
                        order.getOrderItems().size();
                        order.getOrderItems().forEach(item -> {
                            if (item.getGame() != null) {
                                item.getGame().getName(); // Загружаем game
                            }
                        });
                    }
                    if (order.getUser() != null) {
                        order.getUser().getEmail(); // Загружаем user
                    }
                    if (order.getPickupPoint() != null) {
                        order.getPickupPoint().getName(); // Загружаем pickupPoint
                    }
                    return OrderMapper.toResponse(order);
                })
                .collect(Collectors.toList());
        
        return new org.springframework.data.domain.PageImpl<>(
                orderResponses,
                pageable,
                orders.getTotalElements()
        );
    }

    /**
     * Получить заказ по ID
     * Пользователь может видеть только свои заказы, админ - все
     */
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        User user = getCurrentUser();
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Заказ не найден с ID: " + id));

        // Проверка прав: пользователь может видеть только свои заказы, админ - все
        if (!order.getUser().getId().equals(user.getId()) && !isAdmin(user)) {
            throw new UnauthorizedException("Вы не можете просматривать этот заказ");
        }

        // Принудительно загружаем связанные данные
        if (order.getOrderItems() != null) {
            order.getOrderItems().size();
            order.getOrderItems().forEach(item -> {
                if (item.getGame() != null) {
                    item.getGame().getName(); // Загружаем game
                    if (item.getGame().getCategories() != null) {
                        item.getGame().getCategories().size(); // Загружаем категории
                    }
                }
            });
        }
        if (order.getUser() != null) {
            order.getUser().getEmail(); // Загружаем user
        }
        if (order.getPickupPoint() != null) {
            order.getPickupPoint().getName(); // Загружаем pickupPoint
        }

        return OrderMapper.toResponse(order);
    }

    /**
     * Оформить заказ из корзины
     * BR-05: Уменьшение количества игр на складе
     * BR-08: Заказ содержит игры из корзины пользователя
     */
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        User user = getCurrentUser();

        // Получаем все товары из корзины пользователя
        List<Cart> cartItems = cartRepository.findByUser(user);
        if (cartItems.isEmpty()) {
            throw new BadRequestException("Корзина пуста");
        }

        // Проверяем пункт выдачи
        PickupPoint pickupPoint = pickupPointRepository.findById(request.getPickupPointId())
                .orElseThrow(() -> new ResourceNotFoundException("Пункт выдачи не найден с ID: " + request.getPickupPointId()));

        // Проверяем наличие товаров и уменьшаем stock
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (Cart cartItem : cartItems) {
            Game game = cartItem.getGame();
            int quantity = cartItem.getQuantity();

            // Проверка наличия товара на складе
            if (game.getStock() == null || game.getStock() < quantity) {
                throw new BadRequestException("Недостаточно товара на складе: " + game.getName() + ". Доступно: " + game.getStock());
            }

            // Уменьшаем количество на складе
            game.setStock(game.getStock() - quantity);
            gameRepository.save(game);

            // Создаем позицию заказа
            OrderItem orderItem = new OrderItem();
            orderItem.setGame(game);
            orderItem.setQuantity(quantity);
            orderItem.setPriceAtPurchase(game.getPrice());
            orderItems.add(orderItem);

            // Вычисляем общую сумму
            totalAmount = totalAmount.add(game.getPrice().multiply(BigDecimal.valueOf(quantity)));
        }

        // Определяем статус оплаты
        // Если оплата онлайн - статус "При получении" (пока не оплачено), изменится на "Онлайн" после подтверждения Stripe
        // Если оплата при получении - статус "При получении"
        Order.PaymentStatus paymentStatus = Order.PaymentStatus.При_получении;

        // Генерируем уникальный 6-значный код для самовывоза
        String pickupCode = generateUniquePickupCode();

        // Создаем заказ
        Order order = new Order();
        order.setUser(user);
        order.setPickupPoint(pickupPoint);
        order.setStatus(Order.OrderStatus.В_обработке);
        order.setPaymentStatus(paymentStatus);
        order.setTotalAmount(totalAmount);
        order.setPickupCode(pickupCode);
        order = orderRepository.save(order);

        // Сохраняем позиции заказа
        for (OrderItem orderItem : orderItems) {
            orderItem.setOrder(order);
            orderItemRepository.save(orderItem);
        }

        // Очищаем корзину
        cartRepository.deleteByUser(user);

        return OrderMapper.toResponse(order);
    }

    /**
     * Обновить статус заказа (только для админа)
     */
    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, UpdateOrderStatusRequest request) {
        User user = getCurrentUser();
        if (!isAdmin(user)) {
            throw new UnauthorizedException("Только администратор может изменять статус заказа");
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Заказ не найден с ID: " + orderId));

        // Преобразуем строку статуса в enum
        Order.OrderStatus newStatus;
        try {
            newStatus = Order.OrderStatus.valueOf(request.getStatus().replace(" ", "_"));
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Неверный статус заказа: " + request.getStatus());
        }

        order.setStatus(newStatus);
        order = orderRepository.save(order);

        return OrderMapper.toResponse(order);
    }

    /**
     * Обновить статус оплаты заказа (после подтверждения платежа Stripe)
     * BR-06: Статус оплаты меняется только после успешного подтверждения платежа
     */
    @Transactional
    public void updatePaymentStatus(Long orderId, Order.PaymentStatus paymentStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Заказ не найден с ID: " + orderId));

        order.setPaymentStatus(paymentStatus);
        orderRepository.save(order);
    }

    /**
     * Получить все заказы (только для админа)
     */
    @Transactional(readOnly = true)
    public Page<OrderResponse> getAllOrders(int page, int size) {
        User user = getCurrentUser();
        if (!isAdmin(user)) {
            throw new UnauthorizedException("Только администратор может просматривать все заказы");
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<Order> orders = orderRepository.findAll(pageable);
        
        // Преобразуем все заказы в DTO внутри транзакции
        List<OrderResponse> orderResponses = orders.getContent().stream()
                .map(order -> {
                    // Принудительно загружаем связанные данные
                    if (order.getOrderItems() != null) {
                        order.getOrderItems().size();
                        order.getOrderItems().forEach(item -> {
                            if (item.getGame() != null) {
                                item.getGame().getName();
                            }
                        });
                    }
                    if (order.getUser() != null) {
                        order.getUser().getEmail();
                    }
                    if (order.getPickupPoint() != null) {
                        order.getPickupPoint().getName();
                    }
                    return OrderMapper.toResponse(order);
                })
                .collect(Collectors.toList());
        
        return new org.springframework.data.domain.PageImpl<>(
                orderResponses,
                pageable,
                orders.getTotalElements()
        );
    }
}

