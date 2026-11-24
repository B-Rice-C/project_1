package com.banking.dao.sql;

import com.bank.dao.AccountDao;
import com.bank.model.Account;

import java.sql.*;
import java.util.List;

public class AccountDaoImpl implements AccountDao {

    @Override
    public boolean insertAccount(Account account) {

        String sql = """
            INSERT INTO accounts
            (customer_id, account_number, account_type)
            VALUES (?, ?, ?)
            """;

        // try and catch
    }

    @Override
    public Account selectAccount(int id) {

        String sql = "SELECT * FROM accounts WHERE account_id = ?";

        // try catch
    }

}