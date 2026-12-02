package com.banking.menu.util.accounts;

import com.banking.exception.DatabaseException;
import com.banking.menu.util.io.UserInput;
import com.banking.menu.util.io.UserOutput;
import com.banking.model.Account;
import com.banking.service.AccountService;

public class CloseAccount {

    private final AccountService accountService = new AccountService();
    private final UserInput input = new UserInput();
    private final AccountSelector accountSelector = new AccountSelector();
    private final UserOutput output = new UserOutput();

    public void close(int customerId) {
        output.clearScreen("Close Account");

        try {
            Account account = accountSelector.selectByCustomerId(customerId);

            if (account == null) {
                output.clearConfirm("Customer Menu");
                return;
            }

            if (!input.readBoolean("Are you sure you want to close this account? (Y/N): ")) {
                output.clearConfirm("Customer Menu");
                return;
            }

            if (accountService.closeAccount(account.getAccountId())) {
                System.out.println("Account successfully closed!");
            } else {
                System.out.println("Failed - Unable to close account.");
            }
        } catch (DatabaseException e) {
            System.out.println("Failed - Unable to close account.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }

        output.clearConfirm("Customer Menu");
    }
}