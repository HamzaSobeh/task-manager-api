package com.TaskManager.TaskManager.dto.auth;

import jakarta.validation.constraints.NotBlank;

// Incoming login data
public class LoginRequest {

    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Password is required")
    private String password;

    public LoginRequest() {

    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}
