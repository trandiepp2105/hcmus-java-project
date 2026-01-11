package com.hotello.modules.user.service;

import com.hotello.modules.user.dto.request.UserCreateRequest;
import com.hotello.modules.user.dto.response.UserResponse;
import com.hotello.modules.user.model.User;
import com.hotello.modules.user.repository.UserRepository;
import com.hotello.modules.user.repository.UserRoleRepository;
import com.hotello.common.exception.DuplicateResourceException;
import com.hotello.common.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import com.hotello.modules.user.dto.request.UserUpdateRequest;
import com.hotello.modules.user.dto.response.RoleResponse;
import com.hotello.modules.user.model.Role;
import com.hotello.modules.user.model.UserRole;
import com.hotello.modules.user.model.UserRoleId;
import com.hotello.modules.user.repository.RoleRepository;
import java.util.Collections;
import java.util.Set;
import java.time.LocalDateTime;
import java.time.LocalDate;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Service class for handling business logic related to Users.
 * This follows the coding conventions established in the project.
 */
@Service
@RequiredArgsConstructor // Automatically creates a constructor for all final fields
@Slf4j // Automatically creates a 'log' object for logging
public class UserService {
    private final UserRepository userRepository;

    /**
     * Creates a new user based on the provided request data.
     * 
     * @param request The DTO containing the new user's information.
     * @return a DTO representing the newly created user.
     */
    @Transactional // Marks this method as a write-operation transaction
    public UserResponse createUser(UserCreateRequest request) {

        final String DEFAULT_ROLE_NAME = "CLIENT";
        Role defaultRole = roleRepository.findByRoleName(DEFAULT_ROLE_NAME)
                .orElseThrow(() -> {
                    log.error("CRITICAL ERROR: Default role '{}' not found in database.", DEFAULT_ROLE_NAME);
                    return new IllegalStateException(
                            "System is not initialized. Default role '" + DEFAULT_ROLE_NAME + "' is missing.");
                });

        log.info("Attempting to create a new user with email: {}", request.getEmail());

        // Business Logic: Check if email already exists
        Optional<User> existingUserByEmail = userRepository.findByEmail(request.getEmail());
        if (existingUserByEmail.isPresent()) {
            User existingUser = existingUserByEmail.get();

            // If user is NOT verified, update password and return existing user (for OTP
            // re-verification)
            if (!existingUser.getIsVerified()) {
                log.info("Unverified user found with email: {}. Updating password for re-verification.",
                        request.getEmail());
                existingUser.setPasswordHash(passwordEncoder.encode(request.getPassword()));
                existingUser.setName(request.getName());
                existingUser.setPhoneNumber(request.getPhoneNumber());
                User updatedUser = userRepository.save(existingUser);
                return mapToResponse(updatedUser);
            }

            // If user is already verified, throw duplicate error
            log.warn("Failed to create user. Verified email already exists: {}", request.getEmail());
            throw new DuplicateResourceException("User", "email", request.getEmail());
        }

        // Check phone number for verified users only
        Optional<User> existingUserByPhone = userRepository.findByPhoneNumber(request.getPhoneNumber());
        if (existingUserByPhone.isPresent() && existingUserByPhone.get().getIsVerified()) {
            log.warn("Failed to create user. Phone number already exists: {}", request.getPhoneNumber());
            throw new DuplicateResourceException("User", "phone number", request.getPhoneNumber());
        }

        // Convert the request DTO to a User entity
        User newUser = mapToEntity(request);

        // Save the new entity to the database
        User savedUser = userRepository.save(newUser);
        log.info("User created successfully with ID: {}", savedUser.getId());

        // Create UserRole to assign default role to the new user
        UserRole userRole = new UserRole();

        UserRoleId userRoleId = new UserRoleId();
        userRoleId.setUserId(savedUser.getId());
        userRoleId.setRoleId(defaultRole.getId());

        userRole.setId(userRoleId);
        userRole.setUser(savedUser);
        userRole.setRole(defaultRole);
        userRole.setAssignedAt(LocalDate.now());

        // Store UserRole in the junction table
        userRoleRepository.save(userRole);
        log.info("Successfully assigned default role '{}' to new user ID: {}", DEFAULT_ROLE_NAME, savedUser.getId());

        // Convert the saved entity to a response DTO and return it
        return mapToResponse(savedUser);
    }

    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Retrieves all users from the database.
     * 
     * @return A list of all users as UserResponse DTOs.
     */
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers(String email) {
        log.info("Fetching users with email filter: {}", email);
        List<User> users;
        if (StringUtils.hasText(email)) {
            // Trả về một danh sách chứa 1 user (hoặc rỗng) nếu tìm theo email
            users = userRepository.findByEmail(email)
                    .map(Collections::singletonList)
                    .orElse(Collections.emptyList());
        } else {
            users = userRepository.findAll();
        }

        return users.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a single user by their unique ID.
     * 
     * @param id The ID of the user to find.
     * @return a DTO representing the found user.
     * @throws ResourceNotFoundException if no user is found with the given ID.
     */
    @Transactional(readOnly = true)
    public UserResponse getUserById(Integer id) {
        log.info("Fetching user with ID: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "ID", id));

        return mapToResponse(user);
    }

    @Transactional
    public UserResponse updateUser(Integer id, UserUpdateRequest request) {
        log.info("Updating user with ID: {}", id);
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "ID", id));

        if (!existingUser.getPhoneNumber().equals(request.getPhoneNumber())) {
            userRepository.findByPhoneNumberAndIdNot(request.getPhoneNumber(), id)
                    .ifPresent(user -> {
                        log.warn("Failed to update user. Phone number already exists: {}", request.getPhoneNumber());
                        throw new DuplicateResourceException("User", "phone number", request.getPhoneNumber());
                    });
        }

        existingUser.setName(request.getName());
        existingUser.setPhoneNumber(request.getPhoneNumber());

        User updatedUser = userRepository.save(existingUser);
        log.info("User with ID: {} updated successfully.", id);
        return mapToResponse(updatedUser);
    }

    @Transactional
    public void deleteUser(Integer id) {
        log.info("Deleting user with ID: {}", id);
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User", "ID", id);
        }
        userRepository.deleteById(id);
        log.info("User with ID: {} deleted successfully.", id);
    }

    @Transactional
    public void assignRoleToUser(Integer userId, Integer roleId) {
        log.info("Assigning role ID {} to user ID {}", roleId, userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "ID", userId));
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "ID", roleId));

        UserRoleId userRoleId = new UserRoleId();
        userRoleId.setUserId(userId);
        userRoleId.setRoleId(roleId);

        if (userRoleRepository.existsById(userRoleId)) {
            log.warn("User {} already has role {}", userId, roleId);
            return;
        }

        UserRole userRole = new UserRole();
        userRole.setId(userRoleId);
        userRole.setUser(user);
        userRole.setRole(role);
        userRole.setAssignedAt(LocalDate.now());

        userRoleRepository.save(userRole);
        log.info("Successfully assigned role ID {} to user ID {}", roleId, userId);
    }

    @Transactional
    public void removeRoleFromUser(Integer userId, Integer roleId) {
        log.info("Removing role ID {} from user ID {}", roleId, userId);
        UserRoleId userRoleId = new UserRoleId();
        userRoleId.setUserId(userId);
        userRoleId.setRoleId(roleId);

        if (!userRoleRepository.existsById(userRoleId)) {
            throw new ResourceNotFoundException(
                    "Role Assignment",
                    "User ID and Role ID",
                    String.format("User=%d, Role=%d", userId, roleId));
        }

        userRoleRepository.deleteById(userRoleId);
        log.info("Successfully removed role ID {} from user ID {}", roleId, userId);
    }

    @Transactional(readOnly = true)
    public Set<RoleResponse> getUserRoles(Integer userId) {
        log.info("Fetching roles for user ID: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "ID", userId));

        return user.getUserRoles().stream()
                .map(userRole -> mapToRoleResponse(userRole.getRole()))
                .collect(Collectors.toSet());
    }

    // --- Private Helper Methods for Mapping ---

    /**
     * Verify user account after OTP verification
     * 
     * @param userId User ID to verify
     */
    @Transactional
    public void verifyUser(Integer userId) {
        log.info("Verifying user with ID: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "ID", userId));

        if (user.getIsVerified()) {
            log.info("User {} is already verified", userId);
            return;
        }

        user.setIsVerified(true);
        userRepository.save(user);
        log.info("User {} verified successfully", userId);
    }

    private RoleResponse mapToRoleResponse(Role role) {
        return RoleResponse.builder()
                .roleId(role.getId())
                .roleName(role.getRoleName())
                .description(role.getDescription())
                .build();
    }

    /**
     * Maps a User entity to a UserResponse DTO.
     * This ensures that sensitive information like passwords is never exposed.
     * 
     * @param user The User entity from the database.
     * @return The corresponding UserResponse DTO.
     */
    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .avatarUrl(user.getAvatarUrl())
                .verified(user.getIsVerified())
                .isActive(user.getIsActive())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    /**
     * Maps a UserCreateRequest DTO to a new User entity.
     * This is where password hashing and setting default values should occur.
     * 
     * @param request The request DTO from the client.
     * @return A new User entity, ready to be saved.
     */
    private User mapToEntity(UserCreateRequest request) {
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhoneNumber(request.getPhoneNumber());

        String hashedPassword = passwordEncoder.encode(request.getPassword());
        user.setPasswordHash(hashedPassword);

        user.setCreatedAt(LocalDateTime.now());
        user.setIsVerified(false);

        return user;
    }
}
