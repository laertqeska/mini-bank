package com.example.mini_bank.presentation.controllers;

import com.example.mini_bank.application.auth.AuthService;
import com.example.mini_bank.presentation.dto.auth.AuthResponse;
import com.example.mini_bank.presentation.dto.auth.LoginRequest;
import com.example.mini_bank.presentation.dto.auth.RegisterRequest;
import com.example.mini_bank.presentation.dto.auth.UserResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request){
        return UserResponse.from(authService.register(request));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request){
        return authService.login(request);
    }
}
