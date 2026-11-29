package com.example.mini_bank.presentation.dto.auth;

public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresInSeconds
) {
}
