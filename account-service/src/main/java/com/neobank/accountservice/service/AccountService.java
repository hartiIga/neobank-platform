package com.neobank.accountservice.service;

import com.neobank.accountservice.dto.CreateAccountRequest;
import com.neobank.accountservice.dto.AccountResponse;
import com.neobank.accountservice.dto.TransactionResponse;
import com.neobank.accountservice.entity.AccountEntity;
import com.neobank.accountservice.entity.TransactionEntity;
import com.neobank.accountservice.enums.TransactionType;
import com.neobank.accountservice.exception.AccountNotFoundException;
import com.neobank.accountservice.mapper.AccountMapper;
import com.neobank.accountservice.mapper.TransactionMapper;
import com.neobank.accountservice.repository.AccountRepository;
import com.neobank.accountservice.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/*
    The Service never imports ResponseEntity or HttpStatus
 */

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;

    private final TransactionRepository transactionRepository;
    private final TransactionMapper transactionMapper;

    // Constructor injection (best practice: immutable fields, easy to unit test with Mockito!)
    public AccountService(AccountRepository accountRepository, AccountMapper accountMapper,  TransactionRepository transactionRepository, TransactionMapper transactionMapper) {
        this.accountRepository = accountRepository;
        this.accountMapper = accountMapper;
        this.transactionRepository = transactionRepository;
        this.transactionMapper = transactionMapper;
    }

    // Opens a read-write DB transaction; rolls back automatically on RuntimeException
    @Transactional
    public AccountResponse create(CreateAccountRequest accountRequest) {
        // Backend generates the unique bank account number (never trusted from the client)
        String accountNumber = generateAccountNumber();

        AccountEntity accountEntity = new AccountEntity(
                accountNumber,
                accountRequest.ownerName(),
                accountRequest.initialBalance(),
                accountRequest.currency()
        );

        AccountEntity accountSaved = accountRepository.save(accountEntity);

        return accountMapper.toResponse(accountSaved);
    }

    @Transactional(readOnly = true)
    public AccountResponse getById(String id) {
        AccountEntity account = accountRepository.findById(id)
                .orElseThrow(() ->  new AccountNotFoundException(id));

        return accountMapper.toResponse(account);
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getAll() {
        List<AccountEntity> allAccounts = accountRepository.findAll();

        return accountMapper.toResponse(allAccounts);
    }

    private String generateAccountNumber() {
        // Simple NeoBank account number format: NB + 16 uppercase hex chars (fits our length=34 IBAN column)
        return "NB" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }

    @Transactional
    public TransactionResponse deposit(String accountId, BigDecimal amount, String idempotencyKey) {
        // 1. Idempotency check: if this key was already processed, return the original result safely!
        Optional<TransactionEntity> existing = transactionRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return transactionMapper.toResponse(existing.get());
        }

        // 2. Load account (in Step 3 we'll upgrade this with Pessimistic/Optimistic Locking!)
        AccountEntity account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        // 3. Apply domain rule (updates balance in memory; Hibernate flushes UPDATE at transaction commit)
        account.credit(amount);

        // 4. Record immutable audit entry in the exact same DB transaction
        TransactionEntity transaction = new TransactionEntity(account, TransactionType.DEPOSIT, amount, account.getBalance(), idempotencyKey);
        TransactionEntity saved = transactionRepository.save(transaction);

        return transactionMapper.toResponse(saved);
    }

    @Transactional
    public TransactionResponse withdraw(String accountId, BigDecimal amount, String idempotencyKey) {
        // 1. Idempotency check: if this key was already processed, return the original result safely!
        Optional<TransactionEntity> existing = transactionRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return transactionMapper.toResponse(existing.get());
        }

        // 2. Load account (in Step 3 we'll upgrade this with Pessimistic/Optimistic Locking!)
        AccountEntity account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        // 3. Apply domain rule (updates balance in memory; Hibernate flushes UPDATE at transaction commit)
        account.debit(amount);

        // 4. Record immutable audit entry in the exact same DB transaction
        TransactionEntity transaction = new TransactionEntity(account, TransactionType.WITHDRAWAL, amount, account.getBalance(), idempotencyKey);
        TransactionEntity saved = transactionRepository.save(transaction);

        return transactionMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactions(String accountId) {
        if (!accountRepository.existsById(accountId))
            throw new AccountNotFoundException(accountId);

        List<TransactionEntity> listTransaction =  transactionRepository.findByAccountIdOrderByCreatedAtDesc(accountId);

        return transactionMapper.toResponse(listTransaction);
    }

}
