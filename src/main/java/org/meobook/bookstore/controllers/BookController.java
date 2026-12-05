package org.meobook.bookstore.controllers;

import lombok.AllArgsConstructor;
import org.meobook.bookstore.dtos.BookDto;
import org.meobook.bookstore.models.Book;
import org.meobook.bookstore.models.Category;
import org.meobook.bookstore.services.BookService;
import org.meobook.bookstore.services.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

@Controller
@AllArgsConstructor
@RequestMapping("manager/books")
public class BookController {

    private static final String UPLOAD_DIR = "uploads/books";
    @Autowired
    private final BookService bookService;

    @Autowired
    private final CategoryService categoryService;

    @GetMapping
    public String allBooks(Model model){
        List<Book> books = bookService.getAll();
        List<Category> categories = categoryService.getAll();
        model.addAttribute("categories", categories);
        model.addAttribute("books", books);
        model.addAttribute("currentPage","books");
        return "admin/book/all";
    }

    @GetMapping("add")
    public String addPage(Model model){
        List<Category> categories = categoryService.getAll();
        model.addAttribute("categories", categories);
        return "admin/book/add";
    }

    private String saveFile(MultipartFile file){
        try {
            Path uploadPath = Path.of(UPLOAD_DIR);
            if (!Files.exists(uploadPath)){
                Files.createDirectories(uploadPath);
            }
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path filePath = uploadPath.resolve(fileName);
            Files.copy(file.getInputStream(),filePath);

            return fileName;
        }catch (IOException e){
            System.out.println("Error Saving File" + e.getMessage());
            return null;
        }
    }

    @PostMapping("add")
    public String addBook(@ModelAttribute BookDto bookDto){

        Book book = new Book();
        if (!bookDto.getBookCover().isEmpty()){
            String fileName = saveFile(bookDto.getBookCover());
            book.setBookCover(fileName);
        }

        book.setTitle(bookDto.getTitle());
        book.setAuthor(bookDto.getAuthor());
        book.setPublishedDate(bookDto.getPublishedDate());
        book.setDescription(bookDto.getDescription());
        book.setPrice(bookDto.getPrice());

        Category category = categoryService.findById(bookDto.getCategoryId());
        book.setCategory(category);

        bookService.add(book);
        return "redirect:/manager/books";
    }

    @GetMapping("edit/{id}")
    public String editPage(@PathVariable Long id, Model model){
        Book book = bookService.findById(id);
        List<Category> categories = categoryService.getAll();
        model.addAttribute("categories", categories);
        model.addAttribute("book", book);
        return "admin/book/edit";
    }

    @PostMapping("edit/{id}")
    public String editBook(@PathVariable Long id, @ModelAttribute BookDto bookDto){
        Book book = bookService.findById(id);
        book.setTitle(bookDto.getTitle());
        book.setAuthor(bookDto.getAuthor());
        book.setDescription(bookDto.getDescription());
        book.setPrice(bookDto.getPrice());
        book.setPublishedDate(bookDto.getPublishedDate());
        book.setCategory(categoryService.findById(bookDto.getCategoryId()));

        if (!bookDto.getBookCover().isEmpty()){
            String fileName = saveFile(bookDto.getBookCover());
            book.setBookCover(fileName);
        }
        bookService.edit(book);
        return "redirect:/manager/books";
    }

    @GetMapping("drop/{id}")
    public String dropBook(@PathVariable Long id) throws IOException {
        bookService.drop(id);
        return "redirect:/manager/books";
    }

    @GetMapping("bycategory/{id}")
    public String bookByCategory(@PathVariable Integer id, Model model){
        Category category = categoryService.findById(id);
        Set<Book> books = category.getBooks();
        List<Category> categories = categoryService.getAll();
        model.addAttribute("categories", categories);
        model.addAttribute("books", books);
        return "admin/book/all";
    }
}
