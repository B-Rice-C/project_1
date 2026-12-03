package com.banking.menu.util.accounts;

import java.util.List;

import com.banking.dao.AccountDao;
import com.banking.dao.sql.AccountDaoImpl;
import com.banking.enums.ActivityActionType;
import com.banking.exception.ValidationException;
import com.banking.menu.util.io.UserInput;
import com.banking.menu.util.logs.ActivityLogs;
import com.banking.menu.util.notes.AccountNotes;
import com.banking.model.Account;
import com.banking.model.Employee;
import com.banking.service.AccountService;

public class AccountStatus {

    private final UserInput input = new UserInput();

    private final AccountDao accountDao = new AccountDaoImpl();
    private final AccountService accounts = new AccountService(accountDao);
    private final AccountNotes accountNotes = new AccountNotes();
    private final ActivityLogs activityLogs = new ActivityLogs();
    
    public void change(Employee employee, Account account, boolean unfreeze) {
        if ("CLOSED".equals(account.getStatus())) {
            throw new ValidationException("This account is closed.");
        }

        String note = input.readRequiredString(unfreeze ? "Reason for unfreezing: " : "Reason for freezing: ");
        if (!input.readBoolean(unfreeze ? "Confirm unfreeze" : "Confirm freeze")) {
            return;
        }

        int accountId = account.getAccountId();
        boolean changed = unfreeze ? accounts.unfreezeAccount(accountId) 
                                    : accounts.freezeAccount(accountId);
        if (!changed) {
            throw new ValidationException("The account status could not be updated.");
        }

        System.out.println(unfreeze ? "Account unfrozen." : "Account frozen.");
        account.setStatus(unfreeze ? "ACTIVE" : "FROZEN");

        activityLogs.log(employee, unfreeze ? ActivityActionType.UNFREEZE_ACCOUNT : ActivityActionType.FREEZE_ACCOUNT,
                account.getCustomerId(), accountId, unfreeze ? "Unfroze account." : "Froze account.");

        accountNotes.note(employee, accountId, null, note, List.of(unfreeze ? "account-unfrozen" : "account-frozen"));
        }
}
