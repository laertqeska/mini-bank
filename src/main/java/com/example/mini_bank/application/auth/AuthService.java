package com.example.mini_bank.application.auth;

import com.example.mini_bank.application.exceptions.EmailAlreadyUsedException;
import com.example.mini_bank.domain.entities.User;
import com.example.mini_bank.infrastructure.repository.UserRepository;
import com.example.mini_bank.infrastructure.security.AuthUser;
import com.example.mini_bank.infrastructure.security.JwtService;
import com.example.mini_bank.presentation.dto.auth.AuthResponse;
import com.example.mini_bank.presentation.dto.auth.LoginRequest;
import com.example.mini_bank.presentation.dto.auth.RegisterRequest;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserRepository users,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public User register(RegisterRequest request) {
        String email = normalize(request.email());
        if (users.existsByEmail(email)) {
            throw new EmailAlreadyUsedException();
        }
        String hash = passwordEncoder.encode(request.password());
        User user = User.register(email, hash, request.fullName().trim());
        try {
            return users.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            throw new EmailAlreadyUsedException();
        }
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        normalize(request.email()), request.password()));

        AuthUser user = (AuthUser) authentication.getPrincipal();
        return new AuthResponse(
                jwtService.generateToken(user), "Bearer", jwtService.getExpirationSeconds());
    }

    private static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
