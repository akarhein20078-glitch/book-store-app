package org.meobook.bookstore.services;

import jakarta.persistence.criteria.CriteriaBuilder;
import lombok.AllArgsConstructor;
import org.meobook.bookstore.models.Role;
import org.meobook.bookstore.repos.RoleRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class RoleService {
    @Autowired
    private final RoleRepo roleRepo;

    public void add(String name){
        Role role = new Role();
        role.setName(name);
        roleRepo.save(role);
    }

    public Role findById(Integer id){
        Role role = roleRepo.findById(id).orElseThrow(() -> new RuntimeException("No Role with that id"));
        return role;
    }

    public List<Role> getAll(){
        List<Role> roles = roleRepo.findAll();
        return roles;
    }

    public void edit(Integer id, String name){
        Role role = roleRepo.findById(id).orElseThrow(() -> new RuntimeException("No Role with that id"));
        role.setName(name);
        roleRepo.save(role);
    }

    public void drop(Integer id){
        Role role = roleRepo.findById(id).orElseThrow(() -> new RuntimeException("No Role with that id"));
        roleRepo.delete(role);
    }
}
