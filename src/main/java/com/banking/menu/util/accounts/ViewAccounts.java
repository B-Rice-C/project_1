package com.banking.menu.util.accounts;

import com.banking.menu.util.MenuUtil;
import com.banking.menu.util.io.UserOutput;

public class ViewAccounts {

    private final AccountSelector accountSelector = new AccountSelector();
    private final UserOutput output = new UserOutput();

    public void view(int customerId) {
        output.clearScreen("View Accounts");

        MenuUtil.performAction("Failed - Unable to retrieve accounts.", () -> {
            accountSelector.printCustomerAccounts(customerId);
        });

        output.clearConfirm("Customer Menu");
    }
}