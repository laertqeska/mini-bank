package com.example.mini_bank.presentation.dto;

import com.example.mini_bank.domain.entities.Account;
import com.example.mini_bank.domain.valueObjects.AccountStatus;
import com.example.mini_bank.domain.valueObjects.Iban;

public record AccountResponse(
        Long id,
        Long userId,
        Iban iban,
        MoneyResponse balance,
        AccountStatus status
) {
    public static AccountResponse from(Account account){
        return new AccountResponse(account.getId(),account.getUserId(),account.getIban(),MoneyResponse.from(account.getBalance()),account.getStatus());
    }
}
