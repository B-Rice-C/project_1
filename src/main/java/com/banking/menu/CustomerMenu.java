package com.banking.menu;

import java.util.List;

import com.banking.exception.DatabaseException;
import com.banking.menu.util.Auth;
import com.banking.menu.util.PrintAccounts;
import com.banking.menu.util.UserInput;
import com.banking.menu.util.UserOutput;
import com.banking.model.Account;
import com.banking.service.AccountService;

public class CustomerMenu {

    private final UserInput input = new UserInput();
    private final UserOutput output = new UserOutput();
    private final Auth auth = new Auth();
    private final AccountService accountService = new AccountService();

    // ********************
    // Customer Menu
    // ********************

    public void startCustomerMenu() {

        int customerId = login();

        if (customerId == -1)
            return;

        runningLoop(customerId);
        output.clearScreen("Main Menu");
    }

    // ********************
    // Login
    // ********************

    private int login() {

        try {
            int customerId = auth.login("CUSTOMER");

            if (customerId == -1)
                System.out.println("Failed - Invalid username or password.");
            else
                return customerId;

        } catch (DatabaseException e) {
            System.out.println("Failed - Unable to connect to the database.");

        } catch (IllegalArgumentException e) {
            System.out.println("Failed - Invalid login information.");
        }

        output.clearConfirm("Main Menu");
        return -1;
    }

    // ********************
    // Main Loop
    // ********************

    private void runningLoop(int customerId) {
        boolean running = true;

        while (running) {

            output.clearScreen("Customer Menu");

            System.out.println("""
                    1. View My Accounts
                    2. Open Account
                    3. Close Account
                    4. Deposit
                    5. Withdraw
                    6. Transfer
                    7. Transaction History
                    8. View Profile
                    9. Update Profile
                    10. Logout
                    """);

            switch (input.readMenu(10)) {
                case 1:
                    viewAccounts(customerId);
                    break;
                case 2:
                    openAccount(customerId);
                    break;
                case 3:
                    closeAccount(customerId);
                    break;
                case 4:
                    // Deposit
                    break;
                case 5:
                    // Withdraw
                    break;
                case 6:
                    // Transfer
                    break;
                case 7:
                    // Transaction History
                    break;
                case 8:
                    // View Profile
                    break;
                case 9:
                    // Update Profile
                    break;
                case 10:
                    running = false;
                    break;
            }
        }
    }

    // ********************
    // View Accounts
    // ********************

    private void viewAccounts(int customerId) {

        output.clearScreen("View Accounts");

        try {
            printCustomerAccounts(customerId);

        } catch (DatabaseException e) {
            System.out.println("Failed - Unable to retrieve accounts.");

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        output.clearConfirm("Customer Menu");
    }

    // ********************
    // Open Account
    // ********************

    private void openAccount(int customerId) {

        output.clearScreen("Open Account");

        System.out.println("""
                1. Checking Account
                2. Savings Account
                3. Return to Customer Menu
                """);

        String accountType;

        switch (input.readMenu(3)) {
            case 1:
                accountType = "CHECKING";
                break;
            case 2:
                accountType = "SAVINGS";
                break;
            default:
                return;
        }

        try {
            Account account = accountService.createAccount(customerId, accountType);

            if (account == null)
                System.out.println("Failed - Unable to open account.");
            else {
                System.out.println("Account successfully opened!");
                PrintAccounts.printAccount(account);
            }

        } catch (DatabaseException e) {
            System.out.println("Failed - Unable to open account.");

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        output.clearConfirm("Customer Menu");
    }

    // ********************
    // Close Account
    // ********************

    private void closeAccount(int customerId) {

        output.clearScreen("Close Account");

        try {
            Account account = selectAccount(customerId);

            if (account == null) {
                output.clearConfirm("Customer Menu");
                return;
            }

            if (!input.readBoolean("Are you sure you want to close this account? (Y/N): "))
                return;

            if (accountService.closeAccount(account.getAccountId()))
                System.out.println("Account successfully closed!");
            else
                System.out.println("Failed - Unable to close account.");

        } catch (DatabaseException e) {
            System.out.println("Failed - Unable to close account.");

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }

        output.clearConfirm("Customer Menu");
    }

    // ********************
    // Shared Methods
    // ********************

    private List<Account> printCustomerAccounts(int customerId) {

        List<Account> accounts = accountService.getAccountsByCustomerId(customerId);

        if (accounts.isEmpty())
            System.out.println("No accounts found.");
        else
            PrintAccounts.printAccounts(accounts);

        return accounts;
    }

    private Account selectAccount(int customerId) {

        List<Account> accounts = printCustomerAccounts(customerId);

        if (accounts.isEmpty())
            return null;

        String accountNumber = input.readString("\nEnter account number: ");

        for (Account account : accounts) {
            if (account.getAccountNumber().equals(accountNumber))
                return account;
        }

        System.out.println("Failed - Invalid account number.");
        return null;
    }
}