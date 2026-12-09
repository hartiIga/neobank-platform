package com.neobank.accountservice.entity;

import com.neobank.accountservice.enums.AccountStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Entity
@Table(name = "t_accounts")
@Getter
@Setter
public class AccountEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID) // Hibernate gère l'UUIDv7 automatiquement
    private String id;

    private String accountNumber;

    private String ownerName;

    private BigDecimal balance;

    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "status")
    private AccountStatus status;

    private LocalDateTime createdAt;

    public AccountEntity() {
    }

    public AccountEntity(String accountNumber, String ownerName, BigDecimal balance, String currency, AccountStatus status) {
        this.accountNumber = accountNumber;
        this.ownerName = ownerName;
        this.balance = balance;
        this.currency = currency;
        this.status = status;
        this.createdAt =  LocalDateTime.now(ZoneOffset.UTC);;
    }
}
