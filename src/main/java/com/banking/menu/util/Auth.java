package com.banking.menu.util;

import com.banking.dao.sql.CustomerDaoImpl;
import com.banking.dao.sql.EmployeeDaoImpl;
import com.banking.menu.util.io.UserInput;
import com.banking.menu.util.io.UserOutput;
import com.banking.service.CustomerService;
import com.banking.service.EmployeeService;

public class Auth {

    private final UserInput input = new UserInput();
    private final UserOutput output = new UserOutput();

    private final CustomerService customerService = new CustomerService(new CustomerDaoImpl());
    private final EmployeeService employeeService = new EmployeeService(new EmployeeDaoImpl());

    public int login(String accountType) {

        String title = accountType.substring(0, 1).toUpperCase()
                + accountType.substring(1).toLowerCase() + " Login";

        output.clearScreen(title);

        String username = input.readString("Username: ");

        if ("EMPLOYEE".equalsIgnoreCase(accountType))
            return employeeService.login(username, input.readPassword("Password: "));

        if ("CUSTOMER".equalsIgnoreCase(accountType))
            return customerService.login(username, input.readPassword("Password: "));

        return -1;

    }
}