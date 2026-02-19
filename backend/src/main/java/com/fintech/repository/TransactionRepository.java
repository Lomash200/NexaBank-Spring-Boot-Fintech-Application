package com.fintech.repository;

import com.fintech.model.BankAccount;
import com.fintech.model.Transaction;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByAccountOrderByCreatedAtDesc(BankAccount account);
    List<Transaction> findByAccountOrderByCreatedAtDesc(BankAccount account, Pageable pageable);
    Optional<Transaction> findByTransactionId(String transactionId);
    long countByAccount(BankAccount account);
}
