package org.meobook.bookstore.controllers;

import lombok.AllArgsConstructor;
import org.meobook.bookstore.dtos.BookDto;
import org.meobook.bookstore.models.Book;
import org.meobook.bookstore.models.Category;
import org.meobook.bookstore.services.BookService;
import org.meobook.bookstore.services.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Controller
@AllArgsConstructor
@RequestMapping("/manager/books")
public class BookController {

    private static final Path UPLOAD_DIR = Paths.get("uploads/books");
    private final BookService bookService;
    private final CategoryService categoryService;

    @GetMapping
    public String allBooks(@RequestParam(required = false) String q,
                           @RequestParam(required = false) Integer categoryId,
                           Model model) {
        List<Book> books = bookService.search(q, categoryId);
        List<Category> categories = categoryService.getAll();
        model.addAttribute("categories", categories);
        model.addAttribute("books", books);
        model.addAttribute("q", q);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("currentPage", "books");
        return "admin/book/all";
    }

    @GetMapping("/add")
    public String addPage(Model model) {
        List<Category> categories = categoryService.getAll();
        model.addAttribute("categories", categories);
        model.addAttribute("currentPage", "books");
        return "admin/book/add";
    }

    private String saveFile(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }
        Path uploadDir = UPLOAD_DIR.toAbsolutePath().normalize();
        if (!Files.exists(uploadDir)) {
            Files.createDirectories(uploadDir);
        }
        String original = file.getOriginalFilename();
        String safeOriginal = (original == null ? "cover" : original).replaceAll("[^a-zA-Z0-9._-]", "_");
        if (safeOriginal.isBlank()) {
            safeOriginal = "cover";
        }
        String fileName = System.currentTimeMillis() + "_" + safeOriginal;
        Path filePath = uploadDir.resolve(fileName).normalize();
        // Ensure the resolved path stays within the upload directory.
        if (!filePath.startsWith(uploadDir)) {
            throw new IOException("Invalid file path");
        }
        try (var inputStream = file.getInputStream()) {
            Files.copy(inputStream, filePath);
        }
        return fileName;
    }

    @PostMapping("/add")
    public String addBook(@ModelAttribute BookDto bookDto, RedirectAttributes redirectAttributes) throws IOException {
        Book book = new Book();
        if (bookDto.getBookCover() != null && !bookDto.getBookCover().isEmpty()) {
            String fileName = saveFile(bookDto.getBookCover());
            book.setBookCover(fileName);
        }

        book.setTitle(bookDto.getTitle());
        book.setAuthor(bookDto.getAuthor());
        book.setPublishedDate(bookDto.getPublishedDate());
        book.setDescription(bookDto.getDescription());
        book.setPrice(bookDto.getPrice());
        book.setStock(bookDto.getStock() != null ? bookDto.getStock() : 0);

        Category category = categoryService.findById(bookDto.getCategoryId());
        book.setCategory(category);

        bookService.add(book);
        redirectAttributes.addFlashAttribute("successMessage", "Book added successfully.");
        return "redirect:/manager/books";
    }

    @GetMapping("/edit/{id}")
    public String editPage(@PathVariable Long id, Model model) {
        Book book = bookService.findById(id);
        List<Category> categories = categoryService.getAll();
        model.addAttribute("categories", categories);
        model.addAttribute("book", book);
        model.addAttribute("currentPage", "books");
        return "admin/book/edit";
    }

    @PostMapping("/edit/{id}")
    public String editBook(@PathVariable Long id, @ModelAttribute BookDto bookDto, RedirectAttributes redirectAttributes) throws IOException {
        Book book = bookService.findById(id);
        book.setTitle(bookDto.getTitle());
        book.setAuthor(bookDto.getAuthor());
        book.setDescription(bookDto.getDescription());
        book.setPrice(bookDto.getPrice());
        book.setStock(bookDto.getStock() != null ? bookDto.getStock() : 0);
        book.setPublishedDate(bookDto.getPublishedDate());
        book.setCategory(categoryService.findById(bookDto.getCategoryId()));

        if (bookDto.getBookCover() != null && !bookDto.getBookCover().isEmpty()) {
            String oldCover = book.getBookCover();
            String fileName = saveFile(bookDto.getBookCover());
            book.setBookCover(fileName);
            // Remove old cover after the new one is saved successfully.
            bookService.deleteCoverFile(oldCover);
        }
        bookService.edit(book);
        redirectAttributes.addFlashAttribute("successMessage", "Book updated successfully.");
        return "redirect:/manager/books";
    }

    @PostMapping("/drop/{id}")
    public String dropBook(@PathVariable Long id, RedirectAttributes redirectAttributes) throws IOException {
        bookService.drop(id);
        redirectAttributes.addFlashAttribute("successMessage", "Book deleted successfully.");
        return "redirect:/manager/books";
    }

    @GetMapping("/detail/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Book book = bookService.findById(id);
        model.addAttribute("book", book);
        model.addAttribute("currentPage", "books");
        return "admin/book/detail";
    }

    @GetMapping("/bycategory/{id}")
    public String bookByCategory(@PathVariable Integer id) {
        // Keep legacy URL working; delegate to the main listing with filter.
        return "redirect:/manager/books?categoryId=" + id;
    }

    @PostMapping("/cleanup-images")
    public String cleanupImages(RedirectAttributes redirectAttributes) throws IOException {
        int deleted = bookService.cleanupUnusedImages();
        redirectAttributes.addFlashAttribute("successMessage", "Cleanup complete. Removed " + deleted + " unused image(s).");
        return "redirect:/manager/books";
    }
}
