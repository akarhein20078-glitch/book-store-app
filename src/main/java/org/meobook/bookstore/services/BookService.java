package org.meobook.bookstore.services;

import lombok.AllArgsConstructor;
import org.meobook.bookstore.models.Book;
import org.meobook.bookstore.repos.BookRepo;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

@Service
@AllArgsConstructor
public class BookService {
    private final BookRepo bookRepo;

    public List<Book> getAll() {
        return bookRepo.findAll();
    }

    public List<Book> search(String q, Integer categoryId) {
        boolean hasQuery = q != null && !q.trim().isEmpty();
        boolean hasCategory = categoryId != null;
        if (hasCategory && hasQuery) {
            return bookRepo.searchByCategory(categoryId, q.trim());
        } else if (hasCategory) {
            return bookRepo.findByCategoryId(categoryId);
        } else if (hasQuery) {
            return bookRepo.search(q.trim());
        }
        return bookRepo.findAll();
    }

    public void add(Book book) {
        bookRepo.save(book);
    }

    public void edit(Book book) {
        bookRepo.save(book);
    }

    public Book findById(Long id) {
        return bookRepo.findById(id).orElseThrow(() -> new RuntimeException("No book with that id"));
    }

    public Path coverPath(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return null;
        }
        // Only ever resolve the leaf name to prevent path traversal.
        String safeName = Paths.get(fileName).getFileName().toString();
        return Paths.get("uploads/books").toAbsolutePath().normalize().resolve(safeName);
    }

    public void deleteCoverFile(String fileName) throws IOException {
        Path imagePath = coverPath(fileName);
        if (imagePath != null) {
            Files.deleteIfExists(imagePath);
        }
    }

    public void drop(Long id) throws IOException {
        Book book = bookRepo.findById(id).orElseThrow(() -> new RuntimeException("No book with that id"));
        deleteCoverFile(book.getBookCover());
        bookRepo.delete(book);
    }

    /**
     * Deletes image files in uploads/books that are not referenced by any book record.
     * @return number of files deleted
     */
    public int cleanupUnusedImages() throws IOException {
        Path uploadDir = Paths.get("uploads/books").toAbsolutePath().normalize();
        if (!Files.exists(uploadDir)) {
            return 0;
        }
        Set<String> referenced = new HashSet<>();
        for (Book b : bookRepo.findAll()) {
            if (b.getBookCover() != null && !b.getBookCover().isBlank()) {
                referenced.add(Paths.get(b.getBookCover()).getFileName().toString());
            }
        }
        int deleted = 0;
        try (Stream<Path> files = Files.list(uploadDir)) {
            for (Path p : (Iterable<Path>) files::iterator) {
                if (Files.isRegularFile(p)) {
                    String name = p.getFileName().toString();
                    if (!referenced.contains(name)) {
                        Files.deleteIfExists(p);
                        deleted++;
                    }
                }
            }
        }
        return deleted;
    }
}
