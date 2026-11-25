package com.banking.dao.sql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import com.banking.config.PostgresConnection;
import com.banking.dao.TransactionDao;
import com.banking.exception.DatabaseException;
import com.banking.model.Transaction;

public class TransactionDaoImpl implements TransactionDao {

    // ********************
    // Create Transaction/s
    // ********************

    @Override
    public boolean createTransaction(Transaction... transactions) {
        if (transactions == null || transactions.length == 0) {
            return false;
        }
        String updateStatement = """
                UPDATE accounts
                SET balance = ?
                WHERE account_id = ?
                    AND status = 'ACTIVE'
                """;
        String insertStatement = """
                INSERT INTO transactions (
                    account_id,
                    other_account_id,
                    initiated_employee_id,
                    transaction_type,
                    amount,
                    result_balance,
                    transfer_id,
                )
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = PostgresConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement updatePs = conn.prepareStatement(updateStatement);
                    PreparedStatement insertPs = conn.prepareStatement(insertStatement)) {
                for (Transaction trans : transactions) {
                    updatePs.setBigDecimal(1, trans.getResultBalance());
                    updatePs.setInt(2, trans.getAccountId());
                    if (updatePs.executeUpdate() != 1) {
                        conn.rollback();
                        return false;
                    }
                    insertPs.setInt(1, trans.getAccountId());
                    insertPs.setObject(2, trans.getOtherAccountId(), Types.INTEGER);
                    insertPs.setObject(3, trans.getInitiatedEmployeeId(), Types.INTEGER);
                    insertPs.setString(4, trans.getTransactionType());
                    insertPs.setBigDecimal(5, trans.getAmount());
                    insertPs.setBigDecimal(6, trans.getResultBalance());
                    insertPs.setObject(7, trans.getTransferId(), Types.INTEGER);
                    if (insertPs.executeUpdate() != 1) {
                        conn.rollback();
                        return false;
                    }
                }
                conn.commit();
                return true;
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Unable to complete the transaction.");
        }
    }

    // *****************
    // Get Transaction/s
    // *****************

    @Override
    public List<Transaction> getTransactionsByAccountId(int accountId) {
        List<Transaction> transactions = new ArrayList<>();
        String selectStatement = """
                SELECT *
                FROM transactions
                WHERE account_id = ?
                ORDER BY created_at DESC
                """;
        try (Connection conn = PostgresConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(selectStatement)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    transactions.add(transactionFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Unable to retrieve transactions by account ID.", e);
        }
        return transactions;
    }

    @Override
    public List<Transaction> getTransactionsByDate(int accountId, LocalDate startDate, LocalDate endDate) {
        List<Transaction> transactions = new ArrayList<>();
        String selectStatement = """
                SELECT *
                FROM transactions
                WHERE account_id = ?
                    AND created_at >= ?
                    AND created_at < ?
                ORDER BY created_at DESC
                """;
        try (Connection conn = PostgresConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(selectStatement)) {
            ps.setInt(1, accountId);
            ps.setObject(2, startDate);
            ps.setObject(3, endDate.plusDays(1));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    transactions.add(transactionFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Unable to retrieve transactions by date.");
        }
        return transactions;
    }

    @Override
    public List<Transaction> getTransactionsByType(
            int accountId, String transactionType) {
        List<Transaction> transactions = new ArrayList<>();
        String selectStatement = """
                SELECT *
                FROM transactions
                WHERE account_id = ?
                    AND transaction_type = ?
                ORDER BY created_at DESC
                """;
        try (Connection conn = PostgresConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(selectStatement)) {
            ps.setInt(1, accountId);
            ps.setString(2, transactionType);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    transactions.add(transactionFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Unable to retrieve transactions by type.");
        }
        return transactions;
    }

    private Transaction transactionFromResultSet(ResultSet rs) throws SQLException {

        return new Transaction(
                rs.getInt("transaction_id"),
                rs.getInt("account_id"),
                rs.getObject("other_account_id", Integer.class),
                rs.getObject("initiated_employee_id", Integer.class),
                rs.getString("transaction_type"),
                rs.getBigDecimal("amount"),
                rs.getBigDecimal("result_balance"),
                rs.getObject("transfer_id", Integer.class),
                rs.getObject("created_at", OffsetDateTime.class));
    }
}
