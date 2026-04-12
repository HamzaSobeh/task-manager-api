package com.TaskManager.TaskManager.service.impl;

import com.TaskManager.TaskManager.dto.auth.AuthResponse;
import com.TaskManager.TaskManager.dto.auth.LoginRequest;
import com.TaskManager.TaskManager.dto.auth.SignupRequest;
import com.TaskManager.TaskManager.exception.BadRequestException;
import com.TaskManager.TaskManager.model.Role;
import com.TaskManager.TaskManager.model.User;
import com.TaskManager.TaskManager.repository.UserRepository;
import com.TaskManager.TaskManager.security.jwt.JwtUtils;
import com.TaskManager.TaskManager.security.jwt.UserDetailsImpl;
import com.TaskManager.TaskManager.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @Override
    @Transactional
    public void registerUser(SignupRequest request) {
        if (Boolean.TRUE.equals(userRepository.existsByUsername(request.getUsername()))) {
            throw new BadRequestException("Username is already taken");
        }
        if (Boolean.TRUE.equals(userRepository.existsByEmail(request.getEmail()))) {
            throw new BadRequestException("Email is already in use");
        }

        User user = new User();
        user.setUsername(request.getUsername().trim());
        user.setEmail(request.getEmail().trim().toLowerCase(Locale.ROOT));
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRoles(resolveRoles(request.getRoles()));

        userRepository.save(user);
        log.info("Registered user: username={}, roles={}", user.getUsername(), user.getRoles());
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse authenticateUser(LoginRequest request) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(request.getUsername(), request.getPassword())
            );
        } catch (BadCredentialsException ex) {
            log.warn("Authentication failed for username={}", request.getUsername());
            throw ex;
        }

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        String jwt = jwtUtils.generateJwtToken(authentication);
        List<String> roles = userDetails.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .toList();

        log.info("Authenticated user: username={}, roles={}", userDetails.getUsername(), roles);
        return new AuthResponse(jwt, userDetails.getId(), userDetails.getUsername(), userDetails.getEmail(), roles);
    }

    private Set<Role> resolveRoles(Set<String> requestedRoles) {
        if (requestedRoles == null || requestedRoles.isEmpty()) {
            return Set.of(Role.ROLE_USER);
        }

        Set<Role> roles = new HashSet<>();
        for (String requestedRole : requestedRoles) {
            String normalizedRole = requestedRole.trim().toUpperCase(Locale.ROOT);
            switch (normalizedRole) {
                case "ADMIN", "ROLE_ADMIN" -> roles.add(Role.ROLE_ADMIN);
                case "USER", "ROLE_USER" -> roles.add(Role.ROLE_USER);
                default -> throw new BadRequestException("Unsupported role: " + requestedRole);
            }
        }
        if (roles.isEmpty()) {
            roles.add(Role.ROLE_USER);
        }
        return roles;
    }
}
