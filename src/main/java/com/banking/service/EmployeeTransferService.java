package com.banking.service;

import java.math.BigDecimal;
import java.util.List;

import com.banking.enums.ActivityActionType;
import com.banking.enums.EmployeeStatus;
import com.banking.exception.DatabaseException;
import com.banking.exception.UnauthorizedException;
import com.banking.exception.ValidationException;
import com.banking.model.Employee;
import com.banking.model.OperationResult;

public class EmployeeTransferService {
    private AccountNoteService accountNoteService;
    private TransactionService transactionService;
    private ActivityLogService activityLogService;

    public EmployeeTransferService(){
        accountNoteService = new AccountNoteService();
        transactionService = new TransactionService();
        activityLogService = new ActivityLogService();
    }

    public EmployeeTransferService(TransactionService transactionService,
                                   AccountNoteService accountNoteService,
                                   ActivityLogService activityLogService) {
        this.transactionService = transactionService;
        this.accountNoteService = accountNoteService;
        this.activityLogService = activityLogService;
    }

    public OperationResult performWireTransfer(Employee actor, int fromAccountId, int toAccountId,
                                            BigDecimal amount, String noteContent, List<String> rawTags) {

        if (actor == null || actor.getStatus() != EmployeeStatus.ACTIVE) {
            throw new UnauthorizedException("Active employee credentials are required.");
        }
        if (noteContent == null || noteContent.isBlank()) {
            throw new ValidationException("A note is required for a wire transfer.");
        }
        
        List<String> tags = accountNoteService.normalizeAndValidateTags(rawTags);

        // PostgreSQL commits first
        boolean transferred;
        try {
            transferred = transactionService.wireTransfer(
                fromAccountId, toAccountId, amount, actor.getEmployeeId());
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
            transferred = false;
        }
        
        if (!transferred) {
            return new OperationResult(false, "Wire transfer failed.", null);
        }

        //MongoDB note and log never roll back Postgres if MongoDB fails
        String warning = null;
        try {
            accountNoteService.createNote(actor, fromAccountId, null, noteContent, tags);
        } catch (DatabaseException e) {
            warning = "Wire transfer completed, but saving the note failed (MongoDB error). Please re-enter the note.";
        }

        boolean logged = activityLogService.logAction(
                actor, ActivityActionType.WIRE_TRANSFER, null, fromAccountId,
                "Wire transfer of $" + amount + " to account " + toAccountId);
        if (!logged) {
            warning = (warning == null ? "" : warning + " ")
                    + "Activity log could not be saved to MongoDB.";
        }

        return new OperationResult(true, "Wire transfer completed successfully.", warning);
    }
}
