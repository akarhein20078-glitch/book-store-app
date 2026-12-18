package org.meobook.bookstore.configs;

import lombok.RequiredArgsConstructor;
import org.meobook.bookstore.models.Role;
import org.meobook.bookstore.repos.RoleRepo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepo roleRepo;

    @Override
    public void run(String... args) {
        createRoleIfMissing("ROLE_ADMIN");
        createRoleIfMissing("ROLE_MANAGER");
        createRoleIfMissing("ROLE_CUSTOMER");
    }

    private void createRoleIfMissing(String name) {
        roleRepo.findFirstByName(name).orElseGet(() -> {
            Role role = new Role();
            role.setName(name);
            return roleRepo.save(role);
        });
    }
}
