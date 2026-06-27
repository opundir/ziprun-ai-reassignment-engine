package com.example.transactiondemo.account;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class AccountServiceTest {

    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountRepository accountRepository;

    @Test
    void transferMovesMoneyBetweenAccounts() {
        AccountResponse alice = accountService.createAccount(
                new CreateAccountRequest("Alice", new BigDecimal("100.00"))
        );
        AccountResponse bob = accountService.createAccount(
                new CreateAccountRequest("Bob", new BigDecimal("20.00"))
        );

        accountService.transfer(new TransferRequest(
                alice.id(),
                bob.id(),
                new BigDecimal("30.00")
        ));

        assertThat(accountService.getAccount(alice.id()).balance()).isEqualByComparingTo("70.00");
        assertThat(accountService.getAccount(bob.id()).balance()).isEqualByComparingTo("50.00");
    }

    @Test
    void transferRollsBackWhenBusinessRuleFails() {
        AccountResponse alice = accountService.createAccount(
                new CreateAccountRequest("Carol", new BigDecimal("100.00"))
        );
        AccountResponse bob = accountService.createAccount(
                new CreateAccountRequest("Dave", new BigDecimal("20.00"))
        );

        assertThatThrownBy(() -> accountService.transfer(new TransferRequest(
                alice.id(),
                bob.id(),
                new BigDecimal("130.00")
        ))).isInstanceOf(InsufficientBalanceException.class);

        assertThat(accountService.getAccount(alice.id()).balance()).isEqualByComparingTo("100.00");
        assertThat(accountService.getAccount(bob.id()).balance()).isEqualByComparingTo("20.00");
    }

    @Test
    void transferRollsBackWhenTargetAccountDoesNotExist() {
        AccountResponse alice = accountService.createAccount(
                new CreateAccountRequest("Eve", new BigDecimal("100.00"))
        );

        assertThatThrownBy(() -> accountService.transfer(new TransferRequest(
                alice.id(),
                999L,
                new BigDecimal("25.00")
        ))).isInstanceOf(AccountNotFoundException.class);

        assertThat(accountRepository.findById(alice.id()))
                .get()
                .extracting(Account::getBalance)
                .satisfies(balance -> assertThat(balance).isEqualByComparingTo("100.00"));
    }
}
