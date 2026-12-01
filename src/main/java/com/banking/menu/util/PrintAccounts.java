package com.banking.menu.util;

import java.util.List;

import com.banking.model.Account;

public final class PrintAccounts {
    private static String separator = "==========================================================";
    public PrintAccounts() {
    }

    public static void printAccount(Account account) {
        printHeader();
        printBody(account);
        System.out.println(separator);
    }

    public static void printAccounts(List<Account> accounts) {
        printHeader();
        for (Account account : accounts)
            printBody(account);
        System.out.println(separator);
    }

    private static void printHeader() {
        System.out.printf("%-12s %-15s %-12s %12s %-10s%n",
                "ID", "Account Number", "Type", "Balance", "Status");
        System.out.println(separator);
    }

    private static void printBody(Account account) {
        System.out.printf("%-12d %-15s %-12s %12.2f %-10s%n",
                account.getAccountId(),
                account.getAccountNumber(),
                account.getAccountType(),
                account.getBalance(),
                account.getStatus());
    }
}
