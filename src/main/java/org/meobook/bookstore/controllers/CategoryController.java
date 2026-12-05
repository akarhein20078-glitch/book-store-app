package org.meobook.bookstore.controllers;

import lombok.AllArgsConstructor;
import org.meobook.bookstore.models.Category;
import org.meobook.bookstore.services.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@AllArgsConstructor
@RequestMapping("/manager/categories")
public class CategoryController {
    @Autowired
    private final CategoryService categoryService;

    @GetMapping("")
    public String allCategories(Model model){
        List<Category> categories = categoryService.getAll();
        model.addAttribute("categories", categories);
        model.addAttribute("currentPage","categories");
        return "admin/category/all";
    }

    @GetMapping("add")
    public String addPage(){
        return "admin/category/add";
    }

    @PostMapping("add")
    public String addCategory(@RequestParam String name){
        categoryService.add(name);
        return "redirect:/manager/categories";
    }

    @GetMapping("edit/{id}")
    public String editPage(@PathVariable Integer id, Model model){
        Category category = categoryService.findById(id);
        model.addAttribute("category", category);
        return "admin/category/edit";
    }

    @PostMapping("edit/{id}")
    public String editCategory(@PathVariable Integer id, @RequestParam String name){
        categoryService.editCategory(id, name);
        return "redirect:/manager/categories";
    }

    @GetMapping("drop/{id}")
    public String dropCategory(@PathVariable Integer id){
        categoryService.drop(id);
        return "redirect:/manager/categories";
    }

}
