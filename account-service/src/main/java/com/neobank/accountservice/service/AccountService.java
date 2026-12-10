package com.neobank.accountservice.service;

import com.neobank.accountservice.dto.CreateAccountRequest;
import com.neobank.accountservice.dto.AccountResponse;
import com.neobank.accountservice.entity.AccountEntity;
import com.neobank.accountservice.mapper.AccountMapper;
import com.neobank.accountservice.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;


/*

    The Service never imports ResponseEntity or HttpStatus

 */

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;

    // Constructor injection (best practice: immutable fields, easy to unit test with Mockito!)
    public AccountService(AccountRepository accountRepository, AccountMapper accountMapper) {
        this.accountRepository = accountRepository;
        this.accountMapper = accountMapper;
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
                .orElseThrow(() ->  new NoSuchElementException("Account not found with id: " + id));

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
}
