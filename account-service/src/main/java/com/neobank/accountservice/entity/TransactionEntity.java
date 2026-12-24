package com.neobank.accountservice.entity;

import com.neobank.accountservice.enums.TransactionType;
import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "t_transactions")
@Getter // Immutable ledger entry: NEVER has setters!
public class TransactionEntity {

    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @Column(length = 36, updatable = false, nullable = false)
    private @Id String id;

    // FetchType.LAZY is MANDATORY on @ManyToOne (JPA defaults to EAGER, which causes N+1 query disasters!)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false, updatable = false)
    private AccountEntity account;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false, length = 20)
    private TransactionType type;

    @Column(nullable = false, updatable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(name = "balance_after", nullable = false, updatable = false, precision = 19, scale = 4)
    private BigDecimal balanceAfter;

    @Column(name = "idempotency_key", nullable = false, unique = true, updatable = false, length = 64)
    private String idempotencyKey;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected TransactionEntity() {
    }

    public TransactionEntity(AccountEntity account, TransactionType type, BigDecimal amount, BigDecimal balanceAfter, String idempotencyKey) {
        this.account = account;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.idempotencyKey = idempotencyKey;
        this.createdAt = Instant.now();
    }
}
