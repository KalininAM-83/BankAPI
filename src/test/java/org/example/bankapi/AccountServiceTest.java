package org.example.bankapi;

import org.example.bankapi.model.entities.Account;
import org.example.bankapi.model.enums.Currency;
import org.example.bankapi.services.AccountService;
import org.example.bankapi.services.TransactionService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.UUID;

@SpringBootTest
@ActiveProfiles("test")
public class AccountServiceTest {
    @Autowired
    private AccountService accountService;

    @Autowired
    private TransactionService transactionService;

    private UUID customerId;

    @BeforeEach
    void setUp() {
        customerId = UUID.randomUUID();
    }

    @Test
    void testCreateAccount() {
        Account account = accountService.createAccount(customerId, "Test account", Currency.USD,
                BigDecimal.valueOf(100));
        Assertions.assertNotNull(account.getId(), "ID не должен быть null");
        Assertions.assertEquals("Test account", account.getName());
        Assertions.assertEquals(BigDecimal.valueOf(100), account.getBalance());
        Assertions.assertEquals(Currency.USD, account.getCurrency());
    }

    @Test
    void testDeposit() {
        Account account = accountService.createAccount(customerId, "Deposit account", Currency.USD,
                BigDecimal.valueOf(100));
        accountService.deposit(account.getId(), BigDecimal.valueOf(50));
        Assertions.assertEquals(0,
                accountService.getAccount(account.getId()).getBalance().compareTo(BigDecimal.valueOf(150)));
    }

    @Test
    void testWithdraw() {
        Account account = accountService.createAccount(customerId, "Withdraw Test", Currency.USD,
                BigDecimal.valueOf(100));
        accountService.withdraw(account.getId(), BigDecimal.valueOf(50));
        Assertions.assertEquals(0,
                accountService.getAccount(account.getId()).getBalance().compareTo(BigDecimal.valueOf(50)));
    }

    @Test
    void testWithdrawOverflow() {
        Account account = accountService.createAccount(customerId, "Withdraw Test", Currency.USD,
                BigDecimal.valueOf(100));
        RuntimeException ex = Assertions.assertThrows(RuntimeException.class,
                () -> accountService.withdraw(account.getId(), BigDecimal.valueOf(150)));
        Assertions.assertEquals("Недостаточно средств", ex.getMessage());
    }

    @Test
    void testTransfer() {
        Account accountFrom = accountService.createAccount(customerId, "Transfer from", Currency.USD,
                BigDecimal.valueOf(200));
        Account accountTo = accountService.createAccount(UUID.randomUUID(), "Transfer to", Currency.USD,
                BigDecimal.valueOf(100));

        accountService.transfer(accountFrom.getId(), accountTo.getId(), BigDecimal.valueOf(50));
        Assertions.assertEquals(0,
                accountService.getAccount(accountFrom.getId()).getBalance().compareTo(BigDecimal.valueOf(150)));
        Assertions.assertEquals(0,
                accountService.getAccount(accountTo.getId()).getBalance().compareTo(BigDecimal.valueOf(150)));
    }
}
