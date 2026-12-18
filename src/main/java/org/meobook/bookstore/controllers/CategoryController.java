package org.meobook.bookstore.controllers;

import lombok.AllArgsConstructor;
import org.meobook.bookstore.models.Category;
import org.meobook.bookstore.services.CategoryService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@AllArgsConstructor
@RequestMapping("/manager/categories")
public class CategoryController {
    private final CategoryService categoryService;

    @GetMapping("")
    public String allCategories(Model model) {
        List<Category> categories = categoryService.getAll();
        Map<Integer, Long> bookCounts = new LinkedHashMap<>();
        for (Category category : categories) {
            bookCounts.put(category.getId(), categoryService.countBooks(category.getId()));
        }
        model.addAttribute("categories", categories);
        model.addAttribute("bookCounts", bookCounts);
        model.addAttribute("currentPage", "categories");
        return "admin/category/all";
    }

    @GetMapping("/add")
    public String addPage(Model model) {
        model.addAttribute("currentPage", "categories");
        return "admin/category/add";
    }

    @PostMapping("/add")
    public String addCategory(@RequestParam String name, Model model, RedirectAttributes redirectAttributes) {
        try {
            categoryService.add(name);
            redirectAttributes.addFlashAttribute("successMessage", "Category added successfully.");
            return "redirect:/manager/categories";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("name", name);
            model.addAttribute("currentPage", "categories");
            return "admin/category/add";
        } catch (DataIntegrityViolationException e) {
            model.addAttribute("errorMessage", "Category name already exists.");
            model.addAttribute("name", name);
            model.addAttribute("currentPage", "categories");
            return "admin/category/add";
        }
    }

    @GetMapping("/edit/{id}")
    public String editPage(@PathVariable Integer id, Model model) {
        Category category = categoryService.findById(id);
        model.addAttribute("category", category);
        model.addAttribute("currentPage", "categories");
        return "admin/category/edit";
    }

    @PostMapping("/edit/{id}")
    public String editCategory(@PathVariable Integer id, @RequestParam String name, Model model, RedirectAttributes redirectAttributes) {
        try {
            categoryService.editCategory(id, name);
            redirectAttributes.addFlashAttribute("successMessage", "Category updated successfully.");
            return "redirect:/manager/categories";
        } catch (IllegalArgumentException e) {
            Category category = categoryService.findById(id);
            category.setName(name);
            model.addAttribute("category", category);
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("currentPage", "categories");
            return "admin/category/edit";
        } catch (DataIntegrityViolationException e) {
            Category category = categoryService.findById(id);
            category.setName(name);
            model.addAttribute("category", category);
            model.addAttribute("errorMessage", "Category name already exists.");
            model.addAttribute("currentPage", "categories");
            return "admin/category/edit";
        }
    }

    @PostMapping("/drop/{id}")
    public String dropCategory(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.drop(id);
            redirectAttributes.addFlashAttribute("successMessage", "Category deleted successfully.");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Cannot delete this category because it is still assigned to books.");
        }
        return "redirect:/manager/categories";
    }
}
