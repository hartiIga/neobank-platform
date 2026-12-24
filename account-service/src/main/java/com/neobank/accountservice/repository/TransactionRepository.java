package com.neobank.accountservice.repository;

import com.neobank.accountservice.entity.TransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<TransactionEntity, String> {

    // Used to detect duplicate/retried requests via Idempotency-Key
    Optional<TransactionEntity> findByIdempotencyKey(String idempotencyKey);

    // Returns an account's ledger history, newest transactions first
    List<TransactionEntity> findByAccountIdOrderByCreatedAtDesc(String accountId);
}
