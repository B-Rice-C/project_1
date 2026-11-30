package com.banking.menu;

import com.banking.exception.DatabaseException;
import com.banking.menu.util.Auth;
import com.banking.menu.util.UserInput;
import com.banking.menu.util.UserOutput;

public class CustomerMenu {

    private final UserInput input = new UserInput();
    private final UserOutput output = new UserOutput();
    private final Auth auth = new Auth();

    // ********************
    // Customer Menu
    // ********************

    public void startCustomerMenu() {

        try {
            int customerId = auth.login("CUSTOMER");

            if (customerId == -1) {
                System.out.println("Failed - Invalid username or password.");
                output.clearConfirm("Main Menu");
                return;
            }

            output.clearScreen("Customer Menu");

            System.out.println("Login successful!");

        } catch (DatabaseException e) {
            System.out.println("Failed - Unable to connect to the database.");

        } catch (IllegalArgumentException e) {
            System.out.println("Failed - Invalid login information.");
        }

        // content here

        output.clearConfirm("Main Menu");
    }
}