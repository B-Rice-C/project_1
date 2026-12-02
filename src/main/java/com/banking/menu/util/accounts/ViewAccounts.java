package com.banking.menu.util.accounts;

import com.banking.exception.DatabaseException;
import com.banking.menu.util.io.UserOutput;

public class ViewAccounts {

    private final AccountSelector accountSelector = new AccountSelector();
    private final UserOutput output = new UserOutput();

    public void view(int customerId) {
        output.clearScreen("View Accounts");

        try {
            accountSelector.printCustomerAccounts(customerId);
        } catch (DatabaseException e) {
            System.out.println("Failed - Unable to retrieve accounts.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        output.clearConfirm("Customer Menu");
    }
}