package com.assetmanagement.asset_management_backend.controller;

import com.assetmanagement.asset_management_backend.dto.LoginRequest;
import com.assetmanagement.asset_management_backend.dto.LoginResponse;
import com.assetmanagement.asset_management_backend.service.AuthService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }
}