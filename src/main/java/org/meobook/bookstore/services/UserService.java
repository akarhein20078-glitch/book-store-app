package org.meobook.bookstore.services;

import lombok.AllArgsConstructor;
import org.meobook.bookstore.configs.MyUserDetail;
import org.meobook.bookstore.models.AppUser;
import org.meobook.bookstore.models.Role;
import org.meobook.bookstore.repos.RoleRepo;
import org.meobook.bookstore.repos.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@AllArgsConstructor
public class UserService implements UserDetailsService {
    @Autowired
    private final UserRepo userRepo;

    @Autowired
    private final RoleRepo roleRepo;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Optional<AppUser> user = userRepo.findByEmail(email);
        if (user.isPresent()){
            return new MyUserDetail(user.get());
        }else {
            throw new UsernameNotFoundException("User Not Found!");
        }
    }

    public List<AppUser> getAll(){
        return userRepo.findAll();
    }

    public void addUser(AppUser user){
        userRepo.save(user);
    }

    public AppUser findUserById(Long id){
        Optional<AppUser> user = userRepo.findById(id);
        if (user.isPresent()){
            return user.get();
        }else {
            throw new RuntimeException("No user with that id");
        }
    }

    public void addRoleToUser(Long userId, Integer roleId){
        Optional<Role> role = roleRepo.findById(roleId);
        if(role.isPresent()){
            AppUser user = findUserById(userId);
            Set<Role> roles = user.getRoles();
            roles.add(role.get());
            userRepo.save(user);
        }else {
            throw new RuntimeException("No Role with that id");
        }
    }

    public void removeRoleFromUser(Long userId, Integer roleId){
        Optional<Role> role = roleRepo.findById(roleId);
        if (role.isPresent()){
            AppUser user = findUserById(userId);
            Set<Role> roles = user.getRoles();
            roles.remove(role.get());
            userRepo.save(user);
        }else {
            throw new RuntimeException("No Role with that id");
        }
    }

    public MyUserDetail getCurrentUserDetail(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        MyUserDetail userDetail = (MyUserDetail)authentication.getPrincipal();
        return userDetail;
    }

    public AppUser getCurrentUser(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        MyUserDetail userDetail = (MyUserDetail)authentication.getPrincipal();
        return userDetail.getUser();
    }

    public void drop(Long id){
        AppUser user = userRepo.findById(id).orElseThrow(() -> new RuntimeException("No user with that id"));
        userRepo.delete(user);
    }
}
