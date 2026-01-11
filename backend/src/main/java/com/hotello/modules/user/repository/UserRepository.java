package com.hotello.modules.user.repository;

import com.hotello.modules.user.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository

public interface UserRepository extends JpaRepository<User, Integer> {

    // Find a user by email. Use Optional to handle the case when not found.
    Optional<User> findByEmail(String email);

    // Check if an email already exists in the database.
    boolean existsByEmail(String email);

    // Check if a phone number already exists in the database.
    boolean existsByPhoneNumber(String phoneNumber);

    // Find a user by phone number
    Optional<User> findByPhoneNumber(String phoneNumber);

    // Check if there is any other user (excluding the current user) using this
    // phone number
    Optional<User> findByPhoneNumberAndIdNot(String phoneNumber, Integer id);
}
