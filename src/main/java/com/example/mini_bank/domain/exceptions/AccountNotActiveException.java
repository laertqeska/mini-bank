package com.example.mini_bank.domain.exceptions;

import com.example.mini_bank.domain.valueObjects.AccountStatus;

public class AccountNotActiveException extends RuntimeException {
    public AccountNotActiveException(Long id, AccountStatus status) {
        super("Account with id : " + id + " is not active but is " + status.name());
    }
}
