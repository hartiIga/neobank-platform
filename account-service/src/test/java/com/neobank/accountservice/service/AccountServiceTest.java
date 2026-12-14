package com.neobank.accountservice.service;


import com.neobank.accountservice.dto.AccountResponse;
import com.neobank.accountservice.dto.CreateAccountRequest;
import com.neobank.accountservice.entity.AccountEntity;
import com.neobank.accountservice.enums.AccountStatus;
import com.neobank.accountservice.mapper.AccountMapper;
import com.neobank.accountservice.repository.AccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.neobank.accountservice.exception.AccountNotFoundException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Boots Mockito only (NO Spring context -> super fast!)
@ExtendWith(MockitoExtension.class)
public class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private AccountMapper accountMapper;

    // Creates AccountService and injects the two @Mock objects into its constructor
    @InjectMocks
    private AccountService accountService;

    @Test
    void shouldCreateAccountWithGeneratedAccountNumber() {
        CreateAccountRequest request = new CreateAccountRequest("Karim", new BigDecimal("250.00"), "EUR");
        AccountResponse expected = new AccountResponse("id-1", "NB123", "Karim", new BigDecimal("100.00"), "EUR", AccountStatus.ACTIVE, Instant.now());

        //Stub repository & mapper behavior
        when(accountRepository.save(any(AccountEntity.class))).thenAnswer(inv -> inv.getArgument(0));
        when(accountMapper.toResponse(any(AccountEntity.class))).thenReturn(expected);

        AccountResponse result = accountService.create(request);

        // ArgumentCaptor lets us inspect the exact AccountEntity passed to repository.save()
        ArgumentCaptor<AccountEntity> captor = ArgumentCaptor.forClass(AccountEntity.class);
        verify(accountRepository).save(captor.capture());

        assertThat(captor.getValue().getAccountNumber()).startsWith("NB").hasSize(18);
        assertThat(captor.getValue().getOwnerName()).isEqualTo("Karim");
        assertThat(result).isEqualTo(expected);
    }

    @Test
    void shouldThrowAccountNotFoundWhenIdDoesNotExist() {
//        when(accountRepository.findById(anyString())).thenReturn(Optional.empty());
        when(accountRepository.findById("unknown-id")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.getById("unknown-id"))
                .isInstanceOf(AccountNotFoundException.class)
                .hasMessageContaining("unknown-id");
    }


}
