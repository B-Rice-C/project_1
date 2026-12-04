package com.banking.menu.util.transactions;

import java.math.BigDecimal;
import java.util.List;

import com.banking.dao.AccountDao;
import com.banking.dao.sql.AccountDaoImpl;
import com.banking.dao.sql.CustomerDaoImpl;
import com.banking.exception.ValidationException;
import com.banking.menu.util.io.UserInput;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.Employee;
import com.banking.model.OperationResult;
import com.banking.service.AccountService;
import com.banking.service.CustomerService;
import com.banking.service.EmployeeTransferService;

public class WireTransfer {

    private final UserInput input = new UserInput();

    private final AccountDao accountDao = new AccountDaoImpl();
    private final AccountService accounts = new AccountService(accountDao);
    private final CustomerService customers = new CustomerService(new CustomerDaoImpl());
    private final EmployeeTransferService employeeTransferService = new EmployeeTransferService();

    public void create(Employee employee, Account source) {
        Account destination;
        try {
            destination = requireAccount(input.readString("Destination account number: "));
        } catch (Exception e) {
            System.out.println("Account not found");
            return;
        }
        
        BigDecimal amount = input.readBigDecimal("Amount: ");
        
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

        String noteContent = "Requested by " + requester + ". Reason: " + reason;
        OperationResult result = employeeTransferService.performWireTransfer(
                employee, source.getAccountId(), destination.getAccountId(), amount, noteContent, List.of("wire-transfer"));

        System.out.println(result.message());
        if (result.hasWarning()) {
            System.out.println("WARNING: " + result.warning());
        }
    }

     private Account requireAccount(String accountNumber) {
        Account account = accounts.getAccountByNumber(accountNumber);
        if (account == null) {
            throw new ValidationException("Account not found.");
        }
        return account;
    }

}
