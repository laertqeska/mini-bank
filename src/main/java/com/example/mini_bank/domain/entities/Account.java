package com.example.mini_bank.domain.entities;

import com.example.mini_bank.domain.exceptions.AccountNotActiveException;
import com.example.mini_bank.domain.exceptions.InsufficientFundsException;
import com.example.mini_bank.domain.valueObjects.AccountStatus;
import com.example.mini_bank.domain.valueObjects.Iban;
import com.example.mini_bank.domain.valueObjects.Money;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;

@Entity
@Table(name = "accounts")
public class Account {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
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

    private Account(Long userId,Iban iban,Money balance){
        this.userId = Objects.requireNonNull(userId);
        this.iban = Objects.requireNonNull(iban);
        this.balance = Objects.requireNonNull(balance);
        status = AccountStatus.ACTIVE;
    }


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

    public static Account open(Long userId, Iban iban, Currency currency){
        return new Account(userId,iban,new Money(new BigDecimal("0"),currency));
    }

    public void close(){
        if(status == AccountStatus.CLOSED){
            throw new IllegalStateException("account is already closed");
        }
        status = AccountStatus.CLOSED;
    }

    public void freeze(){
        if(status == AccountStatus.FREEZE){
            throw new IllegalStateException("account is already frozen");
        }
        status = AccountStatus.FREEZE;
    }

    public void unfreeze(){
        if(!(status == AccountStatus.FREEZE)){
            throw new IllegalStateException("account is already unfrozen");
        }
        status = AccountStatus.ACTIVE;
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
