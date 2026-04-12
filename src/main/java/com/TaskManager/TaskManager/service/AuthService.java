package com.TaskManager.TaskManager.service;

import com.TaskManager.TaskManager.dto.auth.*;

public interface AuthService {
    void registerUser(SignupRequest request);

    AuthResponse authenticateUser(LoginRequest request);
}
