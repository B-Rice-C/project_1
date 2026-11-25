package com.banking.dao;
import java.util.List;
import com.banking.model.Account;

public interface AccountDao {
    // Create Account
    Account createAccount(Account account);

    // Get Accounts
    Account getAccountById(int accountId);
    Account getAccountByNumber(String accountNumber);
    List<Account> getAccountsByCustomerId(int customerId);
    List<Account> getAllAccounts();

    // Update Account
    boolean updateAccountStatus(int accountId, String status);
    
}