package com.example.mini_bank.domain.exceptions;

public class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException(Long id) {
        super("Insufficient funds for account with id: " + id);
    }
}
