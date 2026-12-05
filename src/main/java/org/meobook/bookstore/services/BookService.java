package org.meobook.bookstore.services;

import lombok.AllArgsConstructor;
import org.meobook.bookstore.models.Book;
import org.meobook.bookstore.repos.BookRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Service
@AllArgsConstructor
public class BookService {
    @Autowired
    private final BookRepo bookRepo;

    public List<Book> getAll(){
        List<Book> books = bookRepo.findAll();
        return books;
    }

    public void add(Book book){
        bookRepo.save(book);
    }

    public void edit(Book book){
        bookRepo.save(book);
    }

    public Book findById(Long id){
        Book book = bookRepo.findById(id).orElseThrow(() -> new RuntimeException("No book with that id"));
        return book;
    }

    public void drop(Long id) throws IOException {
        Book book = bookRepo.findById(id).orElseThrow(() -> new RuntimeException("No book with that id"));
        if (book.getBookCover() != null){
            Path imagePath = Paths.get("uploads/books",
                    Paths.get(book.getBookCover()).getFileName().toString());
            Files.deleteIfExists(imagePath);
        }
        bookRepo.delete(book);
    }
}
