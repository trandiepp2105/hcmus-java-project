package com.hotello.modules.user.repository;

import com.hotello.modules.user.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Integer> {

    // Find a role by its name (e.g., "Customer", "App Admin")
    Optional<Role> findByRoleName(String roleName);

    // Check if a role with the given name already exists
    boolean existsByRoleName(String roleName);
}
