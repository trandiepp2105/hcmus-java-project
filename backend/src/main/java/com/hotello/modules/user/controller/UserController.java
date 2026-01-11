package com.hotello.modules.user.controller;

import com.hotello.modules.user.dto.request.RoleAssignmentRequest;
import com.hotello.modules.user.dto.request.UserCreateRequest;
import com.hotello.modules.user.dto.request.UserUpdateRequest;
import com.hotello.modules.user.dto.response.RoleResponse;
import com.hotello.modules.user.dto.response.UserResponse;
import com.hotello.modules.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

/**
 * REST controller for managing users.
 * This class handles all API requests related to the User resource.
 */
@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "User Management", description = "APIs for managing user accounts, including registration, retrieval, and role assignments.")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    /* ... service injection ... */

    @Operation(summary = "Get All Users", description = """
            Retrieves a list of all registered users.

            **Optional Filter:**
            - **email:** If provided, the API attempts to search for a user whose email matches the input exactly. If left blank, the system returns a complete list of all users.
            """)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list of users", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class)))
    })
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers(
            @Parameter(description = "Optional email to filter users by") @RequestParam(required = false) String email) {
        List<UserResponse> users = userService.getAllUsers(email);
        return ResponseEntity.ok(users);
    }

    @Operation(summary = "Create a New User", description = """
            Registers a new user account in the system. The request is subject to strict validation rules
            to ensure data integrity and security.

            **Data Constraints (400 Bad Request):**
            - **firstName & lastName:** Required, min 2, max 50 characters. Must ONLY contain alphanumeric characters and spaces (no special symbols).
            - **email:** Required, must be a valid email format.
            - **phoneNumber:** Required, must be a 10-digit numerical string (pattern: ^[0-9]{10}$).
            - **password:** Required, must be at least 8 characters long. MUST meet complexity rules:
                - At least one uppercase letter.
                - At least one number.
                - At least one special character (e.g., @, $, !, %, *, ?, &).

            **Business Rules:**
            - **Uniqueness Check (409 Conflict):** The provided email and phone number must be unique across the entire user database.
            - **Default Role Assignment:** Upon successful creation, the user is automatically assigned the 'CLIENT' role.
            """)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User created successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input data provided (Validation error)"),
            @ApiResponse(responseCode = "409", description = "Email or phone number already exists (Conflict)"),
    })
    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserCreateRequest userCreateRequest) {
        UserResponse createdUser = userService.createUser(userCreateRequest);
        return new ResponseEntity<>(createdUser, HttpStatus.CREATED);
    }

    @Operation(summary = "Get User by ID", description = """
            Retrieves detailed, non-sensitive information for a specific user by their unique ID.

            **Business Rules:**
            - The user with the specified ID must exist in the database.

            **Error Handling:**
            - **404 Not Found:** Returned if the provided ID does not match any existing user.
            """)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Found the user"),
            @ApiResponse(responseCode = "404", description = "User not found with the given ID")
    })
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(
            @Parameter(description = "ID of the user to be retrieved", required = true) @PathVariable Integer id) {
        UserResponse user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    @Operation(summary = "Update an Existing User", description = """
            Updates editable profile information for an existing user.

            **Data Constraints (400 Bad Request):**
            - Validation rules for first name, last name, and phone number are the same as creation.

            **Business Rules:**
            - **Uniqueness Check (409 Conflict):** If the phone number is changed, it must be unique and not conflict with another user's existing number.
            - **Note:** Email and Password cannot be updated via this endpoint.
            """)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User updated successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "404", description = "User not found with the given ID", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @Parameter(description = "ID of the user to be updated", required = true) @PathVariable Integer id,
            @Valid @RequestBody UserUpdateRequest userUpdateRequest) {
        UserResponse updatedUser = userService.updateUser(id, userUpdateRequest);
        return ResponseEntity.ok(updatedUser);
    }

    @Operation(summary = "Delete a User", description = """
            Permanently deletes a user account from the system based on their ID.

            **Business Rules:**
            - The user with the specified ID must exist.
            - **Caution:** This is a destructive operation. In a production environment, this might be a soft delete (status change) rather than a permanent deletion.

            **Error Handling:**
            - **404 Not Found:** Returned if the provided ID does not match any existing user.
            """)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "User deleted successfully (No Content)"),
            @ApiResponse(responseCode = "404", description = "User not found with the given ID")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @Parameter(description = "ID of the user to be deleted", required = true) @PathVariable Integer id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    // --- User Verification Endpoint ---

    @Operation(summary = "Verify User Account", description = """
            Marks a user account as verified after successful OTP verification.

            **Business Rules:**
            - The user with the specified ID must exist.
            - If the user is already verified, returns 200 OK without changes.

            **Error Handling:**
            - **404 Not Found:** Returned if the user does not exist.
            """)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User verified successfully"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PostMapping("/{userId}/verify")
    public ResponseEntity<Void> verifyUser(
            @Parameter(description = "ID of the user to verify", required = true) @PathVariable Integer userId) {
        userService.verifyUser(userId);
        return ResponseEntity.ok().build();
    }

    // --- User-Role Management Endpoints ---

    @Operation(summary = "Assign a Role to a User", description = """
            Assigns an existing role to a specific user.

            **Business Rules:**
            - Both the user (by userId in path) and the role (by roleId in request body) must exist in the database.
            - If the user already has the requested role, the API returns 200 OK without making changes.

            **Error Handling:**
            - **404 Not Found:** Returned if the user or the role does not exist.
            """)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Role assigned successfully"),
            @ApiResponse(responseCode = "404", description = "User or Role not found")
    })
    @PostMapping("/{userId}/roles")
    public ResponseEntity<Void> assignRoleToUser(
            @Parameter(description = "ID of the user to assign a role to", required = true) @PathVariable Integer userId,
            @Valid @RequestBody RoleAssignmentRequest request) {
        userService.assignRoleToUser(userId, request.getRoleId());
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Remove a Role from a User", description = """
            Removes a specific role from a user.

            **Business Rules:**
            - The user and role must exist.
            - The specific assignment (link between user and role) must also exist to be removed.

            **Error Handling:**
            - **404 Not Found:** Returned if the user, the role, or the assignment link does not exist.
            """)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Role removed successfully (No Content)"),
            @ApiResponse(responseCode = "404", description = "User, Role, or Role assignment not found")
    })
    @DeleteMapping("/{userId}/roles/{roleId}")
    public ResponseEntity<Void> removeRoleFromUser(
            @Parameter(description = "ID of the user", required = true) @PathVariable Integer userId,
            @Parameter(description = "ID of the role to be removed", required = true) @PathVariable Integer roleId) {
        userService.removeRoleFromUser(userId, roleId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get All Roles for a User", description = """
            Retrieves a list of all roles currently assigned to a specific user.

            **Business Rules:**
            - The user with the specified ID must exist.

            **Error Handling:**
            - **404 Not Found:** Returned if the user does not exist.
            """)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved user roles"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @GetMapping("/{userId}/roles")
    public ResponseEntity<Set<RoleResponse>> getUserRoles(
            @Parameter(description = "ID of the user", required = true) @PathVariable Integer userId) {
        Set<RoleResponse> roles = userService.getUserRoles(userId);
        return ResponseEntity.ok(roles);
    }
}
