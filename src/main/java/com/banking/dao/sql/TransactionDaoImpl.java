package com.banking.dao.sql;

import java.util.List;

import com.banking.dao.TransactionDao;
import com.banking.model.Transaction;

public class TransactionDaoImpl implements TransactionDao {

    @Override
    public Transaction selectTransaction(int id) {
        // TODO Auto-generated method stub

        String sql = "SELECT * FROM transactions WHERE transaction_id = ?";

        // try catch, maybe make a connection util

        throw new UnsupportedOperationException("Unimplemented method 'selectTransaction'");
    }

    @Override
    public List<Transaction> selectAllTransactions() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'selectAllTransactions'");
    }

    @Override
    public boolean insertTransaction(Transaction transaction) {
        // TODO Auto-generated method stub

        String sql = """
                INSERT INTO transactions
                (account_id, other_account_id, initiated_employee_id,
                 transaction_type, amount, result_balance, transfer_id)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        // try catch, maybe make a connection util

        throw new UnsupportedOperationException("Unimplemented method 'insertTransaction'");
    }
}