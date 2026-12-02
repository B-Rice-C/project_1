package com.banking.menu;

import com.banking.dao.sql.CustomerDaoImpl;
import com.banking.exception.DatabaseException;
import com.banking.menu.util.io.UserInput;
import com.banking.menu.util.io.UserOutput;
import com.banking.service.CustomerService;

public class RegisterMenu {

    private final CustomerService customerService = new CustomerService(new CustomerDaoImpl());
    private final UserInput input = new UserInput();
    private final UserOutput output = new UserOutput();

    // ********************
    // Register Customer
    // ********************

    public void startRegisterMenu() {

        output.clearScreen("Customer Registration");

        try {
            String firstName = input.readString("Enter first name: ");
            String lastName = input.readString("Enter last name: ");
            String phone = input.readString("Enter phone number: ");
            String streetAddress = input.readString("Enter street address: ");
            String city = input.readString("Enter city: ");
            String state = input.readString("Enter state: ").toUpperCase();
            String zipCode = input.readString("Enter ZIP code: ");

            System.out.println();

            String username = input.readString("Enter username: ");
            String password = input.readPassword("Enter password: ");
            String confirmPassword = input.readPassword("Confirm password: ");

            if (!password.equals(confirmPassword))
                throw new IllegalArgumentException("Failed - Passwords do not match.");

            if (!input.readBoolean("\nWould you like to confirm registration?"))
                return;

            boolean success = customerService.createCustomer(
                    firstName,
                    lastName,
                    username,
                    password,
                    phone,
                    streetAddress,
                    city,
                    state,
                    zipCode);

            if (success)
                System.out.println("Customer successfully registered!");
            else
                System.out.println("Failed - Unable to register customer.");

        } catch (DatabaseException e) {
            System.out.println("Failed - Unable to register customer.");

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }

        output.clearConfirm("Main Menu");
    }
}