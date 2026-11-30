package com.example.mini_bank.presentation.controllers;

import com.example.mini_bank.application.MoneyMovementService;
import com.example.mini_bank.domain.valueObjects.EntryType;
import com.example.mini_bank.infrastructure.security.AuthUser;
import com.example.mini_bank.presentation.dto.MoneyRequest;
import com.example.mini_bank.presentation.dto.TransactionResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.example.mini_bank.presentation.dto.PageResponse;

import java.time.Instant;

@RestController
@RequestMapping("/api/v1/accounts")
public class MoneyMovementController {

    private final MoneyMovementService moneyMovementService;

    public MoneyMovementController(
            MoneyMovementService moneyMovementService
    ) {
        this.moneyMovementService = moneyMovementService;
    }

    @PostMapping("/{id}/deposits")
    @PreAuthorize("hasRole('ADMIN')")
    public TransactionResponse deposit(
            @PathVariable Long id,
            @Valid @RequestBody MoneyRequest request
    ) {
        return moneyMovementService.deposit(id, request);
    }

    @PostMapping("/{id}/withdrawals")
    public TransactionResponse withdraw(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthUser user,
            @Valid @RequestBody MoneyRequest request
    ) {
        return moneyMovementService.withdraw(
                user.getId(),
                id,
                request
        );
    }

    @GetMapping("/{id}/transactions")
    public PageResponse<TransactionResponse> getTransactions(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthUser user,

            @RequestParam(required = false)
            EntryType type,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant from,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant to,

            @RequestParam(defaultValue = "0")
            @Min(0) int page,

            @RequestParam(defaultValue = "20")
            @Min(1) @Max(100) int size
    ) {
        return PageResponse.from(
                moneyMovementService.getAccountTransactions(
                        id,
                        user.getId(),
                        type,
                        from,
                        to,
                        page,
                        size
                )
        );
    }
}