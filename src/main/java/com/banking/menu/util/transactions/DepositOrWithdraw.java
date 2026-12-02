package com.banking.menu.util.transactions;

import java.math.BigDecimal;
import java.util.List;

import com.banking.exception.DatabaseException;
import com.banking.menu.util.accounts.PrintAccounts;
import com.banking.menu.util.io.UserInput;
import com.banking.menu.util.io.UserOutput;
import com.banking.model.Account;
import com.banking.service.AccountService;
import com.banking.service.TransactionService;

public class DepositOrWithdraw {

    private final AccountService accountService = new AccountService();
    private final TransactionService transactionService = new TransactionService();
    private final UserInput input = new UserInput();
    private final UserOutput output = new UserOutput();

    public void createDepositOrWithdraw(int customerId, boolean isDeposit) {
        String title = isDeposit ? "Deposit" : "Withdrawal";

        output.clearScreen(title);

        try {
            Account account = selectAccount(customerId);

            if (account == null) {
                output.clearConfirm("Customer Menu");
                return;
            }

            BigDecimal amount = input.readBigDecimal("Enter amount: $");

            boolean success;

            if (isDeposit)
                success = transactionService.deposit(account.getAccountId(), amount);
            else
                success = transactionService.withdraw(account.getAccountId(), amount);

            if (success)
                System.out.println(title + " successful!");
            else
                System.out.println("Failed - Unable to complete transaction.");
        } catch (DatabaseException e) {
            System.out.println("Failed - Unable to complete transaction.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }

        output.clearConfirm("Customer Menu");
    }

    public Account selectAccount(int customerId) throws DatabaseException {
        List<Account> accounts = accountService.getAccountsByCustomerId(customerId);

        if (accounts.isEmpty()) {
            System.out.println("Failed - No accounts found.");
            return null;
        }

        PrintAccounts.printAccounts(accounts);

        String accountNumber = input.readString("\nEnter account number: ");

        for (Account account : accounts) {
            if (account.getAccountNumber().equals(accountNumber))
                return account;
        }

        System.out.println("Failed - Invalid account number.");
        return null;
    }
}