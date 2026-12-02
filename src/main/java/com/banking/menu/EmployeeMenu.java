package com.banking.menu;

import java.util.List;

import com.banking.dao.AccountDao;
import com.banking.dao.mongo.AccountNoteDaoImpl;
import com.banking.dao.mongo.ActivityLogDaoImpl;
import com.banking.dao.sql.AccountDaoImpl;
import com.banking.dao.sql.EmployeeDaoImpl;
import com.banking.exception.DatabaseException;
import com.banking.menu.util.Auth;
import com.banking.menu.util.io.UserInput;
import com.banking.menu.util.io.UserOutput;
import com.banking.menu.util.logs.ActivityLogs;
import com.banking.menu.util.notes.AccountNotes;
import com.banking.model.Employee;
import com.banking.service.AccountNoteService;
import com.banking.service.AccountService;
import com.banking.service.ActivityLogService;
import com.banking.service.EmployeeService;

public class EmployeeMenu {

    private final UserInput input = new UserInput();
    private final UserOutput output = new UserOutput();
    private final Auth auth = new Auth();

    private final AccountDao accountDao = new AccountDaoImpl();
    private final AccountService accounts = new AccountService(accountDao);

    private final EmployeeService employees = new EmployeeService(new EmployeeDaoImpl());

    private final ActivityLogService activity = new ActivityLogService(new ActivityLogDaoImpl());
    private final AccountNoteService notes =
            new AccountNoteService(new AccountNoteDaoImpl(), accountDao, activity);
    private final AccountNotes accountNotes = new AccountNotes();
    private final ActivityLogs activityLogs = new ActivityLogs();
    private final EmployeeCustomers employeeCustomers = new EmployeeCustomers();
    private final EmployeeAccountMenu employeeAccountMenu = new EmployeeAccountMenu();

    public void startEmployeeMenu(){
        Employee employee = login();

        if(employee == null){
            return;
        }

        employeeMenu(employee);
    }



    // ********************
    // Login
    // ********************
    public Employee login(){
        Employee employee = null;
        
        try {
            int employeeId = auth.login("EMPLOYEE");

            if (employeeId == -1) {
                System.out.println("Failed - Invalid username or password.");
                output.clearConfirm("Main Menu");
                return null;
            }
            employee = employees.getEmployeeById(employeeId);
            

            output.clearScreen("Employee Menu");

            System.out.println("Login successful!");

        } catch (DatabaseException e) {
            System.out.println("Failed - Unable to connect to the database.");

        } catch (IllegalArgumentException e) {
            System.out.println("Failed - Invalid login information.");
        }
        return employee;
    }

    // ********************
    // Employee Menu
    // ********************
    public void employeeMenu(Employee employee) {

        // content here
        boolean running = true;
        while(running) {
            output.clearScreen("Employe Menu");
            System.out.println("Employee: " + employee.getFirstName() + employee.getLastName());
            System.out.println("""
                    1. Find customer
                    2. Open account by ID
                    3. Search notes across all accounts
                    4. View open suspicious activity flags
                    5. Filter activity logs
                    6. Log out
                    """);

            switch(input.readMenu(6)){
                case 1 -> employeeCustomers.findCustomer(employee);
                case 2 -> {
                    try{
                        employeeAccountMenu.showAccount(employee, accounts.getAccountById(input.readInt("Account ID: ")));
                    } catch (Exception e){
                        System.out.println("Can't find account.");
                    }
                }
                case 3 -> accountNotes.printNotes(notes.getAllNotes(employee));
                case 4 -> showOpenFlags(employee);
                case 5 -> activityLogs.filter(employee);
                case 6 -> { return; }
            }
        }

        output.clearConfirm("Main Menu");
    }


    private void showOpenFlags(Employee employee) {
        List<Integer> accountIds = notes.getAccountsWithOpenSuspiciousFlags(employee);
        if (accountIds.isEmpty()) {
            System.out.println("There are no open suspicious activity flags.");
        } else {
            System.out.println("Flagged account IDs: " + accountIds);
        }
    }

    
}