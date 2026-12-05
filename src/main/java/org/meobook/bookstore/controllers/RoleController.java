package org.meobook.bookstore.controllers;

import lombok.AllArgsConstructor;
import org.meobook.bookstore.models.Role;
import org.meobook.bookstore.services.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@AllArgsConstructor
@RequestMapping("admin/roles")
public class RoleController {
    @Autowired
    private final RoleService roleService;

    @GetMapping("")
    public String allRoles(Model model){
        List<Role> roles = roleService.getAll();
        model.addAttribute("roles", roles);
        model.addAttribute("currentPage","roles");
        return "admin/role/all";
    }

    @GetMapping("add")
    public String addPage(){
        return "admin/role/add";
    }

    @PostMapping("add")
    public String addRole(@RequestParam String name){
        roleService.add(name);
        return "redirect:/admin/roles";
    }

    @GetMapping("edit/{id}")
    public String editPage(@PathVariable Integer id, Model model){
        Role role = roleService.findById(id);
        model.addAttribute("role", role);
        return "admin/role/edit";
    }

    @PostMapping("edit/{id}")
    public String editRole(@PathVariable Integer id, @RequestParam String name){
        roleService.edit(id, name);
        return "redirect:/admin/roles";
    }

    @GetMapping("drop/{id}")
    public String dropRole(@PathVariable Integer id){
        roleService.drop(id);
        return "redirect:/admin/roles";
    }
}
