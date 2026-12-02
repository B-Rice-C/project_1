package com.banking.menu.util.notes;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import com.banking.dao.AccountDao;
import com.banking.dao.mongo.AccountNoteDaoImpl;
import com.banking.dao.mongo.ActivityLogDaoImpl;
import com.banking.dao.sql.AccountDaoImpl;
import com.banking.dao.sql.TransactionDaoImpl;
import com.banking.exception.DatabaseException;
import com.banking.menu.util.io.UserInput;
import com.banking.model.Account;
import com.banking.model.AccountNote;
import com.banking.model.Employee;
import com.banking.service.AccountNoteService;
import com.banking.service.ActivityLogService;
import com.banking.service.TransactionService;


public class AccountNotes {
    private final UserInput input = new UserInput();

    private final AccountDao accountDao = new AccountDaoImpl();
    private final TransactionService transactions =
            new TransactionService(accountDao, new TransactionDaoImpl());
    private final ActivityLogService activity = new ActivityLogService(new ActivityLogDaoImpl());
    private final AccountNoteService notes =
            new AccountNoteService(new AccountNoteDaoImpl(), accountDao, activity);

   

        public void addNote(Employee employee, int accountId, boolean suspicious) {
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

     public void searchNotes(Employee employee, Integer accountId) {
        List<String> tags = Arrays.asList(input.readString("Comma-separated tags: ").split(",", -1));
        boolean matchAll = input.readBoolean("Require all entered tags");
        printNotes(notes.searchNotesByTags(employee, accountId, tags, matchAll));
    }

    public void filterNotes(Employee employee, Account account){
        Integer authorId = input.readInt("Author employee ID: ");
        String tag = input.readString("Tag (optional):");
        Instant start = input.readDate("Start date (YYYY-MM-DD, optional): ", false);
        Instant end = input.readDate("End date (YYYY-MM-DD, optional): ", true);
        printNotes(notes.filterNotes(employee, account.getAccountId(), authorId, tag, start, end));

    }

    public void printNotes(List<AccountNote> results){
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

    public boolean note(Employee employee, int accountId, Integer transactionId, String content, List<String> tags){
       
        try {
            notes.createNote(employee, accountId, transactionId, content, tags );
        } catch (DatabaseException | IllegalStateException e) {
            System.out.println("Warning - The operation succeeded. Use Add account note to record the details.");
        }

        return false;
    }

}
