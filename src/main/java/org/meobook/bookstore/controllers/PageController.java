package org.meobook.bookstore.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {
    @GetMapping("/")
    public String homePage(Model model) {
        model.addAttribute("currentPage", "home");
        return "index";
    }

    @GetMapping("/manager")
    public String adminPage(Model model) {
        model.addAttribute("currentPage", "home");
        return "admin/dashboard";
    }
}
