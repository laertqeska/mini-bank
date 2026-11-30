package com.example.mini_bank.presentation.dto;

import com.example.mini_bank.domain.valueObjects.Money;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public record MoneyRequest(

        @NotNull
        @DecimalMin("0.01")
        @Digits(integer = 17, fraction = 2)
        BigDecimal amount,

        @NotBlank
        @Pattern(regexp = "^[A-Za-z]{3}$")
        String currency

) {
    public static MoneyResponse from(Money money) {
        return new MoneyResponse(
                money.amount(),
                money.currency().getCurrencyCode()
        );
    }
}