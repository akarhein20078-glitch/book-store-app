package org.meobook.bookstore.services;

import lombok.AllArgsConstructor;
import org.meobook.bookstore.models.*;
import org.meobook.bookstore.repos.BookRepo;
import org.meobook.bookstore.repos.CartRepo;
import org.meobook.bookstore.repos.OrderRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
public class OrderService {

    private final OrderRepo orderRepo;
    private final CartRepo cartRepo;
    private final BookRepo bookRepo;
    private final CartService cartService;
    private final UserService userService;

    @Transactional(readOnly = true)
    public List<Order> getMyOrders() {
        AppUser user = userService.getCurrentUser();
        return orderRepo.findByUserOrderByCreatedAtDesc(user);
    }

    @Transactional(readOnly = true)
    public Order getMyOrder(Long id) {
        AppUser user = userService.getCurrentUser();
        return orderRepo.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("Order not found."));
    }

    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        return orderRepo.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public Order getOrderById(Long id) {
        return orderRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Order not found."));
    }

    @Transactional
    public Order placeOrder(String shippingName, String shippingAddress, String shippingPhone) {
        String name = requireText(shippingName, "Full name is required.");
        String address = requireText(shippingAddress, "Shipping address is required.");
        String phone = requireText(shippingPhone, "Phone number is required.");

        Cart cart = cartService.getOrCreateCartForCurrentUser();
        List<CartItem> cartItems = cart.getItems();
        if (cartItems == null || cartItems.isEmpty()) {
            throw new IllegalArgumentException("Your cart is empty.");
        }

        Order order = new Order();
        order.setUser(userService.getCurrentUser());
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);
        order.setShippingName(name);
        order.setShippingAddress(address);
        order.setShippingPhone(phone);

        double total = 0.0;
        for (CartItem cartItem : cartItems) {
            Book book = bookRepo.findByIdForUpdate(cartItem.getBook().getId())
                    .orElseThrow(() -> new IllegalArgumentException("A book in your cart no longer exists."));

            int qty = cartItem.getQuantity() == null ? 0 : cartItem.getQuantity();
            if (qty < 1) {
                throw new IllegalArgumentException("Invalid quantity for " + book.getTitle() + ".");
            }

            int stock = book.getStock() == null ? 0 : book.getStock();
            if (stock < qty) {
                throw new IllegalArgumentException("Not enough stock for '" + book.getTitle() + "'. Available: " + stock + ".");
            }

            double unitPrice = book.getPrice() == null ? 0.0 : book.getPrice();
            if (unitPrice < 0) {
                throw new IllegalArgumentException("Invalid price for " + book.getTitle() + ".");
            }
            double subtotal = unitPrice * qty;
            total += subtotal;

            // decrement inventory safely within transaction
            book.setStock(stock - qty);
            bookRepo.save(book);

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setBook(book);
            orderItem.setBookTitle(book.getTitle());
            orderItem.setUnitPrice(unitPrice);
            orderItem.setQuantity(qty);
            orderItem.setSubtotal(subtotal);
            order.getItems().add(orderItem);
        }

        order.setTotalAmount(total);
        Order saved = orderRepo.save(order);

        // clear cart only after successful order creation
        cart.getItems().clear();
        cartRepo.save(cart);

        return saved;
    }

    @Transactional
    public void updateStatus(Long orderId, OrderStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Order status is required.");
        }
        Order order = getOrderById(orderId);
        order.setStatus(status);
        orderRepo.save(order);
    }

    private String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }
}
