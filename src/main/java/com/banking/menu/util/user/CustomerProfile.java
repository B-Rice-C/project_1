package com.banking.menu.util.user;

import com.banking.dao.sql.CustomerDaoImpl;
import com.banking.exception.DatabaseException;
import com.banking.menu.util.io.UserInput;
import com.banking.menu.util.io.UserOutput;
import com.banking.model.Customer;
import com.banking.service.CustomerService;

public class CustomerProfile {

    private final CustomerService customerService = new CustomerService(new CustomerDaoImpl());
    private final UserInput input = new UserInput();
    private final UserOutput output = new UserOutput();

    // ********************
    // View / Update Profile
    // ********************

    public void view(int customerId) {

        while (true) {

            output.clearScreen("Customer Profile");

            try {
                Customer customer = customerService.getCustomerById(customerId);

                if (customer == null) {
                    System.out.println("Failed - Customer not found.");
                    output.clearConfirm("Customer Menu");
                    return;
                }

                printProfile(customer);

                switch (input.readMenu(8)) {
                    case 1 -> customer.setFirstName(input.readString("Enter first name: "));
                    case 2 -> customer.setLastName(input.readString("Enter last name: "));
                    case 3 -> customer.setPhone(input.readString("Enter phone number: "));
                    case 4 -> customer.setStreetAddress(input.readString("Enter street address: "));
                    case 5 -> customer.setCity(input.readString("Enter city: "));
                    case 6 -> customer.setState(input.readString("Enter state: ").toUpperCase());
                    case 7 -> customer.setZipCode(input.readString("Enter ZIP code: "));
                    default -> {
                        return;
                    }
                }

                if (customerService.updateCustomerProfile(customer) != null)
                    System.out.println("Profile successfully updated!");
                else
                    System.out.println("Failed - Unable to update profile.");

            } catch (DatabaseException e) {
                System.out.println("Failed - Unable to retrieve or update profile.");

            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println(e.getMessage());
            }

            output.clearConfirm("Customer Profile");
        }
    }

    // ********************
    // Print Profile
    // ********************

    private void printProfile(Customer customer) {

        System.out.println("Update your information");

        System.out.println("1. First Name:     " + customer.getFirstName());
        System.out.println("2. Last Name:      " + customer.getLastName());
        System.out.println("3. Phone:          " + customer.getPhone());
        System.out.println("4. Street Address: " + customer.getStreetAddress());
        System.out.println("5. City:           " + customer.getCity());
        System.out.println("6. State:          " + customer.getState());
        System.out.println("7. ZIP Code:       " + customer.getZipCode());
        System.out.println("8. Return to Customer Menu");
    }
}