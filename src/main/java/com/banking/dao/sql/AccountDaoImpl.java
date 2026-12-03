package com.banking.dao.sql;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;

import com.banking.dao.AccountDao;
import com.banking.dao.util.JdbcUtil;
import com.banking.model.Account;

public class AccountDaoImpl implements AccountDao {

    // ********************
    // Create Account
    // ********************

    @Override
    public Account createAccount(Account account) {
        String insertStatement = """
                INSERT INTO accounts (
                    customer_id,
                    account_type
                )
                VALUES (?, ?)
                RETURNING *
                """;
        return JdbcUtil.queryOne(
                insertStatement,
                "Unable to create the account.",
                ps -> {
                    ps.setInt(1, account.getCustomerId());
                    ps.setString(2, account.getAccountType());
                },
                rs -> accountFromResultSet(rs));
    }

    // ********************
    // Get Account/s
    // ********************

    @Override
    public Account getAccountById(int accountId) {
        String selectStatement = """
                SELECT *
                FROM accounts
                WHERE account_id = ?
                """;
        return JdbcUtil.queryOne(
                selectStatement,
                "Unable to retrieve account by ID.",
                ps -> ps.setInt(1, accountId),
                rs -> accountFromResultSet(rs));
    }

    @Override
    public Account getAccountByNumber(String accountNumber) {
        String selectStatement = """
                SELECT *
                FROM accounts
                WHERE account_number = ?
                """;
        return JdbcUtil.queryOne(
                selectStatement,
                "Unable to retrieve account by number.",
                ps -> ps.setString(1, accountNumber),
                rs -> accountFromResultSet(rs));
    }

    @Override
    public List<Account> getAccountsByCustomerId(int customerId) {
        String selectStatement = """
                SELECT *
                FROM accounts
                WHERE customer_id = ?
                ORDER BY account_id
                """;
        return JdbcUtil.queryList(
                selectStatement,
                "Unable to retrieve customer accounts.",
                ps -> ps.setInt(1, customerId),
                rs -> accountFromResultSet(rs));
    }

    @Override
    public List<Account> getAllAccounts() {
        String selectStatement = """
                SELECT *
                FROM accounts
                ORDER BY account_id
                """;
        return JdbcUtil.queryList(
                selectStatement,
                "Unable to retrieve all accounts.",
                ps -> {},
                rs -> accountFromResultSet(rs));
    }

    // ********************
    // Update Account
    // ********************

    @Override
    public boolean updateAccountStatus(int accountId, String status) {
        String updateStatement = """
                UPDATE accounts
                SET status = ?
                WHERE account_id = ?
                    AND status <> 'CLOSED'
                    AND (? <> 'CLOSED' OR balance = 0)
                """;
        return JdbcUtil.update(
                updateStatement,
                "Unable to update account status.",
                ps -> {
                    ps.setString(1, status);
                    ps.setInt(2, accountId);
                    ps.setString(3, status);
                });
    }

    // ********************
    // Shared
    // ********************

    private Account accountFromResultSet(ResultSet rs) throws SQLException {

        return new Account(
                rs.getInt("account_id"),
                rs.getInt("customer_id"),
                rs.getString("account_number"),
                rs.getString("account_type"),
                rs.getBigDecimal("balance"),
                rs.getString("status"),
                rs.getObject("created_at", OffsetDateTime.class));
    }
}