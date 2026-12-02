package com.banking.menu.util.transactions;

import java.util.List;
import java.time.format.DateTimeFormatter;

import com.banking.model.Transaction;

public final class PrintTransactions {

    private static final String separator = "=".repeat(59);

    private static final DateTimeFormatter dateFormat =
            DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm");

    private PrintTransactions() {
    }

    public static void printTransaction(Transaction transaction) {
        printHeader();
        printBody(transaction);
        System.out.println(separator);
    }

    public static void printTransactions(List<Transaction> transactions) {
        printHeader();
        for (Transaction transaction : transactions)
            printBody(transaction);
        System.out.println(separator);
    }

    private static void printHeader() {
        System.out.printf("%-17s %-15s %12s %12s%n",
                "Date", "Type", "Amount", "Balance");
        System.out.println(separator);
    }

    private static void printBody(Transaction transaction) {
        System.out.printf("%-17s %-15s %12.2f %12.2f%n",
                transaction.getCreatedAt().format(dateFormat),
                transaction.getTransactionType(),
                transaction.getAmount(),
                transaction.getResultBalance());
    }
}