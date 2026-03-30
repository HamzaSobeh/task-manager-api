package com.TaskManager.TaskManager.repository;

import com.TaskManager.TaskManager.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // Used mainly for login and security(When a user logs in, you usually search by username)
    Optional<User> findByUsername(String username);

    // Useful for Email logins or Email based checks.
    Optional<User> findByEmail(String email);

    // Used during initial signup to reject duplicte usernames.
    Boolean existsByUsername(String username);

    // Used during initial signup to reject duplicte Emails.
    Boolean existsByEmail(String email);
}
