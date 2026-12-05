package org.meobook.bookstore.controllers;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.meobook.bookstore.models.AppUser;
import org.meobook.bookstore.models.Role;
import org.meobook.bookstore.services.RoleService;
import org.meobook.bookstore.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@Controller
@AllArgsConstructor
public class UserController {
    @Autowired
    private final UserService userService;

    @Autowired
    private final RoleService roleService;

    @Autowired
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String userLoginPage(){
        return "user/login";
    }

    @GetMapping("register")
    public String registerPage(Model model){
        AppUser user = new AppUser();
        model.addAttribute("user", user);
        return "user/register";
    }

    @PostMapping("register")
    public String registerPage(@Valid @ModelAttribute ("user") AppUser user, BindingResult result, Model model){
        if (result.hasErrors()){
            return "user/register";
        }else {
            user.setUsername(user.getUsername());
            user.setEmail(user.getEmail());
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            userService.addUser(user);
            return "redirect:/login";
        }
    }

    @GetMapping("manager/users")
    public String all(Model model){
        List<AppUser> users = userService.getAll();
        model.addAttribute("users", users);
        model.addAttribute("currentPage","users");
        return "admin/user/all";
    }

    @GetMapping("admin/users/edit/{id}")
    public String editPage(@PathVariable Long id, Model model){
        List<Role> roles = roleService.getAll();
        AppUser user = userService.findUserById(id);
        Set<Role> userRoles = user.getRoles();

        model.addAttribute("roles", roles);
        model.addAttribute("userRoles", userRoles);
        model.addAttribute("userId", id);

        return "admin/user/edit";
    }

    @GetMapping("admin/users/add/role/{uid}/{rid}")
    public String addRoleToUser(@PathVariable Long uid, @PathVariable Integer rid, Model model){
        userService.addRoleToUser(uid, rid);
        return "redirect:/manager/users/edit/"+uid;
    }

    @GetMapping("admin/users/remove/role/{uid}/{rid}")
    public String removeRoleFromUser(@PathVariable Long uid, @PathVariable Integer rid, Model model){
        userService.removeRoleFromUser(uid, rid);
        return "redirect:/manager/users/edit/"+uid;
    }

    @GetMapping("admin/users/drop/{id}")
    public String drop(@PathVariable Long id){
        userService.drop(id);
        return "redirect:/manager/users";
    }
}
