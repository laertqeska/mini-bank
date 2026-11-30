package com.example.mini_bank.presentation.controllers;

import com.example.mini_bank.application.MoneyMovementService;
import com.example.mini_bank.infrastructure.security.AuthUser;
import com.example.mini_bank.presentation.dto.TransferRequest;
import com.example.mini_bank.presentation.dto.TransferResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transfers")
public class TransferController {

    private final MoneyMovementService moneyMovementService;

    public TransferController(
            MoneyMovementService moneyMovementService
    ) {
        this.moneyMovementService = moneyMovementService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransferResponse transfer(
            @AuthenticationPrincipal AuthUser user,

            @RequestHeader("Idempotency-Key")
            String idempotencyKey,

            @Valid @RequestBody TransferRequest request
    ) {
        return moneyMovementService.transfer(
                user.getId(),
                idempotencyKey,
                request
        );
    }

    @GetMapping("/{id}")
    public TransferResponse getTransfer(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthUser user
    ) {
        return moneyMovementService.getTransfer(
                id,
                user.getId()
        );
    }
}