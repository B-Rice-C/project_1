package com.banking.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.banking.dao.AccountDao;
import com.banking.dao.TransactionDao;
import com.banking.dao.sql.AccountDaoImpl;
import com.banking.dao.sql.TransactionDaoImpl;
import com.banking.model.Account;
import com.banking.model.Transaction;

public class TransactionService {
    private final AccountDao accountDao;
    private final TransactionDao transactionDao;

    public TransactionService() {
        this(new AccountDaoImpl(), new TransactionDaoImpl());
    }

    public TransactionService(AccountDao accountDao,
            TransactionDao transactionDao) {
        this.accountDao = accountDao;
        this.transactionDao = transactionDao;
    }

    // ********************
    // Create Transaction/s
    // ********************

    public boolean deposit(int accountId, BigDecimal amount) {

        validateAmount(amount);
        Account account = validateActiveAccount(accountId);

        BigDecimal resultBalance = account.getBalance().add(amount);

        Transaction trans = new Transaction(
                accountId,
                "DEPOSIT",
                amount,
                resultBalance);

        return transactionDao.createTransaction(trans);
    }

    public boolean withdraw(int accountId, BigDecimal amount) {

        validateAmount(amount);
        Account account = validateActiveAccount(accountId);

        if (account.getBalance().compareTo(amount) < 0)
            throw new IllegalStateException("Failed - Insufficient funds.");

        BigDecimal resultBalance = account.getBalance().subtract(amount);

        Transaction trans = new Transaction(
                accountId,
                "WITHDRAWAL",
                amount,
                resultBalance);

        return transactionDao.createTransaction(trans);
    }

    public boolean transfer(int fromAccountId, int toAccountId,
            BigDecimal amount) {

        return transferFunds(fromAccountId, toAccountId,
                amount, null, "TRANSFER");
    }

    public boolean wireTransfer(int fromAccountId, int toAccountId,
            BigDecimal amount, int employeeId) {

        if (employeeId <= 0)
            throw new IllegalArgumentException("Failed - Invalid employee ID.");

        return transferFunds(fromAccountId, toAccountId,
                amount, employeeId, "WIRE");
    }

    // ********************
    // Get Transaction/s
    // ********************

    public List<Transaction> getTransactionsByAccountId(int accountId) {

        if (accountId <= 0)
            throw new IllegalArgumentException("Failed - Invalid account ID.");

        return transactionDao.getTransactionsByAccountId(accountId);
    }

    public List<Transaction> getTransactionsByDate(
            int accountId, LocalDate startDate, LocalDate endDate) {

        if (accountId <= 0)
            throw new IllegalArgumentException("Failed - Invalid account ID.");

        if (startDate == null)
            throw new IllegalArgumentException("Failed - Start date is required.");

        if (endDate == null)
            throw new IllegalArgumentException("Failed - End date is required.");

        if (startDate.isAfter(endDate))
            throw new IllegalArgumentException("Failed - Start date cannot be after end date.");

        return transactionDao.getTransactionsByDate(
                accountId, startDate, endDate);
    }

    public List<Transaction> getTransactionsByType(
            int accountId, String transactionType) {

        if (accountId <= 0)
            throw new IllegalArgumentException("Failed - Invalid account ID.");

        if (transactionType == null || transactionType.isBlank())
            throw new IllegalArgumentException("Failed - Transaction type is required.");

        transactionType = transactionType.trim();

        if (!"DEPOSIT".equals(transactionType)
                && !"WITHDRAWAL".equals(transactionType)
                && !"TRANSFER_OUT".equals(transactionType)
                && !"TRANSFER_IN".equals(transactionType)
                && !"WIRE_OUT".equals(transactionType)
                && !"WIRE_IN".equals(transactionType))
            throw new IllegalArgumentException("Failed - Invalid transaction type.");

        return transactionDao.getTransactionsByType(
                accountId, transactionType);
    }

    // ********************
    // Shared
    // ********************

    private void validateAmount(BigDecimal amount) {

        if (amount == null)
            throw new IllegalArgumentException("Failed - Amount is required.");

        if (amount.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Failed - Amount must be greater than zero.");

        if (amount.stripTrailingZeros().scale() > 2)
            throw new IllegalArgumentException("Failed - Amount cannot exceed two decimal places.");
    }

    private Account validateActiveAccount(int accountId) {

        if (accountId <= 0)
            throw new IllegalArgumentException("Failed - Invalid account ID.");

        Account account = accountDao.getAccountById(accountId);

        if (account == null)
            throw new IllegalStateException("Failed - Account not found.");

        if ("CLOSED".equals(account.getStatus()))
            throw new IllegalStateException("Failed - Account is closed.");

        if ("FROZEN".equals(account.getStatus()))
            throw new IllegalStateException("Failed - Account is frozen.");

        return account;
    }

    private boolean transferFunds(int fromAccountId, int toAccountId,
            BigDecimal amount, Integer employeeId, String transactionType) {

        validateAmount(amount);

        if (fromAccountId == toAccountId)
            throw new IllegalArgumentException("Failed - Cannot transfer to the same account.");

        Account fromAccount = validateActiveAccount(fromAccountId);
        Account toAccount = validateActiveAccount(toAccountId);

        if (fromAccount.getBalance().compareTo(amount) < 0)
            throw new IllegalStateException("Failed - Insufficient funds.");

        BigDecimal fromResultBalance = fromAccount.getBalance().subtract(amount);
        BigDecimal toResultBalance = toAccount.getBalance().add(amount);

        String transferId = UUID.randomUUID().toString();

        Transaction fromTrans = new Transaction(
                fromAccountId,
                toAccountId,
                employeeId,
                transactionType + "_OUT",
                amount,
                fromResultBalance,
                transferId);

        Transaction toTrans = new Transaction(
                toAccountId,
                fromAccountId,
                employeeId,
                transactionType + "_IN",
                amount,
                toResultBalance,
                transferId);

        return transactionDao.createTransaction(fromTrans, toTrans);
    }
}