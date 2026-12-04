package com.banking.menu;

import java.util.List;

import com.banking.dao.AccountDao;
import com.banking.dao.mongo.AccountNoteDaoImpl;
import com.banking.dao.mongo.ActivityLogDaoImpl;
import com.banking.dao.sql.AccountDaoImpl;
import com.banking.dao.sql.TransactionDaoImpl;
import com.banking.enums.ActivityActionType;
import com.banking.menu.util.accounts.AccountStatus;
import com.banking.menu.util.accounts.PrintAccounts;
import com.banking.menu.util.io.UserInput;
import com.banking.menu.util.io.UserOutput;
import com.banking.menu.util.logs.ActivityLogs;
import com.banking.menu.util.notes.AccountNotes;
import com.banking.menu.util.transactions.PrintTransactions;
import com.banking.menu.util.transactions.WireTransfer;
import com.banking.model.Account;
import com.banking.model.Employee;
import com.banking.model.Transaction;
import com.banking.service.AccountNoteService;
import com.banking.service.AccountService;
import com.banking.service.ActivityLogService;
import com.banking.service.TransactionService;

public class EmployeeAccountMenu {

    private final UserInput input = new UserInput();
    private final UserOutput output = new UserOutput();

    private final AccountDao accountDao = new AccountDaoImpl();
    private final AccountService accounts = new AccountService(accountDao);
    private final TransactionService transactions =
            new TransactionService(accountDao, new TransactionDaoImpl());
    private final ActivityLogService activity = new ActivityLogService(new ActivityLogDaoImpl());
    private final AccountNoteService notes =
            new AccountNoteService(new AccountNoteDaoImpl(), accountDao, activity);
    private final AccountNotes accountNotes = new AccountNotes();
    private final ActivityLogs activityLogs = new ActivityLogs();
    private final WireTransfer wireTransfer = new WireTransfer();

    private final AccountStatus accountStatus = new AccountStatus();

    public void viewAccounts(Employee employee, int customerId){
        List<Account> customerAccounts = accounts.getAccountsByCustomerId(customerId);
        
        activityLogs.log(employee, ActivityActionType.VIEW_CUSTOMER_ACCOUNTS, customerId, null, "Viewed customer accounts");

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

    public void showAccount(Employee employee, Account account){
    
       boolean logged = activityLogs.log(employee, ActivityActionType.VIEW_CUSTOMER_ACCOUNTS, account.getCustomerId(), account.getAccountId(), "Opened account details.");
       
        while(true) {
            boolean frozen = "FROZEN".equals(account.getStatus());

            output.clearScreen("Account Details");
            if(!logged) {
                System.out.println("Warning - The account view could not be logged in the activity log.");
            }
            account = accounts.getAccountById(account.getAccountId());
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
                case 2 -> wireTransfer.create(employee, account);
                case 3 -> accountStatus.change(employee, account, frozen);
                case 4 -> accountNotes.addNote(employee, account.getAccountId(), false);
                case 5 -> accountNotes.addNote(employee, account.getAccountId(), true);
                case 6 -> accountNotes.printNotes(notes.getNotesForAccount(employee, account.getAccountId()));
                case 7 -> accountNotes.searchNotes(employee, account.getAccountId());
                case 8 -> accountNotes.filterNotes(employee, account);
                case 9 -> activityLogs.printLogs(activity.getLogsForAccount(employee, account.getAccountId()));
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
}
