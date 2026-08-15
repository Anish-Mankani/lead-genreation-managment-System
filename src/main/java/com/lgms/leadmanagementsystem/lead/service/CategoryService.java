package com.lgms.leadmanagementsystem.lead.service;

import com.lgms.leadmanagementsystem.lead.dao.CategoryDao;
import com.lgms.leadmanagementsystem.lead.model.Category;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryDao categoryDao;

    @CacheEvict(value = "categories", allEntries = true)
    public Category create(Category category) {
        if (categoryDao.existsByName(category.getName())) {
            throw new IllegalArgumentException("Category already exists: " + category.getName());
        }
        return categoryDao.save(category);
    }

    @Cacheable("categories")
    public List<Category> getAll() {
        return categoryDao.findAll();
    }

    public Category getById(Long id) {
        return categoryDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found with id: " + id));
    }

    @CacheEvict(value = "categories", allEntries = true)
    public void delete(Long id) {
        getById(id);
        categoryDao.deleteById(id);
    }
}