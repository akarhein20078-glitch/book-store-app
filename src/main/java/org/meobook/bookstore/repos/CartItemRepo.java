package org.meobook.bookstore.repos;

import org.meobook.bookstore.models.Cart;
import org.meobook.bookstore.models.CartItem;
import org.meobook.bookstore.models.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartItemRepo extends JpaRepository<CartItem, Long> {
    Optional<CartItem> findByCartAndBook(Cart cart, Book book);

    Optional<CartItem> findByIdAndCart(Long id, Cart cart);
}
