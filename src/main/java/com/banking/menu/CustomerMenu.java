package com.banking.menu;

import com.banking.menu.util.UserInput;
import com.banking.menu.util.UserOutput;

public class CustomerMenu {

    private final UserInput input = new UserInput();
    private final UserOutput output = new UserOutput();

    // ********************
    // Customer Menu
    // ********************

    public void startCustomerMenu() {
        output.clearScreen("Customer Menu");
        System.out.println("Customer Menu Test");

        output.clearConfirm("Main Menu");
    }
}