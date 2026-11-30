package com.example.mini_bank.infrastructure.repository;

import com.example.mini_bank.domain.entities.Transfer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransferRepository extends JpaRepository<Transfer, Long> {
}