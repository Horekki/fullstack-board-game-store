package com.boardgames.backend.service;

import com.boardgames.backend.dto.request.CategoryRequest;
import com.boardgames.backend.dto.response.CategoryResponse;
import com.boardgames.backend.entity.Category;
import com.boardgames.backend.exception.BadRequestException;
import com.boardgames.backend.exception.ResourceNotFoundException;
import com.boardgames.backend.repository.CategoryRepository;
import com.boardgames.backend.util.CategoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Сервис для работы с категориями
 */
@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    /**
     * Получить все категории
     */
    public List<CategoryResponse> getAllCategories() {
        List<Category> categories = categoryRepository.findAll();
        return CategoryMapper.toResponseList(categories);
    }

    /**
     * Получить категорию по ID
     */
    public CategoryResponse getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Категория не найдена с ID: " + id));
        return CategoryMapper.toResponse(category);
    }

    /**
     * Создать новую категорию (только для админа)
     */
    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        // Проверка уникальности названия
        if (categoryRepository.existsByNameRu(request.getNameRu())) {
            throw new BadRequestException("Категория с таким названием уже существует");
        }

        Category category = new Category();
        category.setNameRu(request.getNameRu());
        category = categoryRepository.save(category);
        return CategoryMapper.toResponse(category);
    }

    /**
     * Обновить категорию (только для админа)
     */
    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Категория не найдена с ID: " + id));

        // Проверка уникальности названия (если изменилось)
        if (!category.getNameRu().equals(request.getNameRu())) {
            if (categoryRepository.existsByNameRu(request.getNameRu())) {
                throw new BadRequestException("Категория с таким названием уже существует");
            }
        }

        category.setNameRu(request.getNameRu());
        category = categoryRepository.save(category);
        return CategoryMapper.toResponse(category);
    }

    /**
     * Удалить категорию (только для админа)
     */
    @Transactional
    public void deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Категория не найдена с ID: " + id);
        }
        categoryRepository.deleteById(id);
    }
}

