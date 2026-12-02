package com.banking.menu;

import java.math.BigDecimal;
import java.time.Instant;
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
import com.banking.enums.CustomerStatus;
import com.banking.exception.DatabaseException;
import com.banking.exception.ValidationException;
import com.banking.menu.util.Auth;
import com.banking.menu.util.accounts.PrintAccounts;
import com.banking.menu.util.io.UserInput;
import com.banking.menu.util.io.UserOutput;
import com.banking.menu.util.transactions.PrintTransactions;
import com.banking.model.Account;
import com.banking.model.AccountNote;
import com.banking.model.ActivityLog;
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
                    1. Find customer
                    2. Open account by ID
                    3. Search notes across all accounts
                    4. View open suspicious activity flags
                    5. Filter activity logs
                    6. Log out
                    """);

            switch(input.readMenu(6)){
                case 1 -> findCustomer(employee);
                case 2 -> {
                    try{
                        showAccount(employee, accounts.getAccountById(input.readInt("Account ID: ")));
                    } catch (Exception e){
                        System.out.println("Can't find account.");
                    }
                }
                case 3 -> printNotes(notes.getAllNotes(employee));
                case 4 -> showOpenFlags(employee);
                case 5 -> filterLogs(employee);
                case 6 -> { return; }
            }
        }

        output.clearConfirm("Main Menu");
    }

    private void findCustomer(Employee employee){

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
                case 1 -> viewAccounts(employee, customerId);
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

    private void viewAccounts(Employee employee, int customerId){
        List<Account> customerAccounts = accounts.getAccountsByCustomerId(customerId);
        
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
                    return;
                }
            }
        } 
        System.out.println("Couldn't find associated account.");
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
                case 6 -> printNotes(notes.getNotesForAccount(employee, account.getAccountId()));
                case 7 -> searchNotes(employee, account.getAccountId());
                case 8 -> filterNotes(employee, account);
                case 9 -> printLogs(activity.getLogsForAccount(employee, account.getAccountId()));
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
        String requester = input.readRequiredString("Requested By: ");
        String reason = input.readRequiredString("Reason for the transfer: ");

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

        String note = input.readRequiredString(unfreeze ? "Reason for unfreezing: " : "Reason for freezing: ");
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

        String content = input.readRequiredString("Note: ");
        String enteredTags = input.readString(suspicious
                ? "Additional comma-separated tags (optional): "
                : "Comma-separated tags: ");

        List<String> tags = Arrays.asList(enteredTags.split(",", -1));
        if (suspicious) {
            tags = enteredTags.isBlank()
                    ? List.of("suspicious-activity")
                    : Arrays.asList(("suspicious-activity," + enteredTags).split(",", -1));
        }

        Integer transactionId = input.readOptionalInt("Related transaction ID (optional): ");
        if(transactionId != null && transactions.getTransactionsByAccountId(accountId)
            .stream().noneMatch(transactions -> transactions.getTransactionId() == transactionId)){
            System.out.println("Transcation Id: " + transactionId + " is not associated to account id: " + accountId);
            System.out.println("Accoount note was NOT SAVED!");
            return;
        }

        notes.createNote(employee, accountId, transactionId, content, tags);
        System.out.println("Account note saved.");

    }

     private void searchNotes(Employee employee, Integer accountId) {
        List<String> tags = Arrays.asList(input.readString("Comma-separated tags: ").split(",", -1));
        boolean matchAll = input.readBoolean("Require all entered tags");
        printNotes(notes.searchNotesByTags(employee, accountId, tags, matchAll));
    }

    private void filterNotes(Employee employee, Account account){
        Integer authorId = input.readInt("Author employee ID: ");
        String tag = input.readString("Tag (optional):");
        Instant start = input.readDate("Start date (YYYY-MM-DD, optional): ", false);
        Instant end = input.readDate("End date (YYYY-MM-DD, optional): ", true);
        printNotes(notes.filterNotes(employee, account.getAccountId(), authorId, tag, start, end));

    }

    private void printNotes(List<AccountNote> results){
        if(results.isEmpty()){
            System.out.println("There are no notes.");
            return;
        }

        for(AccountNote note : results){
            System.out.printf("%s Account %d | Employee %d | Transaction %d | %n Content: %s%n Tags %s%n %n",
                note.getTimestamp(), note.getAccountId(), note.getEmployeeId(), note.getTransactionId(), note.getContent(), note.getTags()
            );
        }

    }

    private void showOpenFlags(Employee employee) {
        List<Integer> accountIds = notes.getAccountsWithOpenSuspiciousFlags(employee);
        if (accountIds.isEmpty()) {
            System.out.println("There are no open suspicious activity flags.");
        } else {
            System.out.println("Flagged account IDs: " + accountIds);
        }
    }

    private void filterLogs(Employee employee) {
        Integer employeeId = input.readOptionalInt("Employee ID (optional): ");
        System.out.println("Action types: " + Arrays.toString(ActivityActionType.values()));
        ActivityActionType actionType = input.readAction("Action Type (optional): ");
        
        Instant start = input.readDate("Start date (YYYY-MM-DD, optional): ", false);
        Instant end = input.readDate("End date (YYYY-MM-DD, optional): ", true);
        printLogs(activity.filterLogs(employee, employeeId, actionType, start, end));
    }

    

    private void printLogs(List<ActivityLog> results){
        if(results.isEmpty()){
            System.out.println("There are no logs.");
            return;
        }

        for(ActivityLog log : results){
            System.out.printf("%s Employee %d - %s | Customer %d | Account %d | %n Details: %s%n%n",
                                log.getTimestamp(), log.getEmployeeId(), log.getActionType(), log.getCustomerId(), log.getAccountId(), log.getDetails()
            );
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