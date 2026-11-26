package com.example.mini_bank.domain.valueObjects;

import jakarta.persistence.Embeddable;

import java.util.Locale;
import java.util.Objects;

@Embeddable
public record Iban(String value) {
    public Iban {
        Objects.requireNonNull(value, "IBAN cannot be null");
        value = value.replace(" ", "").toUpperCase(Locale.ROOT);
        if (!value.matches("AL[0-9]{10}[A-Z0-9]{16}"))
            throw new IllegalArgumentException("Invalid Albanian IBAN format");
        if (mod97(value.substring(4) + value.substring(0, 4)) != 1)
            throw new IllegalArgumentException("IBAN failed the mod-97 check");
    }

    private static int mod97(String rearranged) {
        int remainder = 0;
        for (char c : rearranged.toCharArray()) {
            int n = Character.getNumericValue(c);
            remainder = (n < 10 ? remainder * 10 + n : remainder * 100 + n) % 97;
        }
        return remainder;
    }
}
