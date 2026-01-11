package com.hotello.modules.user.service;

import com.hotello.modules.user.dto.request.RoleCreateRequest;
import com.hotello.modules.user.dto.response.RoleResponse;
import com.hotello.modules.user.model.Role;
import com.hotello.modules.user.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for handling business logic related to Roles.
 * Typically used by administrators.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RoleService {

    private final RoleRepository roleRepository;

    /**
     * Retrieves all roles from the database.
     * @return A list of all roles as RoleResponse DTOs.
     */
    @Transactional(readOnly = true)
    public List<RoleResponse> findAll() {
        log.info("Fetching all roles");
        List<Role> roles = roleRepository.findAll();
        return roles.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Finds a single role by its ID.
     * @param id The ID of the role.
     * @return The role's data as a DTO.
     */
    @Transactional(readOnly = true)
    public RoleResponse findById(Integer id) {
        log.info("Fetching role with ID: {}", id);
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Role not found with ID: " + id));
        return mapToResponse(role);
    }

    /**
     * Updates an existing role.
     * @param id The ID of the role to update.
     * @param request The DTO with the new information.
     * @return The updated role as a DTO.
     */
    @Transactional
    public RoleResponse updateRole(Integer id, RoleCreateRequest request) {
        log.info("Updating role with ID: {}", id);
        Role existingRole = roleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Role not found with ID: " + id));

        // Check if the new role name is being changed to one that already exists
        roleRepository.findByRoleName(request.getRoleName()).ifPresent(role -> {
            if (!role.getId().equals(id)) {
                throw new IllegalArgumentException("Role name '" + request.getRoleName() + "' is already in use by another role.");
            }
        });

        existingRole.setRoleName(request.getRoleName());
        existingRole.setDescription(request.getDescription());
        
        Role updatedRole = roleRepository.save(existingRole);
        log.info("Role with ID: {} updated successfully", id);

        return mapToResponse(updatedRole);
    }

    /**
     * Deletes a role by its ID.
     * Note: The database constraint (ON DELETE RESTRICT) will prevent deletion if the role is in use.
     * Spring will translate this constraint violation into an exception.
     * @param id The ID of the role to delete.
     */
    @Transactional
    public void deleteById(Integer id) {
        log.info("Attempting to delete role with ID: {}", id);
        if (!roleRepository.existsById(id)) {
            throw new IllegalArgumentException("Role not found with ID: " + id);
        }
        
        try {
            roleRepository.deleteById(id);
            log.info("Role with ID: {} deleted successfully", id);
        } catch (Exception e) {
            log.error("Could not delete role with ID: {}. It might be in use.", id, e);
            throw new RuntimeException("Cannot delete role with ID " + id + " because it is currently assigned to one or more users.");
        }
    }

    // --- Private Helper Method for Mapping ---
    
    private RoleResponse mapToResponse(Role role) {
        return RoleResponse.builder()
                .roleId(role.getId())
                .roleName(role.getRoleName())
                .description(role.getDescription())
                .build();
    }
}
