package org.example.bankapi.services;

import org.example.bankapi.model.entities.Account;
import org.example.bankapi.model.enums.AccountStatus;
import org.example.bankapi.model.enums.Currency;
import org.example.bankapi.repository.AccountRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class AccountService {
    //private final Map<UUID, Account> accountRepository = new HashMap<>();
    private final TransactionService transactionService;

    private final AccountRepository accountRepository;

    public AccountService(TransactionService transactionService, AccountRepository accountRepository) {
        this.transactionService = transactionService;
        this.accountRepository = accountRepository;
    }

    public Account createAccount(UUID customerId, String name, Currency currency, BigDecimal initialBalance) {
        Account account = new Account();
        account.setId(UUID.randomUUID());
        account.setCustomerId(customerId);
        account.setName(name);
        account.setCurrency(currency);
        account.setBalance(initialBalance);
        account.setCreatedAt(OffsetDateTime.now());
        account.setUpdatedAt(OffsetDateTime.now());
        account.setStatus(AccountStatus.ACTIVE);
        accountRepository.save(account);
        return account;
    }

    public void deposit(UUID accountId, BigDecimal amount) {
        Account account = accountRepository.findById(accountId).orElse(null);
        if (account == null) {
            throw new RuntimeException("Счёт не найден"); //сделать свои исключения
        }
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new RuntimeException("Счёт не активен");
        }
        account.setBalance(account.getBalance().add(amount));
        account.setUpdatedAt(OffsetDateTime.now());
        accountRepository.save(account);
        transactionService.createTransaction(null, accountId, amount, "Пополнение счёта");
    }

    public void withdraw(UUID accountId, BigDecimal amount) {
        Account account = accountRepository.findById(accountId).orElse(null);
        if (account == null) {
            throw new RuntimeException("Счёт не найден"); //сделать свои исключения
        }
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new RuntimeException("Счёт не активен");
        }
        if (account.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Недостаточно средств");
        }

        account.setBalance(account.getBalance().subtract(amount));
        account.setUpdatedAt(OffsetDateTime.now());
        accountRepository.save(account);
        transactionService.createTransaction(accountId, null, amount, "Снятие со счёта");
    }

    public void transfer(UUID fromAccountId, UUID toAccountId, BigDecimal amount) {
        Account fromAccount = accountRepository.findById(fromAccountId).orElse(null);
        Account toAccount = accountRepository.findById(toAccountId).orElse(null);
        if (fromAccount == null) {
            throw new RuntimeException("Счёт вывода не найден"); //TODO сделать свои исключения
        }
        if (fromAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new RuntimeException("Счёт вывода не активен");
        }
        if (toAccount == null) {
            throw new RuntimeException("Счёт перевода не найден");
        }
        if (toAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new RuntimeException("Счёт перевода не активен");
        }
        if (fromAccount.getBalance().compareTo(amount) < 0){
            throw new RuntimeException("Недостаточно средств");
        }

        toAccount.setBalance(toAccount.getBalance().add(amount));
        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
        fromAccount.setUpdatedAt(OffsetDateTime.now());
        toAccount.setUpdatedAt(OffsetDateTime.now());
        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);
        transactionService.createTransaction(fromAccountId, toAccountId, amount, "Перевод со счета");
    }

    public Account getAccount(UUID accountId) {
        return accountRepository.findById(accountId).orElse(null);
    }

    public List<Account> getAll() {
        return accountRepository.findAll();
    }
}
