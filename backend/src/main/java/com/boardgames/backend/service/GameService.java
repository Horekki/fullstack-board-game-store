package com.boardgames.backend.service;

import com.boardgames.backend.dto.request.GameFilterRequest;
import com.boardgames.backend.dto.request.GameRequest;
import com.boardgames.backend.dto.response.GameResponse;
import com.boardgames.backend.entity.Category;
import com.boardgames.backend.entity.Game;
import com.boardgames.backend.exception.BadRequestException;
import com.boardgames.backend.exception.ResourceNotFoundException;
import com.boardgames.backend.repository.CategoryRepository;
import com.boardgames.backend.repository.GameRepository;
import com.boardgames.backend.repository.ReviewRepository;
import com.boardgames.backend.util.GameMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Сервис для работы с играми
 */
@Service
public class GameService {

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    /**
     * Получить все игры с пагинацией
     */
    @Transactional(readOnly = true)
    public Page<GameResponse> getAllGames(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Game> games = gameRepository.findAll(pageable);
        
        // Преобразуем все игры в DTO внутри транзакции
        List<GameResponse> gameResponses = games.getContent().stream()
                .map(game -> {
                    // Принудительно загружаем категории внутри транзакции
                    if (game.getCategories() != null) {
                        game.getCategories().size(); // Загружает lazy коллекцию
                    }
                    Double avgRating = reviewRepository.getAverageRatingByGameId(game.getId());
                    Long reviewCount = reviewRepository.countByGameId(game.getId());
                    return GameMapper.toResponse(game, avgRating, reviewCount != null ? reviewCount.intValue() : 0);
                })
                .collect(Collectors.toList());
        
        // Создаём новый Page с преобразованными данными
        return new org.springframework.data.domain.PageImpl<>(
                gameResponses,
                pageable,
                games.getTotalElements()
        );
    }

    /**
     * Получить игру по ID
     */
    @Transactional(readOnly = true)
    public GameResponse getGameById(Long id) {
        Game game = gameRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Игра не найдена с ID: " + id));
        
        // Принудительно загружаем категории внутри транзакции
        game.getCategories().size(); // Загружает lazy коллекцию
        
        Double avgRating = reviewRepository.getAverageRatingByGameId(id);
        Long reviewCount = reviewRepository.countByGameId(id);
        
        return GameMapper.toResponse(game, avgRating, reviewCount != null ? reviewCount.intValue() : 0);
    }

    /**
     * Поиск и фильтрация игр
     */
    @Transactional(readOnly = true)
    public Page<GameResponse> searchAndFilterGames(GameFilterRequest filterRequest) {
        // Получаем все игры для фильтрации
        List<Game> allGames = gameRepository.findAll();
        
        // Загружаем категории для всех игр
        allGames.forEach(game -> game.getCategories().size());

        // Применяем фильтры
        List<Game> filteredGames = allGames.stream()
                .filter(game -> {
                    // Фильтр по названию
                    if (filterRequest.getName() != null && !filterRequest.getName().isEmpty()) {
                        if (!game.getName().toLowerCase().contains(filterRequest.getName().toLowerCase())) {
                            return false;
                        }
                    }

                    // Фильтр по категориям
                    if (filterRequest.getCategoryIds() != null && !filterRequest.getCategoryIds().isEmpty()) {
                        boolean hasCategory = game.getCategories().stream()
                                .anyMatch(category -> filterRequest.getCategoryIds().contains(category.getId()));
                        if (!hasCategory) {
                            return false;
                        }
                    }

                    // Фильтр по цене
                    if (filterRequest.getMinPrice() != null && game.getPrice().compareTo(filterRequest.getMinPrice()) < 0) {
                        return false;
                    }
                    if (filterRequest.getMaxPrice() != null && game.getPrice().compareTo(filterRequest.getMaxPrice()) > 0) {
                        return false;
                    }

                    // Фильтр по возрасту
                    if (filterRequest.getMaxAge() != null && game.getMinAge() != null && game.getMinAge() > filterRequest.getMaxAge()) {
                        return false;
                    }

                    // Фильтр по количеству игроков
                    if (filterRequest.getMinPlayers() != null && game.getMaxPlayers() != null && game.getMaxPlayers() < filterRequest.getMinPlayers()) {
                        return false;
                    }
                    if (filterRequest.getMaxPlayers() != null && game.getMinPlayers() != null && game.getMinPlayers() > filterRequest.getMaxPlayers()) {
                        return false;
                    }

                    // Фильтр по наличию на складе
                    if (filterRequest.getInStock() != null && filterRequest.getInStock() && (game.getStock() == null || game.getStock() == 0)) {
                        return false;
                    }

                    return true;
                })
                .collect(Collectors.toList());

        // Сортировка
        Sort sort = createSort(filterRequest.getSortBy(), filterRequest.getSortDirection());
        filteredGames.sort((g1, g2) -> {
            for (Sort.Order order : sort) {
                int comparison = 0;
                switch (order.getProperty()) {
                    case "price":
                        comparison = g1.getPrice().compareTo(g2.getPrice());
                        break;
                    case "name":
                        comparison = g1.getName().compareToIgnoreCase(g2.getName());
                        break;
                    case "createdAt":
                        comparison = g1.getCreatedAt().compareTo(g2.getCreatedAt());
                        break;
                    default:
                        comparison = g1.getId().compareTo(g2.getId());
                }
                if (comparison != 0) {
                    return order.isAscending() ? comparison : -comparison;
                }
            }
            return 0;
        });

        // Пагинация
        int page = filterRequest.getPage() != null ? filterRequest.getPage() : 0;
        int size = filterRequest.getSize() != null ? filterRequest.getSize() : 20;
        int start = page * size;
        int end = Math.min(start + size, filteredGames.size());
        List<Game> pagedGames = start < filteredGames.size() ? filteredGames.subList(start, end) : List.of();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Game> gamePage = new org.springframework.data.domain.PageImpl<>(pagedGames, pageable, filteredGames.size());

        // Преобразование в DTO с рейтингами
        return gamePage.map(game -> {
            // Категории уже загружены выше
            Double avgRating = reviewRepository.getAverageRatingByGameId(game.getId());
            Long reviewCount = reviewRepository.countByGameId(game.getId());
            return GameMapper.toResponse(game, avgRating, reviewCount != null ? reviewCount.intValue() : 0);
        });
    }


    /**
     * Создание объекта сортировки
     */
    private Sort createSort(String sortBy, String sortDirection) {
        if (sortBy == null || sortBy.isEmpty()) {
            return Sort.by(Sort.Direction.ASC, "id");
        }

        Sort.Direction direction = "DESC".equalsIgnoreCase(sortDirection) 
                ? Sort.Direction.DESC 
                : Sort.Direction.ASC;

        switch (sortBy.toLowerCase()) {
            case "price":
                return Sort.by(direction, "price");
            case "name":
                return Sort.by(direction, "name");
            case "createdat":
            case "created_at":
                return Sort.by(direction, "createdAt");
            default:
                return Sort.by(Sort.Direction.ASC, "id");
        }
    }

    /**
     * Создать новую игру (только для админа)
     * BR-07: Все атрибуты обязательны
     */
    @Transactional
    public GameResponse createGame(GameRequest request) {
        // Проверка существования игры с таким названием
        if (gameRepository.findByName(request.getName()).isPresent()) {
            throw new BadRequestException("Игра с таким названием уже существует");
        }

        Game game = new Game();
        game.setName(request.getName());
        game.setDescription(request.getDescription());
        game.setImageUrl(request.getImageUrl());
        game.setPrice(request.getPrice());
        game.setStock(request.getStock());
        game.setMinAge(request.getMinAge());
        game.setMinPlayers(request.getMinPlayers());
        game.setMaxPlayers(request.getMaxPlayers());
        game.setPublisher(request.getPublisher());
        game.setDifficultyLevel(request.getDifficultyLevel());

        // Привязка категорий
        if (request.getCategoryIds() != null && !request.getCategoryIds().isEmpty()) {
            Set<Category> categories = new HashSet<>();
            for (Long categoryId : request.getCategoryIds()) {
                Category category = categoryRepository.findById(categoryId)
                        .orElseThrow(() -> new ResourceNotFoundException("Категория не найдена с ID: " + categoryId));
                categories.add(category);
            }
            game.setCategories(categories);
        }

        game = gameRepository.save(game);
        return GameMapper.toResponse(game);
    }

    /**
     * Обновить игру (только для админа)
     */
    @Transactional
    public GameResponse updateGame(Long id, GameRequest request) {
        Game game = gameRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Игра не найдена с ID: " + id));

        // Проверка уникальности названия (если изменилось)
        if (!game.getName().equals(request.getName())) {
            if (gameRepository.findByName(request.getName()).isPresent()) {
                throw new BadRequestException("Игра с таким названием уже существует");
            }
        }

        game.setName(request.getName());
        game.setDescription(request.getDescription());
        game.setImageUrl(request.getImageUrl());
        game.setPrice(request.getPrice());
        game.setStock(request.getStock());
        game.setMinAge(request.getMinAge());
        game.setMinPlayers(request.getMinPlayers());
        game.setMaxPlayers(request.getMaxPlayers());
        game.setPublisher(request.getPublisher());
        game.setDifficultyLevel(request.getDifficultyLevel());

        // Обновление категорий
        if (request.getCategoryIds() != null) {
            Set<Category> categories = new HashSet<>();
            for (Long categoryId : request.getCategoryIds()) {
                Category category = categoryRepository.findById(categoryId)
                        .orElseThrow(() -> new ResourceNotFoundException("Категория не найдена с ID: " + categoryId));
                categories.add(category);
            }
            game.setCategories(categories);
        }

        game = gameRepository.save(game);
        
        Double avgRating = reviewRepository.getAverageRatingByGameId(id);
        Long reviewCount = reviewRepository.countByGameId(id);
        
        return GameMapper.toResponse(game, avgRating, reviewCount != null ? reviewCount.intValue() : 0);
    }

    /**
     * Удалить игру (только для админа)
     */
    @Transactional
    public void deleteGame(Long id) {
        if (!gameRepository.existsById(id)) {
            throw new ResourceNotFoundException("Игра не найдена с ID: " + id);
        }
        gameRepository.deleteById(id);
    }
}

