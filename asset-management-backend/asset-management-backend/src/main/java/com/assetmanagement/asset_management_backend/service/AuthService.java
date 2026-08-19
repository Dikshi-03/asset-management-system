package com.assetmanagement.asset_management_backend.service;

import com.assetmanagement.asset_management_backend.dto.LoginRequest;
import com.assetmanagement.asset_management_backend.dto.LoginResponse;
import com.assetmanagement.asset_management_backend.entity.User;
import com.assetmanagement.asset_management_backend.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public LoginResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        // Plain text password comparison
        if (!request.getPassword().equals(user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        return new LoginResponse(
                user.getUserId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getRole().name()
        );
    }
}