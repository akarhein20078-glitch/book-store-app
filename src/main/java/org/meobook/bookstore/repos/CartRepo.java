package org.meobook.bookstore.repos;

import org.meobook.bookstore.models.AppUser;
import org.meobook.bookstore.models.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartRepo extends JpaRepository<Cart, Long> {
    Optional<Cart> findByUser(AppUser user);

    Optional<Cart> findByUserId(Long userId);
}
