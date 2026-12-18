package org.meobook.bookstore.repos;

import org.meobook.bookstore.models.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepo extends JpaRepository<Role, Integer> {
    Optional<Role> findByName(String name);

    Optional<Role> findFirstByName(String name);
}
