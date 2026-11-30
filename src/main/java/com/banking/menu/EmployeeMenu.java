package com.banking.menu;

import com.banking.exception.DatabaseException;
import com.banking.menu.util.Auth;
import com.banking.menu.util.UserInput;
import com.banking.menu.util.UserOutput;

public class EmployeeMenu {

    private final UserInput input = new UserInput();
    private final UserOutput output = new UserOutput();
    private final Auth auth = new Auth();

    // ********************
    // Employee Menu
    // ********************

    public void startEmployeeMenu() {

        try {
            int employeeId = auth.login("EMPLOYEE");

            if (employeeId == -1) {
                System.out.println("Failed - Invalid username or password.");
                output.clearConfirm("Main Menu");
                return;
            }

            output.clearScreen("Employee Menu");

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