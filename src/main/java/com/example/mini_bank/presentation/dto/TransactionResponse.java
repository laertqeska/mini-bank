package com.example.mini_bank.presentation.dto;

import com.example.mini_bank.domain.entities.Transaction;
import com.example.mini_bank.domain.valueObjects.EntryType;

import java.time.Instant;

public record TransactionResponse(
        Long id,
        Long accountId,
        MoneyResponse amount,
        MoneyResponse balanceAfter,
        EntryType entryType,
        Long transferId,
        Instant createdAt
) {

    public static TransactionResponse from(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getAccountId(),
                MoneyResponse.from(transaction.getAmount()),
                MoneyResponse.from(transaction.getBalanceAfter()),
                transaction.getEntryType(),
                transaction.getTransferId(),
                transaction.getCreatedAt()
        );
    }
}