package com.banking.menu.util.accounts;

import com.banking.menu.util.MenuUtil;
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

        MenuUtil.performAction("Failed - Unable to close account.", () -> {
            Account account = accountSelector.selectByCustomerId(customerId);

            if (account == null) {
                return;
            }

            if (!input.readBoolean("Are you sure you want to close this account? (Y/N): ")) {
                return;
            }

            if (accountService.closeAccount(account.getAccountId())) {
                boolean success = accountService.closeAccount(account.getAccountId());
                output.printResult(success, "Account closure");
            }
        });

        output.clearConfirm("Customer Menu");
    }
}