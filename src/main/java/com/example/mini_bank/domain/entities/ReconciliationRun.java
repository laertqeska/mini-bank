package com.example.mini_bank.domain.entities;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "reconciliation_runs")
public class ReconciliationRun {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "started_at",nullable = false,updatable = false)
    private Instant startedAt;


    @Column(name = "completedAt",nullable = false)
    private Instant completedAt;

    @Column(name = "account_checked")
    private int accountChecked;

    @Column(name = "mismatches_found")
    private int mismatchesFound;

    protected ReconciliationRun(){}

    private ReconciliationRun(Instant startedAt){
        Objects.requireNonNull(startedAt);
        this.startedAt = startedAt;
    }

    public static ReconciliationRun start(){
        return new ReconciliationRun(Instant.now());
    }

    public void complete(int accountChecked,int mismatchesFound){
        if(completedAt != null){
             throw new IllegalStateException("Reconciliation run has already been completed");
        }
        if(accountChecked < 0 || mismatchesFound < 0){
            throw new IllegalArgumentException("Invalid reconciliation counts");
        }

        this.accountChecked = accountChecked;
        this.mismatchesFound = mismatchesFound;
        this.completedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public int getAccountChecked() {
        return accountChecked;
    }

    public int getMismatchesFound() {
        return mismatchesFound;
    }
}
