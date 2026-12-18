package org.meobook.bookstore.services;

import lombok.AllArgsConstructor;
import org.meobook.bookstore.configs.MyUserDetail;
import org.meobook.bookstore.models.AppUser;
import org.meobook.bookstore.models.Role;
import org.meobook.bookstore.repos.RoleRepo;
import org.meobook.bookstore.repos.UserRepo;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@AllArgsConstructor
public class UserService implements UserDetailsService {
    private final UserRepo userRepo;
    private final RoleRepo roleRepo;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        AppUser user = userRepo.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User Not Found!"));
        return new MyUserDetail(user);
    }

    public List<AppUser> getAll() {
        return userRepo.findAll();
    }

    public boolean emailExists(String email) {
        if (email == null) return false;
        return userRepo.findByEmail(email).isPresent();
    }

    public void addUser(AppUser user) {
        userRepo.save(user);
    }

    public AppUser findUserById(Long id) {
        return userRepo.findById(id).orElseThrow(() -> new RuntimeException("No user with that id"));
    }

    @Transactional
    public void addRoleToUser(Long userId, Integer roleId) {
        Role role = roleRepo.findById(roleId).orElseThrow(() -> new RuntimeException("No Role with that id"));
        AppUser user = findUserById(userId);
        Set<Role> roles = user.getRoles();
        roles.add(role);
        userRepo.save(user);
    }

    @Transactional
    public void removeRoleFromUser(Long userId, Integer roleId) {
        Role role = roleRepo.findById(roleId).orElseThrow(() -> new RuntimeException("No Role with that id"));
        AppUser user = findUserById(userId);
        Set<Role> roles = user.getRoles();
        roles.remove(role);
        userRepo.save(user);
    }

    public MyUserDetail getCurrentUserDetail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (MyUserDetail) authentication.getPrincipal();
    }

    public AppUser getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        MyUserDetail userDetail = (MyUserDetail) authentication.getPrincipal();
        return userDetail.getUser();
    }

    public void drop(Long id) {
        AppUser user = userRepo.findById(id).orElseThrow(() -> new RuntimeException("No user with that id"));
        userRepo.delete(user);
    }
}
