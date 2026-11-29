package com.example.mini_bank.domain.valueObjects;

import com.example.mini_bank.domain.exceptions.CurrencyMismatchException;
import com.example.mini_bank.domain.exceptions.InvalidAmountException;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;

public record Money(
        BigDecimal amount,
        Currency currency
) {
    public Money{
        Objects.requireNonNull(amount,"amount cannot be null");
        Objects.requireNonNull(currency,"currency cannot be null");
        if(amount.scale() > 2){
            throw new InvalidAmountException("amount cannot have more than 2 decimal places");
        }
    }

    public Money add(Money other){
        Objects.requireNonNull(other);
        currencyMismatchCheck(other);
        BigDecimal newAmount = amount.add(other.amount);
        return new Money(newAmount,currency);
    }

    public Money subtract(Money other){
        Objects.requireNonNull(other);
        currencyMismatchCheck(other);
        BigDecimal newAmount = amount.subtract(other.amount);
        return new Money(newAmount,currency);
    }

    public boolean isGreaterThan(Money other){
        Objects.requireNonNull(other);
        currencyMismatchCheck(other);
        return amount.compareTo(other.amount) > 0;
    }

    public boolean isLessThan(Money other){
        Objects.requireNonNull(other);
        currencyMismatchCheck(other);
        return amount.compareTo(other.amount) < 0;
    }

    public boolean isPositive(){
        return this.amount.signum() > 0;
    }

    private void currencyMismatchCheck(Money other){
        if(!currency.equals(other.currency)){
            throw new CurrencyMismatchException(currency,other.currency);
        }
    }
}
