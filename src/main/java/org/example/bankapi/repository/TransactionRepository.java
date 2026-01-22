package org.example.bankapi.repository;

import org.example.bankapi.model.entities.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    List<Transaction> findByDebitAccountIdOrCreditAccountId(UUID debitAccountId, UUID creditAccountId);
}
