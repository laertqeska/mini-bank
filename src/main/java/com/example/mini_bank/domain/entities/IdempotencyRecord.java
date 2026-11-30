package com.example.mini_bank.domain.entities;

import com.example.mini_bank.domain.valueObjects.IdempotencyKey;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(
        name = "idempotency_records",
        uniqueConstraints = {@UniqueConstraint(
                name = "uk_idempotency_user_key",
                columnNames = {"user_id","idempotency_key"}
        )}
)
public class IdempotencyRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "user_id",nullable = false)
    private User user;

    @Embedded
    @AttributeOverride(
            name = "value",
            column = @Column(name = "idempotency_key",nullable = false,length = 128)
    )
    private IdempotencyKey idempotencyKey;

    @Column(name = "transfer_id")
    private Long transferId;

    @Column(name = "request_hash",nullable = false,length = 64)
    private String requestHash;

    @Column(name = "response_status")
    private Integer responseStatus;

    @Column(name = "created_at",nullable = false,updatable = false)
    private Instant createdAt;

    protected IdempotencyRecord(){}

    private IdempotencyRecord(
            User user,
            IdempotencyKey idempotencyKey,
            String requestHash
    ){
        Objects.requireNonNull(user,"User cannot be null");
        Objects.requireNonNull(idempotencyKey,"Idempotency key cannot be null");
        Objects.requireNonNull(requestHash,"requestHash cannot be null");
        this.user = user;
        this.idempotencyKey = idempotencyKey;
        this.requestHash = requestHash;
        createdAt = Instant.now();
    }

    public static IdempotencyRecord create(User  user,IdempotencyKey key,String requestHash){
        return new IdempotencyRecord(user,key,requestHash);
    }


    public void complete(Long transferId, Integer responseStatus) {
        Objects.requireNonNull(transferId, "Transfer ID cannot be null");
        Objects.requireNonNull(responseStatus, "Response status cannot be null");

        if (this.transferId != null) {
            throw new IllegalStateException("Idempotency record already completed");
        }

        this.transferId = transferId;
        this.responseStatus = responseStatus;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public IdempotencyKey getIdempotencyKey() {
        return idempotencyKey;
    }

    public Long getTransferId() { return transferId; }

    public String getRequestHash() {
        return requestHash;
    }

    public Integer getResponseStatus() {
        return responseStatus;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

}
