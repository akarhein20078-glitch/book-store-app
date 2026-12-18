package org.meobook.bookstore.services;

import lombok.AllArgsConstructor;
import org.meobook.bookstore.exceptions.CategoryNotFoundException;
import org.meobook.bookstore.models.Category;
import org.meobook.bookstore.repos.BookRepo;
import org.meobook.bookstore.repos.CategoryRepo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class CategoryService {
    private final CategoryRepo categoryRepo;
    private final BookRepo bookRepo;

    public List<Category> getAll() {
        return categoryRepo.findAll();
    }

    public Category findById(Integer id) {
        return categoryRepo.findById(id).orElseThrow(() -> new CategoryNotFoundException("No Category with that id"));
    }

    public long countBooks(Integer categoryId) {
        return bookRepo.countByCategoryId(categoryId);
    }

    public void add(String name) {
        String normalized = normalizeName(name);
        categoryRepo.findByNameIgnoreCase(normalized).ifPresent(c -> {
            throw new IllegalArgumentException("Category name already exists.");
        });
        Category category = new Category();
        category.setName(normalized);
        categoryRepo.save(category);
    }

    public void editCategory(Integer id, String name) {
        Category exiCategory = categoryRepo.findById(id).orElseThrow(() -> new CategoryNotFoundException("No Category with that id"));
        String normalized = normalizeName(name);
        categoryRepo.findByNameIgnoreCase(normalized).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new IllegalArgumentException("Category name already exists.");
            }
        });
        exiCategory.setName(normalized);
        categoryRepo.save(exiCategory);
    }

    public void drop(Integer id) {
        Category category = categoryRepo.findById(id).orElseThrow(() -> new CategoryNotFoundException("No Category with that id"));
        long bookCount = bookRepo.countByCategoryId(id);
        if (bookCount > 0) {
            throw new IllegalStateException("Cannot delete category '" + category.getName() + "' because it is assigned to " + bookCount + " book(s). Reassign or delete those books first.");
        }
        categoryRepo.delete(category);
    }

    private String normalizeName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name is required.");
        }
        return name.trim();
    }
}
