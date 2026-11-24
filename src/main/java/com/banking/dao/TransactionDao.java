package com.banking.dao;

import com.banking.model.Transaction;
import java.util.List;

public interface TransactionDao {
    Transaction selectTransaction(int id);
    List<Transaction> selectAllTransactions();
    boolean insertTransaction(Transaction transaction);
    
}