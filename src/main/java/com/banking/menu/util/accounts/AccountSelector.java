package com.banking.menu.util.accounts;

import java.util.List;

import com.banking.exception.DatabaseException;
import com.banking.menu.util.io.UserInput;
import com.banking.model.Account;
import com.banking.service.AccountService;

public class AccountSelector {

    private final AccountService accountService = new AccountService();
    private final UserInput input = new UserInput();

    public List<Account> printCustomerAccounts(int customerId) throws DatabaseException {
        List<Account> accounts = accountService.getAccountsByCustomerId(customerId);

        if (accounts.isEmpty()) {
            System.out.println("Failed - No accounts found.");
        } else {
            PrintAccounts.printAccounts(accounts);
        }

        return accounts;
    }

    public Account selectByCustomerId(int customerId) throws DatabaseException {
        List<Account> accounts = printCustomerAccounts(customerId);

        if (accounts.isEmpty())
            return null;
        String accountNumber = input.readString("\nEnter account number: ");

        for (Account account : accounts) {
            if (account.getAccountNumber().equals(accountNumber)) {
                return account;
            }
        }
        System.out.println("Failed - Invalid account number.");
        return null;
    }
}