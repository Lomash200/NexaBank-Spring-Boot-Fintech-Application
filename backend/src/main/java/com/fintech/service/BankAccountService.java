package com.fintech.service;

import com.fintech.model.*;
import com.fintech.repository.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;

@Service
public class BankAccountService {
    private final BankAccountRepository bankAccountRepository;
    private final TransactionRepository transactionRepository;

    public BankAccountService(BankAccountRepository bankAccountRepository,
                               TransactionRepository transactionRepository) {
        this.bankAccountRepository = bankAccountRepository;
        this.transactionRepository = transactionRepository;
    }

    public BankAccount createAccount(User user, BankAccount.AccountType type) {
        BankAccount account = new BankAccount();
        account.setAccountNumber(generateAccountNumber());
        account.setAccountType(type);
        account.setUser(user);
        account.setBalance(BigDecimal.ZERO);
        return bankAccountRepository.save(account);
    }

    public List<BankAccount> getUserAccounts(User user) {
        return bankAccountRepository.findByUser(user);
    }

    public Optional<BankAccount> findByAccountNumber(String accNum) {
        return bankAccountRepository.findByAccountNumber(accNum);
    }

    public Optional<BankAccount> findById(Long id) {
        return bankAccountRepository.findById(id);
    }

    @Transactional
    public Transaction deposit(BankAccount account, BigDecimal amount, String description) {
        account.setBalance(account.getBalance().add(amount));
        bankAccountRepository.save(account);

        Transaction tx = new Transaction();
        tx.setTransactionId(generateTxId());
        tx.setType(Transaction.TransactionType.DEPOSIT);
        tx.setAmount(amount);
        tx.setBalanceAfter(account.getBalance());
        tx.setDescription(description != null ? description : "Deposit");
        tx.setAccount(account);
        return transactionRepository.save(tx);
    }

    @Transactional
    public Transaction transfer(BankAccount from, String toAccountNumber, BigDecimal amount, String description) {
        BankAccount to = bankAccountRepository.findByAccountNumber(toAccountNumber)
                .orElseThrow(() -> new RuntimeException("Destination account not found"));

        if (from.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));
        bankAccountRepository.save(from);
        bankAccountRepository.save(to);

        // Debit transaction for sender
        Transaction debitTx = new Transaction();
        debitTx.setTransactionId(generateTxId());
        debitTx.setType(Transaction.TransactionType.TRANSFER);
        debitTx.setAmount(amount.negate());
        debitTx.setBalanceAfter(from.getBalance());
        debitTx.setDescription(description != null ? description : "Transfer to " + toAccountNumber);
        debitTx.setReceiverAccountNumber(toAccountNumber);
        debitTx.setReceiverName(to.getUser().getFullName());
        debitTx.setAccount(from);
        transactionRepository.save(debitTx);

        // Credit transaction for receiver
        Transaction creditTx = new Transaction();
        creditTx.setTransactionId(generateTxId());
        creditTx.setType(Transaction.TransactionType.CREDIT);
        creditTx.setAmount(amount);
        creditTx.setBalanceAfter(to.getBalance());
        creditTx.setDescription("Transfer from " + from.getAccountNumber());
        creditTx.setReceiverAccountNumber(from.getAccountNumber());
        creditTx.setReceiverName(from.getUser().getFullName());
        creditTx.setAccount(to);
        transactionRepository.save(creditTx);

        return debitTx;
    }

    public List<Transaction> getRecentTransactions(BankAccount account, int limit) {
        return transactionRepository.findByAccountOrderByCreatedAtDesc(account, PageRequest.of(0, limit));
    }

    public List<Transaction> getAllTransactions(BankAccount account) {
        return transactionRepository.findByAccountOrderByCreatedAtDesc(account);
    }

    private String generateAccountNumber() {
        String num;
        do { num = "ACC" + (100000000L + (long)(Math.random() * 900000000L)); }
        while (bankAccountRepository.existsByAccountNumber(num));
        return num;
    }

    private String generateTxId() {
        return "TXN" + System.currentTimeMillis() + (int)(Math.random() * 1000);
    }
}
