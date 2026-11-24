package com.banking.dao.sql;

import java.util.List;

import com.banking.dao.AccountDao;
import com.banking.model.Account;

public class AccountDaoImpl implements AccountDao {

    @Override
    public Account selectAccount(int id) {
        // TODO Auto-generated method stub

        String sql = "SELECT * FROM accounts WHERE account_id = ?";

        // try catch

        throw new UnsupportedOperationException("Unimplemented method 'selectAccount'");
    }

    @Override
    public List<Account> selectAllAccounts() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'selectAllAccounts'");
    }

    @Override
    public boolean insertAccount(Account account) {
        // TODO Auto-generated method stub

        String sql = """
                INSERT INTO accounts
                (customer_id, account_number, account_type)
                VALUES (?, ?, ?)
                """;
        // try and catch
        throw new UnsupportedOperationException("Unimplemented method 'insertAccount'");
    }

    @Override
    public boolean updateAccount(Account account) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'updateAccount'");
    }

}