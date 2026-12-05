package org.meobook.bookstore.services;

import lombok.AllArgsConstructor;
import org.meobook.bookstore.exceptions.CategoryNotFoundException;
import org.meobook.bookstore.models.Category;
import org.meobook.bookstore.models.Role;
import org.meobook.bookstore.repos.CategoryRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class CategoryService {
    @Autowired
    private final CategoryRepo categoryRepo;

    public List<Category> getAll(){
        List<Category> categories = categoryRepo.findAll();
        return categories;
    }

    public Category findById(Integer id){
        Category category = categoryRepo.findById(id).orElseThrow(() -> new CategoryNotFoundException("No Category with that id"));
        return category;
    }

    public void add(String name){
        Category category = new Category();
        category.setName(name);
        categoryRepo.save(category);
    }

    public void editCategory(Integer id, String name){
        Category exiCategory = categoryRepo.findById(id).orElseThrow(() -> new CategoryNotFoundException("No Category with that id"));
        if(exiCategory != null){
            exiCategory.setName(name);
            categoryRepo.save(exiCategory);
        }
    }

    public void drop(Integer id){
        Category category = categoryRepo.findById(id).orElseThrow(() -> new CategoryNotFoundException("No Category with that id"));
        if(category != null){
            categoryRepo.delete(category);
        }
    }
}
