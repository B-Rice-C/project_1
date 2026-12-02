package com.banking.menu.util.transactions;

import java.math.BigDecimal;

import com.banking.exception.DatabaseException;
import com.banking.menu.util.accounts.AccountSelector;
import com.banking.menu.util.io.UserInput;
import com.banking.menu.util.io.UserOutput;
import com.banking.model.Account;
import com.banking.service.AccountService;
import com.banking.service.TransactionService;

public class Transfer {

    private final AccountService accountService = new AccountService();
    private final TransactionService transactionService = new TransactionService();
    private final AccountSelector accountSelector = new AccountSelector();
    private final UserInput input = new UserInput();
    private final UserOutput output = new UserOutput();

    public void createTransfer(int customerId) {

        output.clearScreen("Transfer");

        try {
            System.out.println("Select the account to transfer from.");

            Account fromAccount = accountSelector.selectByCustomerId(customerId);

            if (fromAccount == null) {
                output.clearConfirm("Customer Menu");
                return;
            }

            String accountNumber = input.readString("\nEnter receiving account number: ");

            Account toAccount = accountService.getAccountByNumber(accountNumber);

            if (toAccount == null) {
                System.out.println("Failed - Account not found.");
                output.clearConfirm("Customer Menu");
                return;
            }

            BigDecimal amount = input.readBigDecimal("Enter amount: $");

            if (!input.readBoolean("Would you like to confirm this transfer?"))
                return;

            boolean success = transactionService.transfer(
                    fromAccount.getAccountId(),
                    toAccount.getAccountId(),
                    amount);

            if (success)
                System.out.println("Transfer successful!");
            else
                System.out.println("Failed - Unable to complete transfer.");

        } catch (DatabaseException e) {
            System.out.println("Failed - Unable to complete transfer.");

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }

        output.clearConfirm("Customer Menu");
    }
}