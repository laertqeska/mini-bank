package com.example.mini_bank.domain.entities;

import com.example.mini_bank.domain.exceptions.AccountNotActiveException;
import com.example.mini_bank.domain.exceptions.InsufficientFundsException;
import com.example.mini_bank.domain.valueObjects.AccountStatus;
import com.example.mini_bank.domain.valueObjects.Iban;
import com.example.mini_bank.domain.valueObjects.Money;
import jakarta.persistence.*;

@Entity
@Table(name = "accounts")
public class Account {
    @Id @GeneratedValue
    private Long id;

    @Column(name = "user_id",nullable = false)
    private Long userId;

    @Embedded
    @AttributeOverride(
            name = "value",
            column =
            @Column(
                    name = "iban",
                    nullable = false,
                    unique = true
            )
    )
    private Iban iban;

    @Embedded
    @AttributeOverride(
            name = "amount",
            column =
                    @Column(
                            name = "balance_amount",
                            precision = 19,
                            scale = 2,
                            nullable = false
                    )
    )
    @AttributeOverride(
            name = "currency",
            column =
                    @Column(
                            name = "balance_currency",
                            length = 3,
                            nullable = false
                    )
    )
    private Money balance;

    @Enumerated(EnumType.STRING)
    private AccountStatus status;

    @Version
    private long version;


    protected Account(){}


    public void withdraw(Money amount){
        ensureActive();
        if(!amount.isPositive()) throw new IllegalArgumentException("amount must be positive");
        if(amount.isGreaterThan(balance)) throw new InsufficientFundsException(id);
        this.balance = balance.subtract(amount);
    }

    public void deposit(Money amount){
        ensureActive();
        if(!amount.isPositive()) throw new IllegalArgumentException("amount must be positive");
        this.balance = balance.add(amount);
    }

    private void ensureActive(){
        if(status != AccountStatus.ACTIVE){
            throw new AccountNotActiveException(id,status);
        }
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public Iban getIban() {
        return iban;
    }

    public Money getBalance() {
        return balance;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public long getVersion() {
        return version;
    }
}
