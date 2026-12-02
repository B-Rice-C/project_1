package com.banking.menu;

import com.banking.exception.DatabaseException;
import com.banking.menu.util.Auth;
import com.banking.menu.util.accounts.CloseAccount;
import com.banking.menu.util.accounts.OpenAccount;
import com.banking.menu.util.accounts.ViewAccounts;
import com.banking.menu.util.io.UserInput;
import com.banking.menu.util.io.UserOutput;
import com.banking.menu.util.transactions.DepositOrWithdraw;
import com.banking.menu.util.transactions.TransactionHistory;
import com.banking.menu.util.transactions.Transfer;
import com.banking.menu.util.user.CustomerProfile;

public class CustomerMenu {

    private final UserInput input = new UserInput();
    private final UserOutput output = new UserOutput();
    private final Auth auth = new Auth();
    private final ViewAccounts viewAccounts = new ViewAccounts();
    private final OpenAccount openAccount = new OpenAccount();
    private final DepositOrWithdraw depositOrWithdraw = new DepositOrWithdraw();
    private final CloseAccount closeAccount = new CloseAccount();
    private final TransactionHistory transactionHistory = new TransactionHistory();
    private final CustomerProfile customerProfile = new CustomerProfile();
    private final Transfer transfer = new Transfer();

    // ********************
    // Customer Menu
    // ********************

    public void startCustomerMenu() {

        int customerId = login();

        if (customerId == -1)
            return;

        runningLoop(customerId);
        output.clearScreen("Main Menu");
    }

    // ********************
    // Login
    // ********************

    private int login() {

        try {
            int customerId = auth.login("CUSTOMER");

            if (customerId == -1)
                System.out.println("Failed - Invalid username or password.");
            else
                return customerId;

        } catch (DatabaseException e) {
            System.out.println("Failed - Unable to connect to the database.");

        } catch (IllegalArgumentException e) {
            System.out.println("Failed - Invalid login information.");
        }

        output.clearConfirm("Main Menu");
        return -1;
    }

    // ********************
    // Main Loop
    // ********************

    private void runningLoop(int customerId) {
        boolean running = true;

        while (running) {

            output.clearScreen("Customer Menu");

            System.out.println("""
                    1. View My Accounts
                    2. Open Account
                    3. Close Account
                    4. Deposit
                    5. Withdraw
                    6. Transfer
                    7. Transaction History
                    8. View / Update Profile
                    9. Logout

                    """);

            switch (input.readMenu(9)) {
                case 1 -> viewAccounts.view(customerId);
                case 2 -> openAccount.open(customerId);
                case 3 -> closeAccount.close(customerId);
                case 4 -> depositOrWithdraw.createDepositOrWithdraw(customerId, true);
                case 5 -> depositOrWithdraw.createDepositOrWithdraw(customerId, false);
                case 6 -> transfer.createTransfer(customerId);
                case 7 -> transactionHistory.view(customerId);
                case 8 -> customerProfile.view(customerId);
                case 9 -> running = false;
            }
        }
    }
}