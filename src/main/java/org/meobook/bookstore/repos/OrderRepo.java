package org.meobook.bookstore.repos;

import org.meobook.bookstore.models.AppUser;
import org.meobook.bookstore.models.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepo extends JpaRepository<Order, Long> {
    List<Order> findByUserOrderByCreatedAtDesc(AppUser user);

    List<Order> findAllByOrderByCreatedAtDesc();

    Optional<Order> findByIdAndUser(Long id, AppUser user);

    List<Order> findTop5ByOrderByCreatedAtDesc();

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.status <> org.meobook.bookstore.models.OrderStatus.CANCELLED")
    Double sumTotalSales();

    @Query("SELECT oi.bookTitle, SUM(oi.quantity), SUM(oi.subtotal) " +
            "FROM OrderItem oi JOIN oi.order o " +
            "WHERE o.status <> org.meobook.bookstore.models.OrderStatus.CANCELLED " +
            "GROUP BY oi.book.id, oi.bookTitle " +
            "ORDER BY SUM(oi.quantity) DESC")
    List<Object[]> findBestSellingBooks();
}
