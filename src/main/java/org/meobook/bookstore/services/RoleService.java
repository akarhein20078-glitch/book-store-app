package org.meobook.bookstore.services;

import lombok.AllArgsConstructor;
import org.meobook.bookstore.models.Role;
import org.meobook.bookstore.repos.RoleRepo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class RoleService {
    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    public static final String ROLE_MANAGER = "ROLE_MANAGER";
    public static final String ROLE_CUSTOMER = "ROLE_CUSTOMER";

    private final RoleRepo roleRepo;

    public void add(String name) {
        Role role = new Role();
        role.setName(normalizeName(name));
        roleRepo.save(role);
    }

    public Role findById(Integer id) {
        return roleRepo.findById(id).orElseThrow(() -> new RuntimeException("No Role with that id"));
    }

    public Role findOrCreateByName(String name) {
        String normalized = normalizeName(name);
        return roleRepo.findFirstByName(normalized).orElseGet(() -> {
            Role role = new Role();
            role.setName(normalized);
            return roleRepo.save(role);
        });
    }

    public List<Role> getAll() {
        return roleRepo.findAll();
    }

    public void edit(Integer id, String name) {
        Role role = roleRepo.findById(id).orElseThrow(() -> new RuntimeException("No Role with that id"));
        role.setName(normalizeName(name));
        roleRepo.save(role);
    }

    public void drop(Integer id) {
        Role role = roleRepo.findById(id).orElseThrow(() -> new RuntimeException("No Role with that id"));
        roleRepo.delete(role);
    }

    private String normalizeName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Role name is required.");
        }
        String normalized = name.trim().toUpperCase();
        if (!normalized.startsWith("ROLE_")) {
            normalized = "ROLE_" + normalized;
        }
        return normalized;
    }
}
