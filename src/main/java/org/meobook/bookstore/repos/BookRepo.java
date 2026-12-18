package org.meobook.bookstore.repos;

import org.meobook.bookstore.models.Book;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepo extends JpaRepository<Book, Long> {
    List<Book> findByCategoryId(Integer categoryId);

    long countByCategoryId(Integer categoryId);

    @Query("SELECT b FROM Book b WHERE " +
            "LOWER(b.title) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
            "LOWER(b.author) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
            "LOWER(b.description) LIKE LOWER(CONCAT('%', :q, '%'))")
    List<Book> search(@Param("q") String q);

    @Query("SELECT b FROM Book b WHERE b.category.id = :categoryId AND (" +
            "LOWER(b.title) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
            "LOWER(b.author) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
            "LOWER(b.description) LIKE LOWER(CONCAT('%', :q, '%')))")
    List<Book> searchByCategory(@Param("categoryId") Integer categoryId, @Param("q") String q);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Book b WHERE b.id = :id")
    Optional<Book> findByIdForUpdate(@Param("id") Long id);

    @Query("SELECT COUNT(b) FROM Book b WHERE b.stock > 0")
    long countInStock();

    @Query("SELECT COUNT(b) FROM Book b WHERE b.stock IS NULL OR b.stock <= 0")
    long countOutOfStock();

    @Query("SELECT COALESCE(SUM(b.stock), 0) FROM Book b")
    Long sumStock();
}
