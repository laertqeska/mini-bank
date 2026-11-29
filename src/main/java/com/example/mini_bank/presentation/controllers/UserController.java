package com.example.mini_bank.presentation.controllers;

import com.example.mini_bank.application.UserService;
import com.example.mini_bank.infrastructure.security.AuthUser;
import com.example.mini_bank.presentation.dto.auth.UserResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public UserResponse me(@AuthenticationPrincipal AuthUser authUser){
        return UserResponse.from(userService.me(authUser));
    }
}
