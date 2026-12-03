package com.banking.dao.sql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

import com.banking.config.PostgresConnection;
import com.banking.dao.TransactionDao;
import com.banking.dao.util.JdbcUtil;
import com.banking.exception.DatabaseException;
import com.banking.model.Transaction;

public class TransactionDaoImpl implements TransactionDao {

    // ********************
    // Create Transaction/s
    // ********************

    // In - transaction or transactions
    // create transaction/s 
    // updates the account balances
    // returns true if all succeed
    // rolls back if failed

    // pass one transaction for withdraw or deposit 
    // pass two for transfer or wire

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
                    transfer_id
                )
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = PostgresConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement updatePs = conn.prepareStatement(updateStatement);
                PreparedStatement insertPs = conn.prepareStatement(insertStatement)) {

                // Update the balance and record each transaction.
                for (Transaction trans : transactions) {
                    if (!updateBalance(updatePs, trans) ||
                        !insertTransaction(insertPs, trans)) {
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
            throw new DatabaseException("Unable to complete the transaction.", e);
        }
    }

    // ********************
    // Get Transaction/s
    // ********************

    @Override
    public List<Transaction> getTransactionsByAccountId(int accountId) {
        String selectStatement = """
                SELECT *
                FROM transactions
                WHERE account_id = ?
                ORDER BY created_at DESC
                """;

        return JdbcUtil.queryList(
                selectStatement,
                "Unable to retrieve transactions by account ID.",
                ps -> ps.setInt(1, accountId),
                rs -> transactionFromResultSet(rs));
    }

    @Override
    public List<Transaction> getTransactionsByDate(
            int accountId, LocalDate startDate, LocalDate endDate) {

        String selectStatement = """
                SELECT *
                FROM transactions
                WHERE account_id = ?
                    AND created_at >= ?
                    AND created_at < ?
                ORDER BY created_at DESC
                """;

        return JdbcUtil.queryList(
                selectStatement,
                "Unable to retrieve transactions by date.",
                ps -> {
                    ps.setInt(1, accountId);
                    ps.setObject(2, startDate);
                    ps.setObject(3, endDate.plusDays(1));
                },
                rs -> transactionFromResultSet(rs));
    }

    @Override
    public List<Transaction> getTransactionsByType(
            int accountId, String transactionType) {

        String selectStatement = """
                SELECT *
                FROM transactions
                WHERE account_id = ?
                    AND transaction_type = ?
                ORDER BY created_at DESC
                """;

        return JdbcUtil.queryList(
                selectStatement,
                "Unable to retrieve transactions by type.",
                ps -> {
                    ps.setInt(1, accountId);
                    ps.setString(2, transactionType);
                },
                rs -> transactionFromResultSet(rs));
    }

    // ********************
    // Shared
    // ********************

    // In - prepared statement and transaction.
    // updates the account balance
    // returns true if successful
    private boolean updateBalance(PreparedStatement ps, Transaction trans)
            throws SQLException {

        ps.setBigDecimal(1, trans.getResultBalance());
        ps.setInt(2, trans.getAccountId());

        return ps.executeUpdate() == 1;
    }

    // In - a prepared statement and transaction
    // inserts the transaction
    // returns true if successful
    private boolean insertTransaction(PreparedStatement ps, Transaction trans)
            throws SQLException {

        ps.setInt(1, trans.getAccountId());
        ps.setObject(2, trans.getOtherAccountId(), Types.INTEGER);
        ps.setObject(3, trans.getInitiatedEmployeeId(), Types.INTEGER);
        ps.setString(4, trans.getTransactionType());
        ps.setBigDecimal(5, trans.getAmount());
        ps.setBigDecimal(6, trans.getResultBalance());
        ps.setObject(7, trans.getTransferId());

        return ps.executeUpdate() == 1;
    }

    // Converts a database row into a Transaction
    private Transaction transactionFromResultSet(ResultSet rs)
            throws SQLException {

        return new Transaction(
                rs.getInt("transaction_id"),
                rs.getInt("account_id"),
                rs.getObject("other_account_id", Integer.class),
                rs.getObject("initiated_employee_id", Integer.class),
                rs.getString("transaction_type"),
                rs.getBigDecimal("amount"),
                rs.getBigDecimal("result_balance"),
                rs.getString("transfer_id"),
                rs.getObject("created_at", OffsetDateTime.class));
    }
}