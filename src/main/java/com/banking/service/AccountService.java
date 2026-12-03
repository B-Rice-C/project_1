package com.banking.service;

import java.math.BigDecimal;
import java.util.List;

import com.banking.dao.AccountDao;
import com.banking.dao.sql.AccountDaoImpl;
import com.banking.model.Account;
import com.banking.service.util.ValidationUtil;

public class AccountService {

    private final AccountDao accountDao;

    public AccountService() {
        this(new AccountDaoImpl());
    }

    public AccountService(AccountDao accountDao) {
        this.accountDao = accountDao;
    }
    // **************
    // Create Account
    // **************

    public Account createAccount(int customerId, String accountType) {

        ValidationUtil.validateId(customerId, "customer");
        ValidationUtil.validateRequired(accountType, "Account type");

        if (!"CHECKING".equals(accountType)
                && !"SAVINGS".equals(accountType))
            throw new IllegalArgumentException("Failed - Invalid account type.");

        BigDecimal startingBalance = BigDecimal.ZERO;

        Account account = new Account(
                0,
                customerId,
                null,
                accountType,
                startingBalance,
                "ACTIVE",
                null);

        return accountDao.createAccount(account);
    }

    // *************
    // Get Account/s
    // *************

    public Account getAccountById(int accountId) {

        ValidationUtil.validateId(accountId, "account");

        return accountDao.getAccountById(accountId);
    }

    public Account getAccountByNumber(String accountNumber) {

        ValidationUtil.validateRequired(accountNumber, "Account number");

        accountNumber = accountNumber.trim();

        if (!accountNumber.matches("[0-9]+"))
            throw new IllegalArgumentException("Failed - Account number must contain only digits.");

        return accountDao.getAccountByNumber(accountNumber);
    }

    public List<Account> getAccountsByCustomerId(int customerId) {

        ValidationUtil.validateId(customerId, "customer");

        return accountDao.getAccountsByCustomerId(customerId);
    }

    public List<Account> getAllAccounts() {
        return accountDao.getAllAccounts();
    }

    // **************
    // Update Account
    // **************

    public boolean closeAccount(int accountId) {
        Account account = getAccountById(accountId);

        if (account == null)
            throw new IllegalStateException("Failed - Account not found.");

        if ("CLOSED".equals(account.getStatus()))
            throw new IllegalStateException("Failed - Account is already closed.");

        if ("FROZEN".equals(account.getStatus()))
            throw new IllegalStateException("Failed - Account is frozen.");

        if (account.getBalance().compareTo(BigDecimal.ZERO) != 0)
            throw new IllegalStateException("Failed - Account must have a zero balance.");

        return accountDao.updateAccountStatus(accountId, "CLOSED");
    }

    public boolean freezeAccount(int accountId) {
        Account account = getAccountById(accountId);

        if (account == null)
            throw new IllegalStateException("Failed - Account not found.");

        if ("CLOSED".equals(account.getStatus()))
            throw new IllegalStateException("Failed - Account is already closed.");

        if ("FROZEN".equals(account.getStatus()))
            throw new IllegalStateException("Failed - Account is already frozen.");

        return accountDao.updateAccountStatus(accountId, "FROZEN");
    }

    public boolean unfreezeAccount(int accountId) {
        Account account = getAccountById(accountId);

        if (account == null)
            throw new IllegalStateException("Failed - Account not found.");

        if ("CLOSED".equals(account.getStatus()))
            throw new IllegalStateException("Failed - Account is already closed.");

        if ("ACTIVE".equals(account.getStatus()))
            throw new IllegalStateException("Failed - Account is already active.");

        return accountDao.updateAccountStatus(accountId, "ACTIVE");
    }
}