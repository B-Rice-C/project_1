package com.banking.dao.sql;

import com.bank.dao.TransactionDao;
import com.bank.model.Transaction;
import com.bank.config.ConnectionUtil;

import java.sql.*;
import java.util.List;

public class TransactionDaoImpl implements TransactionDao {

    @Override
    public boolean insertTransaction(Transaction transaction) {

        String sql = """
            INSERT INTO transactions
            (account_id, other_account_id, initiated_employee_id,
             transaction_type, amount, result_balance, transfer_id)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        // try catch, maybe make a connection util
    }

    @Override
    public Transaction selectTransaction(int id) {

        String sql = "SELECT * FROM transactions WHERE transaction_id = ?";

        // try catch, maybe make a connection util
    }

}