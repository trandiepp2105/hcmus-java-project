package com.hotello.modules.user.controller;

import com.hotello.modules.user.dto.request.RoleCreateRequest;
import com.hotello.modules.user.dto.response.RoleResponse;
import com.hotello.modules.user.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor; 
//import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/roles")
@Tag(name = "Role Management (Admin)", description = "APIs for managing system roles. Typically requires admin privileges.")
@RequiredArgsConstructor
public class RoleController {
    private final RoleService roleService;

    @Operation(
        summary = "Get All Roles", 
        description = """
            Retrieves a complete list of all predefined system roles (e.g., ADMIN, SALE, CLIENT).
            
            **Business Rules:**
            - This list reflects the roles initialized upon system startup and is static (cannot be created via API).
            
            **Use Case:** Populating dropdown menus on the admin side for user role assignment.
            """
    )
    @ApiResponse(responseCode = "200", description = "Successfully retrieved list of roles")
    @GetMapping
    public ResponseEntity<List<RoleResponse>> getAllRoles() {
        List<RoleResponse> roles = roleService.findAll();
        return ResponseEntity.ok(roles);
    }
    
    @Operation(
        summary = "Get Role by ID", 
        description = """
            Retrieves detailed information for a specific system role by its unique ID.
            
            **Business Rules:**
            - The role should have been initialized during system startup (e.g., ADMIN, CLIENT).
            
            **Error Handling:**
            - **404 Not Found:** Returned if the provided ID does not match any existing role.
            """
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Found the role",
                     content = @Content(mediaType = "application/json", schema = @Schema(implementation = RoleResponse.class))),
        @ApiResponse(responseCode = "404", description = "Role not found with the given ID", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<RoleResponse> getRoleById(
        @Parameter(description = "ID of the role to be retrieved", required = true) @PathVariable Integer id) {
        RoleResponse role = roleService.findById(id);
        return ResponseEntity.ok(role);
    }

    @Operation(
        summary = "Update a Role", 
        description = """
            Updates the name or description of an existing system role.
            
            **Data Constraints (400 Bad Request):**
            - The `roleName` and `description` fields are required.
            
            **Business Rules:**
            - **409 Conflict:** If the `roleName` is changed, the new name must be unique and not conflict with another existing system role.
            - **404 Not Found:** The role with the specified ID must exist.
            
            **Use Case:** An administrator clarifying the purpose of an existing system role.
            """
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Role updated successfully",
                     content = @Content(mediaType = "application/json", schema = @Schema(implementation = RoleResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input data provided", content = @Content),
        @ApiResponse(responseCode = "404", description = "Role not found with the given ID", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<RoleResponse> updateRole(
        @Parameter(description = "ID of the role to be updated", required = true) @PathVariable Integer id,
        @Valid @RequestBody RoleCreateRequest request) {
        RoleResponse updatedRole = roleService.updateRole(id, request);
        return ResponseEntity.ok(updatedRole);
    }

    @Operation(
        summary = "Delete a Role", 
        description = """
            Deletes a role from the system based on its ID. This action is irreversible.
            
            **Critical Business Rules:**
            - **404 Not Found:** The role with the specified ID must exist.
            - **400 Bad Request (Operation Not Allowed):** The system strictly prevents the deletion of a role if that role is currently assigned to one or more users. All user-role assignments must be removed first.
            
            **Use Case:** An administrator removing an obsolete or unused system role, after verifying no users depend on it.
            """
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Role deleted successfully", content = @Content),
        @ApiResponse(responseCode = "400", description = "Bad Request - Role is still in use and cannot be deleted", content = @Content),
        @ApiResponse(responseCode = "404", description = "Role not found with the given ID", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRole(
        @Parameter(description = "ID of the role to be deleted", required = true) @PathVariable Integer id) {
        roleService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
