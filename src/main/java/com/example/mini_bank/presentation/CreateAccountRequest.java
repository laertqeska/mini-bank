package com.example.mini_bank.presentation;

import jakarta.validation.constraints.NotNull;

import java.util.Currency;

public record CreateAccountRequest(
        @NotNull Currency currency
        ) {
}
