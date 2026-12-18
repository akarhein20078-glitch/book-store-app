package org.meobook.bookstore.controllers;

import lombok.AllArgsConstructor;
import org.meobook.bookstore.models.Cart;
import org.meobook.bookstore.services.CartService;
import org.meobook.bookstore.services.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@AllArgsConstructor
public class CheckoutController {

    private final CartService cartService;
    private final OrderService orderService;

    @GetMapping("/checkout")
    public String checkoutPage(Model model, RedirectAttributes redirectAttributes) {
        Cart cart = cartService.getCartForCurrentUser();
        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Your cart is empty.");
            return "redirect:/cart";
        }
        model.addAttribute("cart", cart);
        model.addAttribute("cartItems", cart.getItems());
        model.addAttribute("total", cart.getTotal());
        model.addAttribute("currentPage", "cart");
        return "checkout/checkout";
    }

    @PostMapping("/checkout")
    public String placeOrder(@RequestParam String fullName,
                             @RequestParam String address,
                             @RequestParam String phone,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        try {
            var order = orderService.placeOrder(fullName, address, phone);
            redirectAttributes.addFlashAttribute("successMessage", "Order placed successfully. Order #" + order.getId());
            return "redirect:/orders/" + order.getId();
        } catch (IllegalArgumentException e) {
            Cart cart = cartService.getCartForCurrentUser();
            model.addAttribute("cart", cart);
            model.addAttribute("cartItems", cart.getItems());
            model.addAttribute("total", cart.getTotal());
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("fullName", fullName);
            model.addAttribute("address", address);
            model.addAttribute("phone", phone);
            model.addAttribute("currentPage", "cart");
            return "checkout/checkout";
        }
    }
}
