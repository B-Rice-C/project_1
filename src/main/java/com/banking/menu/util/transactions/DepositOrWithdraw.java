package com.banking.menu.util.transactions;

import java.math.BigDecimal;

import com.banking.menu.util.MenuUtil;
import com.banking.menu.util.io.UserInput;
import com.banking.menu.util.io.UserOutput;
import com.banking.menu.util.accounts.AccountSelector;
import com.banking.model.Account;
import com.banking.service.TransactionService;

public class DepositOrWithdraw {

    private final TransactionService transactionService = new TransactionService();
    private final AccountSelector accountSelector = new AccountSelector();
    private final UserInput input = new UserInput();
    private final UserOutput output = new UserOutput();

    public void createDepositOrWithdraw(int customerId, boolean isDeposit) {
        String title = isDeposit ? "Deposit" : "Withdrawal";

        output.clearScreen(title);

        MenuUtil.performAction("Failed - Unable to complete transaction.", () -> {
            Account account = accountSelector.selectByCustomerId(customerId);

            if (account == null)
                return;

            BigDecimal amount = input.readBigDecimal("Enter amount: $");

            boolean success;

            if (isDeposit)
                success = transactionService.deposit(account.getAccountId(), amount);
            else
                success = transactionService.withdraw(account.getAccountId(), amount);

            output.printResult(success, title);
        });

        output.clearConfirm("Customer Menu");
    }
}