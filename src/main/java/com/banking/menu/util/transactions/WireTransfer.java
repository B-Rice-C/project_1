package com.banking.menu.util.transactions;

import java.math.BigDecimal;
import java.util.List;

import com.banking.dao.AccountDao;
import com.banking.dao.sql.AccountDaoImpl;
import com.banking.dao.sql.CustomerDaoImpl;
import com.banking.dao.sql.TransactionDaoImpl;
import com.banking.enums.ActivityActionType;
import com.banking.exception.ValidationException;
import com.banking.menu.util.io.UserInput;
import com.banking.menu.util.logs.ActivityLogs;
import com.banking.menu.util.notes.AccountNotes;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.Employee;
import com.banking.model.Transaction;
import com.banking.service.AccountService;
import com.banking.service.CustomerService;
import com.banking.service.TransactionService;

public class WireTransfer {

    private final UserInput input = new UserInput();

    private final AccountDao accountDao = new AccountDaoImpl();
    private final AccountService accounts = new AccountService(accountDao);
    private final CustomerService customers = new CustomerService(new CustomerDaoImpl());
    private final TransactionService transactions =
            new TransactionService(accountDao, new TransactionDaoImpl());
    private final AccountNotes accountNotes = new AccountNotes();
    private final ActivityLogs activityLogs = new ActivityLogs();
    
    public void create(Employee employee, Account source){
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

        activityLogs.log(employee, ActivityActionType.WIRE_TRANSFER, source.getCustomerId(), source.getAccountId(), 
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
        accountNotes.note(employee, source.getAccountId(), transactionId, "Requested by " + requester + ". Reason: " + reason, List.of("wire-transfer"));
        
    }

     private Account requireAccount(String accountNumber) {
        Account account = accounts.getAccountByNumber(accountNumber);
        if (account == null) {
            throw new ValidationException("Account not found.");
        }
        return account;
    }

}
