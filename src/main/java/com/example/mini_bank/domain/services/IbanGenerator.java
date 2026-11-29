package com.example.mini_bank.domain.services;

import com.example.mini_bank.domain.valueObjects.Iban;

public final class IbanGenerator {
    private static final String BANK_CODE = "99999999";

    public static Iban generateIban(String accountNumber){
        String bban= BANK_CODE + accountNumber;
        int check = 98 - Iban.mod97(bban + "AL00");
        return new Iban("AL" + String.format("%02d",check) + bban);
    }
}
