package com.example.mini_bank.domain.valueObjects;

import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public record IdempotencyKey(String value) {
    public IdempotencyKey{
        Objects.requireNonNull(value);
        if(value.isBlank()){
            throw new IllegalArgumentException("Value cannot be null");
        }
        value = value.trim();
        if(value.length() > 128) {
            throw new IllegalArgumentException("Value cannot exceed 128 characters");
        }
    }

    public static IdempotencyKey of(String value){
        return new IdempotencyKey(value);
    }

    public String value(){
        return value;
    }
}
