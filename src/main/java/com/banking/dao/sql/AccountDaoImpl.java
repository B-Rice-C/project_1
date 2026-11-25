package com.banking.dao.sql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import com.banking.config.PostgresConnection;
import com.banking.dao.AccountDao;
import com.banking.exception.DatabaseException;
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
        try (Connection conn = PostgresConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(insertStatement)) {
            ps.setInt(1, account.getCustomerId());
            ps.setString(2, account.getAccountType());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return accountFromResultSet(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Unable to create the account.");
        }
        return null;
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
        try (Connection conn = PostgresConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(selectStatement)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return accountFromResultSet(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Unable to retrieve account by ID.");
        }
        return null;
    }

    @Override
    public Account getAccountByNumber(String accountNumber) {
        String selectStatement = """
                SELECT *
                FROM accounts
                WHERE account_number = ?
                """;
        try (Connection conn = PostgresConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(selectStatement)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return accountFromResultSet(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Unable to retrieve account by number.");
        }
        return null;
    }

    @Override
    public List<Account> getAccountsByCustomerId(int customerId) {
        List<Account> accounts = new ArrayList<>();
        String selectStatement = """
                SELECT *
                FROM accounts
                WHERE customer_id = ?
                ORDER BY account_id
                """;
        try (Connection conn = PostgresConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(selectStatement)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    accounts.add(accountFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Unable to retrieve customer accounts.");
        }
        return accounts;
    }

    @Override
    public List<Account> getAllAccounts() {
        List<Account> accounts = new ArrayList<>();
        String selectStatement = """
                SELECT *
                FROM accounts
                ORDER BY account_id
                """;
        try (Connection conn = PostgresConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(selectStatement)) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    accounts.add(accountFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Unable to retrieve all accounts.");
        }
        return accounts;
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
        try (Connection conn = PostgresConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(updateStatement)) {
            ps.setString(1, status);
            ps.setInt(2, accountId);
            ps.setString(3, status);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DatabaseException("Unable to update account status.");
        }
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