package com.example.mini_bank.domain.entities;

import com.example.mini_bank.domain.valueObjects.Money;
import com.example.mini_bank.domain.valueObjects.TransferStatus;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "transfers")
public class Transfer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "from_account_id",nullable = false)
    private Account fromAccount;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "to_account_id",nullable = false)
    private Account toAccount;

    @Embedded
    @AttributeOverride(
            name = "amount",
            column =
                    @Column(
                            name = "amount",
                            precision = 19,
                            scale = 2,
                            nullable = false
                    )
    )
    @AttributeOverride(
            name = "currency",
            column =
                    @Column(
                            name = "currency",
                            length = 3,
                            nullable = false
                    )
    )
    private Money amount;

    @Enumerated(EnumType.STRING)
    private TransferStatus status;

    @Column(name = "created_at",nullable = false, updatable = false)
    private Instant createdAt;

    protected Transfer(){}

    private Transfer(Account fromAccount, Account toAccount, Money amount) {
        Objects.requireNonNull(fromAccount);
        Objects.requireNonNull(toAccount);
        Objects.requireNonNull(amount);

        if (fromAccount.getId().equals(toAccount.getId())) {
            throw new IllegalArgumentException(
                    "Cannot transfer to the same account"
            );
        }

        if (!amount.isPositive()) {
            throw new IllegalArgumentException(
                    "Transfer amount must be positive"
            );
        }

        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.amount = amount;
        this.status = TransferStatus.PENDING;
        this.createdAt = Instant.now();
    }


    public static Transfer create(Account fromAccount,Account toAccount,Money amount){
        return new Transfer(fromAccount,toAccount,amount);
    }

    public void complete(){
        if(status != TransferStatus.PENDING){
            throw new IllegalStateException("Transfer is not pending!");
        }
        this.status = TransferStatus.SUCCESS;
    }

    public void fail(){
        if(status != TransferStatus.PENDING){
            throw new IllegalStateException("Transfer is not pending!");
        }
        this.status = TransferStatus.FAILURE;
    }

    public Long getId() {
        return id;
    }

    public Account getFromAccount() {
        return fromAccount;
    }

    public Account getToAccount() {
        return toAccount;
    }

    public Money getAmount() {
        return amount;
    }

    public TransferStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
