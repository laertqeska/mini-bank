package com.example.mini_bank.presentation.dto;

import com.example.mini_bank.domain.valueObjects.Money;

import java.math.BigDecimal;
import java.util.Currency;

public record MoneyResponse(
        BigDecimal amount,
        String currency
) {
    public static MoneyResponse from(Money money) {
        return new MoneyResponse(
                money.amount(),
                money.currency().getCurrencyCode()
        );
    }
}
