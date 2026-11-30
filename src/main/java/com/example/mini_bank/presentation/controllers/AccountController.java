package com.example.mini_bank.presentation.controllers;

import com.example.mini_bank.application.AccountService;
import com.example.mini_bank.infrastructure.security.AuthUser;
import com.example.mini_bank.presentation.CreateAccountRequest;
import com.example.mini_bank.presentation.dto.AccountResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {
    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public AccountResponse createAccount(@AuthenticationPrincipal AuthUser authUser, @Valid @RequestBody CreateAccountRequest request){
        return AccountResponse.from(accountService.createAccount(authUser.getId(),request));
    }

    @GetMapping
    public List<AccountResponse> getAccounts(
            @AuthenticationPrincipal AuthUser authUser
    ) {
        return accountService.getAccounts(authUser.getId())
                .stream()
                .map(AccountResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public AccountResponse getAccount(@PathVariable Long id, @AuthenticationPrincipal AuthUser authUser){
        return AccountResponse.from(accountService.getOwnedAccount(id,authUser.getId()));
    }
}
