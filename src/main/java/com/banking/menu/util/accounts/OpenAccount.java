package com.banking.menu.util.accounts;

import com.banking.exception.DatabaseException;
import com.banking.menu.util.io.UserInput;
import com.banking.menu.util.io.UserOutput;
import com.banking.model.Account;
import com.banking.service.AccountService;

public class OpenAccount {

    private final AccountService accountService = new AccountService();
    private final UserInput input = new UserInput();
    private final UserOutput output = new UserOutput();

    public void open(int customerId) {
        output.clearScreen("Open Account");

        System.out.println("""
                1. Checking Account
                2. Savings Account
                3. Return to Customer Menu
                """);

        String accountType;

        switch (input.readMenu(3)) {
            case 1 -> accountType = "CHECKING";
            case 2 -> accountType = "SAVINGS";
            default -> {
                output.clearConfirm("Customer Menu");
                return;
            }
        }

        try {
            Account account = accountService.createAccount(customerId, accountType);

            if (account == null) {
                System.out.println("Failed - Unable to open account.");
            } else {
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
}