package com.example.mini_bank.infrastructure.repository;

import com.example.mini_bank.domain.entities.IdempotencyRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface IdempotencyRecordRepository
        extends JpaRepository<IdempotencyRecord, Long> {

    @Query("""
        SELECT r FROM IdempotencyRecord r
        WHERE r.user.id = :userId
          AND r.idempotencyKey.value = :key
        """)
    Optional<IdempotencyRecord> findByUserAndKey(
            @Param("userId") Long userId,
            @Param("key") String key
    );
}