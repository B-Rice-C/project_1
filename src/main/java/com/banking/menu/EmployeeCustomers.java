package com.banking.menu;

import com.banking.dao.sql.CustomerDaoImpl;
import com.banking.enums.CustomerStatus;
import com.banking.menu.util.io.UserInput;
import com.banking.menu.util.io.UserOutput;
import com.banking.model.Customer;
import com.banking.model.Employee;
import com.banking.service.CustomerService;

public class EmployeeCustomers {
    private final UserInput input = new UserInput();
    private final UserOutput output = new UserOutput();
    private final CustomerService customers = new CustomerService(new CustomerDaoImpl());
    private final EmployeeAccountMenu employeeAccount = new EmployeeAccountMenu();
    
    public void findCustomer(Employee employee){

        String username = input.readString("Customer username (Enter to search by Id): ");
        Customer customer;
        Integer customerId = null;
        if(username.isBlank()){
            customerId = input.readOptionalInt("Customer Id (Enter to go back): ");
            if(customerId == null){
                return;
            }

        }

        customer = customerId != null ? customers.getCustomerById(customerId) :  
                                        customers.getCustomerByUsername(username);
        if (customer == null) {
            System.out.println("Customer not found.");
            return;
        }
        customerId = customer.getCustomerId();
        
        // Customer account menu
        while(true){
            output.clearScreen("Customer Details");
            System.out.println("Customer ID: " + customer.getCustomerId() + " | " + customer.getFirstName() + " " + customer.getLastName() + " Status - " + customer.getStatus());

            boolean active = customer.getStatus() == CustomerStatus.ACTIVE;
            String action = active ? "Close" : "Activate";

            System.out.println("1. View account");
            System.out.println("2. " + action + " customer profile");
            System.out.println("3. Back");

            switch (input.readMenu(3)) {
                case 1 -> employeeAccount.viewAccounts(employee, customerId);
                case 2 -> {
                    if(input.readBoolean(action + " Customer ID: " + customer.getCustomerId() + " | " 
                    + customer.getFirstName() + " " + customer.getLastName() + " Current Status - " + customer.getStatus())){

                        CustomerStatus newStatus = active ? CustomerStatus.CLOSED : CustomerStatus.ACTIVE;

                        if(customers.updateCustomerStatus(customerId, newStatus)){
                            System.out.println("Updated customer status to: " + newStatus + ".");
                            customer.setStatus(newStatus);
                        } else {
                            System.out.println("Couldnt update customer status.");
                            return;
                        }
                    }
                }
                case 3 -> {return;}
            }

        }

        
    }
}
