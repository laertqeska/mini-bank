package com.example.mini_bank.domain.exceptions;

import java.util.Currency;

public class CurrencyMismatchException extends RuntimeException {
    public CurrencyMismatchException(Currency requiredCurrency, Currency givenCurrency) {
        super("Expected: " + requiredCurrency.getDisplayName() + " ; got: " + givenCurrency.getDisplayName());
    }
}
