package com.neobank.accountservice.entity;

import com.neobank.accountservice.enums.AccountStatus;
import com.neobank.accountservice.exception.InsufficientFundsException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;


public class AccountEntityTest {

    @Test
    void shouldCreateActiveAccountWithZeroBalanceWhenUnitalBalanceIsNull() {
        //Arrange & Act
        AccountEntity account  = new AccountEntity("NB1234567890", "Karim",null, "EUR");

        // Assert (AssertJ fluent assertions — much more readable than JUnit assertEquals!)
        assertThat(account.getStatus()).isEqualTo(AccountStatus.ACTIVE); //assert that the account status is ACTIVE

        assertThat(account.getBalance()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(account.getCreatedAt()).isNotNull();
        assertThat(account.getCurrency()).isEqualTo("EUR");
    }

    @Test
    void shouldCreditAccountSuccessfully() {
        AccountEntity account = new AccountEntity("NB1234567890", "Karim",  new BigDecimal("100.00"), "EUR");

        account.credit(new BigDecimal("50.25"));

        assertThat(account.getBalance()).isEqualByComparingTo(new BigDecimal("150.25"));
    }

    @Test
    void shouldDebitAccountSuccessfully() {
        AccountEntity account = new AccountEntity("NB1234567890", "Karim",  new BigDecimal("100.00"), "EUR");

        account.debit(new BigDecimal("50.25"));

        assertThat(account.getBalance()).isEqualByComparingTo(new BigDecimal("49.75"));
    }

    @Test
    void shouldThrowInsufficientFundsWhenDebitExceedsBalance() {
        AccountEntity account = new AccountEntity("NB1234567890", "Karim",  new BigDecimal("100.00"), "EUR");

        assertThatThrownBy(() -> account.debit(new BigDecimal("150.25")))
                .isInstanceOf(InsufficientFundsException.class)
                .hasMessageContaining("Account Dont have sufficient Funds");
    }

    @Test
    void shouldRejectNonPositiveCreditAmount() {
        AccountEntity account = new AccountEntity("NB1234567890", "Karim",  new BigDecimal("100.00"), "EUR");

        assertThatThrownBy(() -> account.credit(new BigDecimal("-50.25")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("strictly positive");

        // Proves the failed debit didn't partially mutate the balance
        assertThat(account.getBalance()).isEqualByComparingTo("100.00");
    }

}
