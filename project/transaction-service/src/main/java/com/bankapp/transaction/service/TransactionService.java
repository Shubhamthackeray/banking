package com.bankapp.transaction.service;

import com.bankapp.transaction.entity.Transaction;
import com.bankapp.transaction.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public List<Transaction> getTransactionsByAccountId(String accountId) {
        return transactionRepository.findByAccountIdOrderByCreatedAtDesc(accountId);
    }

    public List<Transaction> getTransactionsBySagaId(String sagaId) {
        return transactionRepository.findBySagaId(sagaId);
    }

    public Optional<Transaction> getTransactionById(String id) {
        return transactionRepository.findById(id);
    }

    @Transactional
    public Transaction createTransaction(String sagaId, String accountId, 
                                       String transactionType, java.math.BigDecimal amount, 
                                       String description) {
        Transaction transaction = new Transaction(sagaId, accountId, transactionType, amount, description);
        return transactionRepository.save(transaction);
    }

    @Transactional
    public Transaction updateTransactionStatus(String transactionId, Transaction.TransactionStatus status) {
        Optional<Transaction> transactionOpt = transactionRepository.findById(transactionId);
        if (transactionOpt.isPresent()) {
            Transaction transaction = transactionOpt.get();
            transaction.setStatus(status);
            return transactionRepository.save(transaction);
        }
        throw new RuntimeException("Transaction not found: " + transactionId);
    }

    @Transactional
    public void markTransactionCompleted(String sagaId, String accountId, boolean successful) {
        List<Transaction> transactions = transactionRepository.findBySagaId(sagaId);
        transactions.stream()
                   .filter(t -> t.getAccountId().equals(accountId))
                   .forEach(t -> {
                       t.setStatus(successful ? Transaction.TransactionStatus.COMPLETED : 
                                              Transaction.TransactionStatus.FAILED);
                       transactionRepository.save(t);
                   });
    }
}