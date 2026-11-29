package com.example.mini_bank.presentation.dto.auth;

import com.example.mini_bank.domain.entities.User;
import com.example.mini_bank.domain.valueObjects.Role;

public record UserResponse(
        Long id,
        String email,
        String fullName,
        Role role
) {
    public static UserResponse from(User user){
        return new UserResponse(user.getId(),user.getEmail(),user.getFullName(),user.getRole());
    }
}
