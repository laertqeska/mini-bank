package com.example.mini_bank.presentation.dto;

import com.example.mini_bank.domain.entities.Transfer;
import com.example.mini_bank.domain.valueObjects.TransferStatus;

import java.time.Instant;

public record TransferResponse(
        Long id,
        Long fromAccountId,
        Long toAccountId,
        MoneyResponse amount,
        TransferStatus status,
        Instant createdAt
) {

    public static TransferResponse from(Transfer transfer) {
        return new TransferResponse(
                transfer.getId(),
                transfer.getFromAccount().getId(),
                transfer.getToAccount().getId(),
                MoneyResponse.from(transfer.getAmount()),
                transfer.getStatus(),
                transfer.getCreatedAt()
        );
    }
}