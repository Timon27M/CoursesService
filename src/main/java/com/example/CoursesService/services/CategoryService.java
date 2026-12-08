package com.example.CoursesService.services;

import com.example.CoursesService.entities.Category;
import com.example.CoursesService.exceptions.CategoryNotFoundException;
import com.example.CoursesService.exceptions.DuplicateEntityException;
import com.example.CoursesService.exceptions.InvalidOperationException;
import com.example.CoursesService.repositoreis.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;

    @Transactional
    public Category createCategory(String name) {
        if (categoryRepository.existsByName(name)) {
            throw new DuplicateEntityException("Категория с названием '" + name + "' уже существует");
        }
        return categoryRepository.save(new Category(name));
    }

    @Transactional(readOnly = true)
    public Category getById(UUID id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public Category getByName(String name) {
        return categoryRepository.findByName(name)
                .orElseThrow(() -> new CategoryNotFoundException(name));
    }

    @Transactional(readOnly = true)
    public List<Category> getAll() {
        return categoryRepository.findAll();
    }

    @Transactional
    public Category updateName(UUID id, String newName) {
        Category category = getById(id);
        if (!category.getName().equals(newName) && categoryRepository.existsByName(newName)) {
            throw new DuplicateEntityException("Категория с названием '" + newName + "' уже существует");
        }
        category.setName(newName);
        return categoryRepository.save(category);
    }

    @Transactional
    public void deleteCategory(UUID id) {
        Category category = getById(id);
        // Защита: не удаляем категорию, если в ней есть курсы (иначе FK-ошибка или потеря данных)
        if (!category.getCourses().isEmpty()) {
            throw new InvalidOperationException(
                    "Нельзя удалить категорию '" + category.getName() + "': в ней есть курсы ("
                            + category.getCourses().size() + ")");
        }
        categoryRepository.delete(category);
    }
}