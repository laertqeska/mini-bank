package com.example.mini_bank.presentation.controllers;

import com.example.mini_bank.application.MoneyMovementService;
import com.example.mini_bank.infrastructure.security.AuthUser;
import com.example.mini_bank.presentation.dto.TransactionResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final MoneyMovementService moneyMovementService;

    public TransactionController(
            MoneyMovementService moneyMovementService
    ) {
        this.moneyMovementService = moneyMovementService;
    }

    @GetMapping("/{id}")
    public TransactionResponse getTransaction(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthUser user
    ) {
        return moneyMovementService.getTransaction(
                id,
                user.getId()
        );
    }
}