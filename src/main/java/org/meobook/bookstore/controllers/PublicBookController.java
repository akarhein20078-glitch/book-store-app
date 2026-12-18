package org.meobook.bookstore.controllers;

import lombok.AllArgsConstructor;
import org.meobook.bookstore.models.Book;
import org.meobook.bookstore.models.Category;
import org.meobook.bookstore.services.BookService;
import org.meobook.bookstore.services.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@AllArgsConstructor
public class PublicBookController {

    private final BookService bookService;
    private final CategoryService categoryService;

    @GetMapping("/books")
    public String browseBooks(@RequestParam(required = false) String q,
                              @RequestParam(required = false) Integer categoryId,
                              Model model) {
        List<Book> books = bookService.search(q, categoryId);
        List<Category> categories = categoryService.getAll();
        model.addAttribute("books", books);
        model.addAttribute("categories", categories);
        model.addAttribute("q", q);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("currentPage", "books");
        return "books/list";
    }

    @GetMapping("/books/{id}")
    public String bookDetail(@PathVariable Long id, Model model) {
        Book book = bookService.findById(id);
        model.addAttribute("book", book);
        model.addAttribute("currentPage", "books");
        return "books/detail";
    }
}
