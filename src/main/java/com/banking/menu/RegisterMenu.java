package com.banking.menu;

import com.banking.menu.util.UserInput;
import com.banking.menu.util.UserOutput;

public class RegisterMenu {

    private final UserInput input = new UserInput();
    private final UserOutput output = new UserOutput();

    // ********************
    // Register Customer
    // ********************

    public void startRegisterMenu() {
        output.clearScreen("Customer Registration");
        System.out.println("Customer Registration Test");

        output.clearConfirm("Main Menu");
    }
}