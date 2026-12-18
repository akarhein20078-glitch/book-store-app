package org.meobook.bookstore.controllers;

import lombok.AllArgsConstructor;
import org.meobook.bookstore.services.DashboardService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@AllArgsConstructor
public class PageController {

    private final DashboardService dashboardService;

    @GetMapping("/")
    public String homePage(Model model, Authentication authentication) {
        model.addAttribute("currentPage", "home");
        model.addAttribute("auth", authentication);
        return "index";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        model.addAttribute("currentPage", "dashboard");
        model.addAttribute("totalBooks", dashboardService.totalBooks());
        model.addAttribute("totalCustomers", dashboardService.totalCustomers());
        model.addAttribute("totalManagers", dashboardService.totalManagers());
        model.addAttribute("totalOrders", dashboardService.totalOrders());
        model.addAttribute("totalSales", dashboardService.totalSales());
        model.addAttribute("recentOrders", dashboardService.recentOrders());
        model.addAttribute("bestSellingBooks", dashboardService.bestSellingBooks());
        model.addAttribute("inventoryInfo", dashboardService.inventoryInfo());
        return "admin/dashboard";
    }

    @GetMapping("/manager")
    public String managerHome() {
        return "redirect:/manager/books";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied";
    }
}
