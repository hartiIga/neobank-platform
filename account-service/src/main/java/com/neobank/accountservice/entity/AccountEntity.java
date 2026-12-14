package com.neobank.accountservice.entity;

import com.neobank.accountservice.enums.AccountStatus;
import com.neobank.accountservice.exception.AccountInactiveException;
import com.neobank.accountservice.exception.InsufficientFundsException;
import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "t_accounts")
@Getter // Read-only getters are safe; mutations happen ONLY through domain methods below
public class AccountEntity {

    @Id
    //@GeneratedValue(strategy = GenerationType.UUID) // Hibernate génère par defaut l'UUIDv4
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7) // Generates time-ordered UUIDv7 (better DB index locality than random UUIDv4)
    private String id;

    // Max worldwide IBAN length is 34 chars; must be unique across the bank
    @Column(name = "account_number", nullable = false, unique = true, length = 34)
    private String accountNumber;

    @Column(name = "owner_name", nullable = false, length = 100)
    private String ownerName;

    // Banking standard: exact decimal with 19 total digits, 4 decimal places
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal balance;

    // ISO 4217 3-letter currency code (e.g., EUR, USD, MAD)
    @Column(nullable = false, length = 3)
    private String currency;

    // Always store enums as STRING, never ORDINAL (adding an enum value later would corrupt ORDINALs!)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccountStatus status;

    // Instant is strictly UTC, avoiding server timezone bugs
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;//Instant is always UTC.

    // Required by JPA; 'protected' prevents app code from creating uninitialized accounts
    protected AccountEntity() {
    }

    // Controlled constructor: every new account starts valid, ACTIVE, and timestamped in UTC
    public AccountEntity(String accountNumber, String ownerName, BigDecimal initialBalance, String currency) {
        this.accountNumber = accountNumber;
        this.ownerName = ownerName;
        this.balance = initialBalance != null ? initialBalance : BigDecimal.ZERO;
        this.currency = currency;
        this.status = AccountStatus.ACTIVE;
        this.createdAt = Instant.now();
    }

    // Domain method: enforces banking invariants before adding money
    public void credit(BigDecimal amount) {
        if (this.status != AccountStatus.ACTIVE) {
            throw new AccountInactiveException(this.status);
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Credit amount must be strictly positive");
        }
        this.balance = this.balance.add(amount);
    }

    public void debit(BigDecimal amount) {
        if (this.status != AccountStatus.ACTIVE) {
            throw new AccountInactiveException(this.status);
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Debit amount must be strictly positive");
        }
        if (this.balance.compareTo(amount) < 0) {
            throw new InsufficientFundsException(amount);
        }
        this.balance = this.balance.subtract(amount);
    }
}
