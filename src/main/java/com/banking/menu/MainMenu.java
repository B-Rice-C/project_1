package com.banking.menu;

import com.banking.menu.util.UserInput;
import com.banking.menu.util.UserOutput;

public class MainMenu {

    private final UserInput input = new UserInput();
    private final UserOutput output = new UserOutput();
    private final CustomerMenu customerMenu = new CustomerMenu();
    private final EmployeeMenu employeeMenu = new EmployeeMenu();
    private final RegisterMenu registerMenu = new RegisterMenu();

    // ********************
    // Main Menu
    // ********************

    public void show() {

        boolean running = true;

        while (running) {
            output.clearScreen("Main Menu");

            System.out.println("1. Customer Login");
            System.out.println("2. Employee Login");
            System.out.println("3. Register Customer");
            System.out.println("4. Exit");

            switch (input.readMenu(4)) {
                case 1:
                    customerMenu.startCustomerMenu();
                    break;
                case 2:
                    employeeMenu.startEmployeeMenu();
                    break;
                case 3:
                    registerMenu.startRegisterMenu();
                    break;
                case 4:
                    running = false;

            }
        }

        output.clearScreen("Goodbye");
        System.out.println("Thank you for choosing Moneybags Bank.");
    }
}