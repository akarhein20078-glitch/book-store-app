package org.meobook.bookstore.controllers;

import lombok.AllArgsConstructor;
import org.meobook.bookstore.models.Order;
import org.meobook.bookstore.services.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@AllArgsConstructor
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    public String myOrders(Model model) {
        List<Order> orders = orderService.getMyOrders();
        model.addAttribute("orders", orders);
        model.addAttribute("currentPage", "orders");
        return "orders/my-orders";
    }

    @GetMapping("/{id}")
    public String myOrderDetail(@PathVariable Long id, Model model) {
        Order order = orderService.getMyOrder(id);
        model.addAttribute("order", order);
        model.addAttribute("currentPage", "orders");
        return "orders/detail";
    }
}
