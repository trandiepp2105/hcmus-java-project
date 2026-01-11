package com.hotello.modules.user.repository;

import com.hotello.modules.user.model.UserRole;
import com.hotello.modules.user.model.UserRoleId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the UserRole entity.
 * This repository handles database operations for the user_roles join table.
 * The primary key is a composite key represented by UserRoleId.
 */
@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, UserRoleId> {
    // Spring Data JPA will automatically provide all standard CRUD methods.
    // We don't need to define any custom methods here for now.
}