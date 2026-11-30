package com.banking.menu;

import com.banking.menu.util.UserInput;
import com.banking.menu.util.UserOutput;

public class EmployeeMenu {

    private final UserInput input = new UserInput();
    private final UserOutput output = new UserOutput();

    // ********************
    // Employee Menu
    // ********************

    public void startEmployeeMenu() {
        output.clearScreen("Employee Menu");
        System.out.println("Employee Menu Test");

        output.clearConfirm("Main Menu");
    }
}