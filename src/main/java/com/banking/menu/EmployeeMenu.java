package com.banking.menu;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import com.banking.dao.AccountDao;
import com.banking.dao.mongo.AccountNoteDaoImpl;
import com.banking.dao.mongo.ActivityLogDaoImpl;
import com.banking.dao.sql.AccountDaoImpl;
import com.banking.dao.sql.CustomerDaoImpl;
import com.banking.dao.sql.EmployeeDaoImpl;
import com.banking.dao.sql.TransactionDaoImpl;
import com.banking.enums.ActivityActionType;
import com.banking.exception.DatabaseException;
import com.banking.exception.ValidationException;
import com.banking.menu.util.Auth;
import com.banking.menu.util.PrintAccounts;
import com.banking.menu.util.PrintTransactions;
import com.banking.menu.util.UserInput;
import com.banking.menu.util.UserOutput;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.Employee;
import com.banking.model.Transaction;
import com.banking.service.AccountNoteService;
import com.banking.service.AccountService;
import com.banking.service.ActivityLogService;
import com.banking.service.CustomerService;
import com.banking.service.EmployeeService;
import com.banking.service.TransactionService;

public class EmployeeMenu {

    private final UserInput input = new UserInput();
    private final UserOutput output = new UserOutput();
    private final Auth auth = new Auth();

    private final AccountDao accountDao = new AccountDaoImpl();
    private final AccountService accounts = new AccountService(accountDao);
    private final CustomerService customers = new CustomerService(new CustomerDaoImpl());
    private final EmployeeService employees = new EmployeeService(new EmployeeDaoImpl());
    private final TransactionService transactions =
            new TransactionService(accountDao, new TransactionDaoImpl());
    private final ActivityLogService activity = new ActivityLogService(new ActivityLogDaoImpl());
    private final AccountNoteService notes =
            new AccountNoteService(new AccountNoteDaoImpl(), accountDao, activity);


    // ********************
    // Employee Menu
    // ********************
    public void startEmployeeMenu() {
        Employee employee = null;
        
        try {
            int employeeId = auth.login("EMPLOYEE");

            if (employeeId == -1) {
                System.out.println("Failed - Invalid username or password.");
                output.clearConfirm("Main Menu");
                return;
            }
            employee = employees.getEmployeeById(employeeId);
            

            output.clearScreen("Employee Menu");

            System.out.println("Login successful!");

        } catch (DatabaseException e) {
            System.out.println("Failed - Unable to connect to the database.");

        } catch (IllegalArgumentException e) {
            System.out.println("Failed - Invalid login information.");
        }

        
        // content here
        boolean running = true;
        while(running) {
            output.clearScreen("Employe Menu");
            System.out.println("Employee: " + employee.getFirstName() + employee.getLastName());
            System.out.println("""
                    1. Find customer by username
                    2. Open account by ID
                    3. Search notes across all accounts
                    4. View open suspicious activity flags
                    5. Filter activity logs
                    6. Log out
                    """);

            switch(input.readMenu(6)){
                case 1 -> findCustomer(employee);
                case 2 ->   showAccount(employee, accounts.getAccountById(input.readInt("Account ID: ")));
                case 6 -> { return; }
            }
        }

        output.clearConfirm("Main Menu");
    }

    private void findCustomer(Employee employee){
        Customer customer = customers.getCustomerByUsername(input.readString("Customer username: "));
        if (customer == null) {
            throw new ValidationException("Customer not found.");
        }
        int customerId = customer.getCustomerId();
        List<Account> customerAccounts = accounts.getAccountsByCustomerId(customerId);
        
        System.out.println("Customer ID: " + customer.getCustomerId() + " | " + customer.getFirstName() + " " + customer.getLastName());

        log(employee, ActivityActionType.VIEW_CUSTOMER_ACCOUNTS, customerId, null, "Viewed customer accounts");
        
        if (customerAccounts.isEmpty()) {
            System.out.println("This customer has no accounts.");
            return;
        }

        for(Account account : customerAccounts){
            System.out.printf("ID %d | %s | %s | %s | $%.2f%n",
                account.getAccountId(), account.getAccountNumber(), account.getAccountType(),
                account.getStatus(), account.getBalance());
        }
        
        Integer accountId = input.readInt("Open Account with ID: ");
        if(accountId != null) {
            for(Account account : customerAccounts) {
                if(account.getAccountId() == accountId){
                    showAccount(employee, account);
                }
            }
        }
    }

    private void showAccount(Employee employee, Account account){
       boolean logged = log(employee, ActivityActionType.VIEW_CUSTOMER_ACCOUNTS, account.getCustomerId(), account.getAccountId(), "Opened account details.");
       
        while(true) {
            boolean frozen = "FROZEN".equals(account.getStatus());

            output.clearScreen("Account Details");
            if(!logged) {
                System.out.println("Warning - The account view could not be logged in the activity log.");
            }
            PrintAccounts.printAccount(account);
            System.out.printf("""

                    1. View transaction history
                    2. Perform wire transfer
                    3. %s account
                    4. Add account note
                    5. Flag suspicious activity
                    6. View account notes
                    7. Search account notes by tags
                    8. Filter account notes
                    9. View account activity log
                    10. Back
                    %n""", frozen ? "Unfreeze" : "Freeze");
            
            switch(input.readMenu(10)){
                case 1 -> printHistory(account);
                case 2 -> WireTransfer(employee, account);
                case 3 -> changeAccountStatus(employee, account, frozen);
                case 4 -> addNote(employee, account.getAccountId(), false);
                case 5 -> addNote(employee, account.getAccountId(), true);
                case 10 -> {return;}
            }
        }
    }

    private void printHistory(Account account){
        List<Transaction> history = transactions.getTransactionsByAccountId(account.getAccountId());
        if(history.isEmpty()) {
            System.out.println("No transactions found.");
        }
        PrintTransactions.printTransactions(history);
    }

    private void WireTransfer(Employee employee, Account source){
        Account destination = requireAccount(input.readString("Destination account number: "));
        BigDecimal amount = input.readBigDecimal("Ammount: ");
        String requester = input.readString("Requested By: ");
        String reason = input.readString("Reason for the transfer: ");

        Customer fromCustomer = customers.getCustomerById(source.getCustomerId());
        Customer toCustomer = customers.getCustomerById(destination.getCustomerId());

         System.out.printf("Wire $%.2f from %s %s (account: %s) to %s %s (account %s).%n",
                amount, fromCustomer.getFirstName(), fromCustomer.getLastName(), source.getAccountNumber(), 
                toCustomer.getFirstName(), toCustomer.getLastName(), destination.getAccountNumber());

        if (!input.readBoolean("Confirm wire transfer")) {
            return;
        }

        boolean sent = transactions.wireTransfer(source.getAccountId(), destination.getAccountId(), amount, employee.getEmployeeId());
        if(!sent) {
            throw new ValidationException("The wire transfer could not be completed.");
        }

        System.out.println("Wire transfer completed.");

        log(employee, ActivityActionType.WIRE_TRANSFER, source.getCustomerId(), source.getAccountId(), 
            "Wired $%.2f" + amount + " to account " + destination.getAccountNumber() + ".");

        List<Transaction> transactionList = transactions.getTransactionsByAccountId(source.getAccountId());
        Integer transactionId = null;
        for(Transaction transaction: transactionList){
            if(transaction.getAccountId() == source.getAccountId() &&
                transaction.getOtherAccountId() == destination.getAccountId() &&
                transaction.getAmount() == amount &&
                transaction.getInitiatedEmployeeId() == employee.getEmployeeId() &&
                transaction.getTransactionType().equals("WIRE_OUT")){

                transactionId = transaction.getTransactionId();
                break;
            }
        }
        note(employee, source.getAccountId(), transactionId, "Requested by " + requester + ". Reason: " + reason, List.of("wire-transfer"));
        
    }

     private void changeAccountStatus(Employee employee, Account account, boolean unfreeze) {
        if ("CLOSED".equals(account.getStatus())) {
            throw new ValidationException("This account is closed.");
        }

        String note = input.readString(unfreeze ? "Reason for unfreezing: " : "Reason for freezing: ");
        if (!input.readBoolean(unfreeze ? "Confirm unfreeze" : "Confirm freeze")) {
            return;
        }

        int accountId = account.getAccountId();
        boolean changed = unfreeze ? accounts.unfreezeAccount(accountId) : accounts.freezeAccount(accountId);
        if (!changed) {
            throw new ValidationException("The account status could not be updated.");
        }

        System.out.println(unfreeze ? "Account unfrozen." : "Account frozen.");
        log(employee, unfreeze ? ActivityActionType.UNFREEZE_ACCOUNT : ActivityActionType.FREEZE_ACCOUNT,
                account.getCustomerId(), accountId, unfreeze ? "Unfroze account." : "Froze account.");
        note(employee, accountId, null, note, List.of(unfreeze ? "account-unfrozen" : "account-frozen"));
    }

    private Account requireAccount(String accountNumber) {
        Account account = accounts.getAccountByNumber(accountNumber);
        if (account == null) {
            throw new ValidationException("Account not found.");
        }
        return account;
    }

    private void addNote(Employee employee, int accountId, boolean suspicious) {
        List<String> availableTags = notes.getAvailableTags(employee).stream().sorted().toList();
        System.out.println("Available tags: " + String.join(", ", availableTags));

        String content = input.readString("Note: ");
        String enteredTags = input.readString(suspicious
                ? "Additional comma-separated tags (optional): "
                : "Comma-separated tags: ");

        List<String> tags = Arrays.asList(enteredTags.split(",", -1));
        if (suspicious) {
            tags = enteredTags.isBlank()
                    ? List.of("suspicious-activity")
                    : Arrays.asList(("suspicious-activity," + enteredTags).split(",", -1));
        }

        Integer transactionId = input.readInt("Related transaction ID (optional): ");
        List<Transaction> transactionList = transactions.getTransactionsByAccountId(accountId);
        for(Transaction transaction : transactionList){
            if(transaction.getTransactionId() == transactionId){
                notes.createNote(employee, accountId, transactionId, content, tags);
                System.out.println("Account note saved.");
                return;
            }
        }

    }

    private boolean note(Employee employee, int accountId, Integer transactionId, String content, List<String> tags){
       
        try {
            notes.createNote(employee, accountId, transactionId, content, tags );
        } catch (DatabaseException | IllegalStateException e) {
            System.out.println("Warning - The operation succeeded. Use Add account note to record the details.");
        }

        return false;
    }
    private boolean log(Employee employee, ActivityActionType actionType,
                        int customerId, Integer accountId, String details) {
        
        try{
            if(activity.logAction(employee, actionType, customerId, accountId, details)){
                return true;
            }
        } catch (DatabaseException | IllegalStateException e) {

        }
        System.out.println("Warning - The activity log entry could not be saved.");
        return false;
    }
}