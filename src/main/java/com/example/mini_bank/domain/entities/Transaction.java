package com.example.mini_bank.domain.entities;

import com.example.mini_bank.domain.exceptions.CurrencyMismatchException;
import com.example.mini_bank.domain.valueObjects.EntryType;
import com.example.mini_bank.domain.valueObjects.Money;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "transactions")
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_id",nullable = false)
    private Long accountId;

    @Embedded
    @AttributeOverride(
            name = "amount",
            column = @Column(
                    name = "amount",
                    precision = 19,
                    scale = 2,
                    nullable = false
            )
    )
    @AttributeOverride(
            name = "currency",
            column = @Column(
                    name = "currency",
                    length = 3,
                    nullable = false
            )
    )
    private Money amount;

    @Embedded
    @AttributeOverride(
            name = "amount",
            column =
                    @Column(
                            name = "balance_after_amount",
                            precision = 19,
                            scale = 2,
                            nullable = false
                    )
    )
    @AttributeOverride(
            name = "currency",
            column =
                    @Column(
                            name = "balance_after_currency",
                            length = 3,
                            nullable = false
                    )
    )
    private Money balanceAfter;

    @Column(name="transfer_id")
    private Long transferId;

    @Enumerated(EnumType.STRING)
    private EntryType entryType;

    @Column(name = "created_at",nullable = false,updatable = false)
    private Instant createdAt;

    protected Transaction(){}

    private Transaction(
            Long accountId,
            Money amount,
            Money balanceAfter,
            EntryType entryType,
            Long transferId
    ){
        this.accountId = Objects.requireNonNull(accountId);
        this.amount = Objects.requireNonNull(amount);
        this.balanceAfter = Objects.requireNonNull(balanceAfter);
        this.entryType = Objects.requireNonNull(entryType);

        if(!amount.isPositive()){
            throw new IllegalArgumentException("amount must be positive");
        }

        if (!amount.currency().equals(balanceAfter.currency())) {
            throw new CurrencyMismatchException(
                    amount.currency(),
                    balanceAfter.currency()
            );
        }

        boolean isTransfer = entryType == EntryType.TRANSFER_IN || entryType == EntryType.TRANSFER_OUT;

        if (isTransfer && transferId == null) {
            throw new IllegalArgumentException(
                    "Transfer ID is required for transfer entries"
            );
        }

        if (!isTransfer && transferId != null) {
            throw new IllegalArgumentException(
                    "Non-transfer entries cannot have a transfer ID"
            );
        }

        this.transferId = transferId;
        this.createdAt = Instant.now();
    }

    public static Transaction deposit(
            Long accountId,
            Money amount,
            Money balanceAfter
    ){
        return new Transaction(accountId,amount,balanceAfter,EntryType.DEPOSIT,null);
    }

    public static Transaction withdraw(
            Long accountId,
            Money amount,
            Money balanceAfter
    ){
        return new Transaction(accountId,amount,balanceAfter,EntryType.WITHDRAWAL,null);
    }

    public static Transaction transferIn(
            Long accountId,
            Money amount,
            Money balanceAfter,
            Long transferId
    ){
        return new Transaction(accountId,amount,balanceAfter,EntryType.TRANSFER_IN,transferId);
    }

    public static Transaction transferOut(
            Long accountId,
            Money amount,
            Money balanceAfter,
            Long transferId
    ){
        return new Transaction(accountId,amount,balanceAfter,EntryType.TRANSFER_OUT,transferId);
    }

    public Long getId() {
        return id;
    }

    public Money getBalanceAfter() {
        return balanceAfter;
    }

    public Long getTransferId() {
        return transferId;
    }

    public Long getAccountId() {
        return accountId;
    }

    public Money getAmount() {
        return amount;
    }

    public EntryType getEntryType() {
        return entryType;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
