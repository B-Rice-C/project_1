package com.banking.dao;
import com.banking.model.Transaction;
import java.time.LocalDate;
import java.util.List;
public interface TransactionDao {
    // Create Transaction - for wire or trans provide both accounts
    boolean createTransaction(Transaction... transactions);

    // Getters
    List<Transaction> getTransactionsByAccountId(int accountId);
    List<Transaction> getTransactionsByDate(int accountId, LocalDate startDate, LocalDate endDate);
    List<Transaction> getTransactionsByType(int accountId, String transactionType);
}