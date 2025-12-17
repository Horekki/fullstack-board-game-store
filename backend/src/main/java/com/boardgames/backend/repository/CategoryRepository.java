package com.boardgames.backend.repository;

import com.boardgames.backend.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    
    // Поиск категории по названию
    Optional<Category> findByNameRu(String nameRu);
    
    // Проверка существования категории по названию
    boolean existsByNameRu(String nameRu);
}

