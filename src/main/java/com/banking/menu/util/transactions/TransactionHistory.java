package com.banking.menu.util.transactions;

import java.time.LocalDate;
import java.util.List;

import com.banking.exception.DatabaseException;
import com.banking.menu.util.accounts.AccountSelector;
import com.banking.menu.util.io.UserInput;
import com.banking.menu.util.io.UserOutput;
import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.service.TransactionService;

public class TransactionHistory {

    private final TransactionService transactionService = new TransactionService();
    private final AccountSelector accountSelector = new AccountSelector();
    private final UserInput input = new UserInput();
    private final UserOutput output = new UserOutput();

    // ********************
    // Transaction History
    // ********************

    public void view(int customerId) {

        output.clearScreen("Transaction History");

        try {
            Account account = accountSelector.selectByCustomerId(customerId);

            if (account == null) {
                output.clearConfirm("Customer Menu");
                return;
            }

            output.clearScreen("Transaction History");

            System.out.println("""
                    1. View All Transactions
                    2. Filter by Transaction Type
                    3. Filter by Date Range
                    4. Return to Customer Menu
                    """);

            List<Transaction> transactions = switch (input.readMenu(4)) {
                case 1 -> transactionService.getTransactionsByAccountId(account.getAccountId());
                case 2 -> transactionsByType(account.getAccountId());
                case 3 -> transactionsByDate(account.getAccountId());
                default -> null;
            };

            if (transactions == null)
                return;

            output.clearScreen("Transaction History");

            if (transactions.isEmpty())
                System.out.println("No transactions found.");
            else
                PrintTransactions.printTransactions(transactions);

        } catch (DatabaseException e) {
            System.out.println("Failed - Unable to retrieve transactions.");

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }

        output.clearConfirm("Customer Menu");
    }

    // ********************
    // Transactions by Type
    // ********************

    private List<Transaction> transactionsByType(int accountId) {

        output.clearScreen("Transaction Type");

        System.out.println("""
                1. Deposit
                2. Withdrawal
                3. Transfer In
                4. Transfer Out
                5. Wire In
                6. Wire Out
                7. Cancel
                """);

    String transactionType = switch (input.readMenu(7)) {
        case 1 -> "DEPOSIT";
        case 2 -> "WITHDRAWAL";
        case 3 -> "TRANSFER_IN";
        case 4 -> "TRANSFER_OUT";
        case 5 -> "WIRE_IN";
        case 6 -> "WIRE_OUT";
        default -> null;
    };

    if (transactionType == null)
        return null;

    return transactionService.getTransactionsByType(accountId, transactionType);
}
    // ********************
    // Transactions by Date
    // ********************

    private List<Transaction> transactionsByDate(int accountId) {

        output.clearScreen("Transaction Date Range");

        LocalDate startDate = input.readDate("Enter start date (YYYY-MM-DD): ");
        LocalDate endDate = input.readDate("Enter end date (YYYY-MM-DD): ");

        return transactionService.getTransactionsByDate(
                accountId, startDate, endDate);
    }
}