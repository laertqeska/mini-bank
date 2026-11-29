package com.example.mini_bank.domain.entities;

import com.example.mini_bank.domain.valueObjects.Role;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false,unique = true)
    private String email;

    @Column(name = "password_hash",nullable = false)
    private String passwordHash;

    @Column(name = "full_name")
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(name = "created_at",nullable = false,updatable = false)
    private Instant createdAt;

    protected User(){}

    private User(String email, String passwordHash, String fullName, Role role) {
        this.email = Objects.requireNonNull(email);
        this.passwordHash = Objects.requireNonNull(passwordHash);
        this.fullName = Objects.requireNonNull(fullName);
        this.role = Objects.requireNonNull(role);
        this.createdAt = Instant.now();
    }

    public static User register(String email, String passwordHash, String fullName) {
        return new User(email, passwordHash, fullName, Role.CUSTOMER);
    }


    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getFullName() {
        return fullName;
    }

    public Role getRole() { return role; }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
