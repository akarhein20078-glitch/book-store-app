package org.meobook.bookstore.services;

import lombok.AllArgsConstructor;
import org.meobook.bookstore.models.AppUser;
import org.meobook.bookstore.models.Book;
import org.meobook.bookstore.models.Cart;
import org.meobook.bookstore.models.CartItem;
import org.meobook.bookstore.repos.BookRepo;
import org.meobook.bookstore.repos.CartItemRepo;
import org.meobook.bookstore.repos.CartRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@AllArgsConstructor
public class CartService {

    private final CartRepo cartRepo;
    private final CartItemRepo cartItemRepo;
    private final BookRepo bookRepo;
    private final UserService userService;

    @Transactional
    public Cart getOrCreateCartForCurrentUser() {
        AppUser user = userService.getCurrentUser();
        return cartRepo.findByUserId(user.getId()).orElseGet(() -> {
            Cart cart = new Cart();
            cart.setUser(user);
            return cartRepo.save(cart);
        });
    }

    @Transactional(readOnly = true)
    public Cart getCartForCurrentUser() {
        AppUser user = userService.getCurrentUser();
        return cartRepo.findByUserId(user.getId()).orElseGet(() -> {
            Cart cart = new Cart();
            cart.setUser(user);
            return cart;
        });
    }

    @Transactional
    public void addToCart(Long bookId, Integer quantity) {
        int qty = validateQuantity(quantity);
        Book book = bookRepo.findById(bookId).orElseThrow(() -> new IllegalArgumentException("Book not found."));
        int stock = book.getStock() != null ? book.getStock() : 0;
        if (stock <= 0) {
            throw new IllegalArgumentException("This book is out of stock.");
        }

        Cart cart = getOrCreateCartForCurrentUser();
        Optional<CartItem> existingOpt = cartItemRepo.findByCartAndBook(cart, book);
        if (existingOpt.isPresent()) {
            CartItem existing = existingOpt.get();
            int newQty = existing.getQuantity() + qty;
            if (newQty > stock) {
                throw new IllegalArgumentException("Only " + stock + " item(s) available in stock.");
            }
            existing.setQuantity(newQty);
            cartItemRepo.save(existing);
        } else {
            if (qty > stock) {
                throw new IllegalArgumentException("Only " + stock + " item(s) available in stock.");
            }
            CartItem item = new CartItem();
            item.setCart(cart);
            item.setBook(book);
            item.setQuantity(qty);
            cart.getItems().add(item);
            cartItemRepo.save(item);
        }
    }

    @Transactional
    public void updateQuantity(Long cartItemId, Integer quantity) {
        int qty = validateQuantity(quantity);
        Cart cart = getOrCreateCartForCurrentUser();
        CartItem item = cartItemRepo.findByIdAndCart(cartItemId, cart)
                .orElseThrow(() -> new IllegalArgumentException("Cart item not found."));
        Book book = item.getBook();
        int stock = (book != null && book.getStock() != null) ? book.getStock() : 0;
        if (stock <= 0) {
            throw new IllegalArgumentException("This book is out of stock.");
        }
        if (qty > stock) {
            throw new IllegalArgumentException("Only " + stock + " item(s) available in stock.");
        }
        item.setQuantity(qty);
        cartItemRepo.save(item);
    }

    @Transactional
    public void removeItem(Long cartItemId) {
        Cart cart = getOrCreateCartForCurrentUser();
        CartItem item = cartItemRepo.findByIdAndCart(cartItemId, cart)
                .orElseThrow(() -> new IllegalArgumentException("Cart item not found."));
        cart.getItems().remove(item);
        cartItemRepo.delete(item);
    }

    @Transactional
    public void clearCart() {
        Cart cart = getOrCreateCartForCurrentUser();
        cart.getItems().clear();
        cartRepo.save(cart);
    }

    private int validateQuantity(Integer quantity) {
        if (quantity == null || quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }
        if (quantity > 100) {
            throw new IllegalArgumentException("Quantity is too large.");
        }
        return quantity;
    }
}
