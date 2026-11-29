package com.example.mini_bank.application;

import com.example.mini_bank.domain.entities.User;
import com.example.mini_bank.infrastructure.repository.UserRepository;
import com.example.mini_bank.infrastructure.security.AuthUser;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Objects;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User me(AuthUser authUser){
        Objects.requireNonNull(authUser);
        return userRepository.findById(authUser.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
