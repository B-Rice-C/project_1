package com.banking.service;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.banking.enums.ActivityActionType;
import com.banking.enums.EmployeeStatus;
import com.banking.exception.DatabaseException;
import com.banking.model.Employee;
import com.banking.model.OperationResult;

@ExtendWith(MockitoExtension.class)
public class EmployeeTransferServiceTest {

    @Mock private AccountService accountService;
    @Mock private TransactionService transactionService;
    @Mock private AccountNoteService accountNoteService;
    @Mock private ActivityLogService activityLogService;

    private EmployeeTransferService employeeTransferService;
    private Employee activeEmployee;

    @BeforeEach
    void setUp() {
        employeeTransferService = new EmployeeTransferService(transactionService, accountNoteService, activityLogService);

        activeEmployee = new Employee();
        activeEmployee.setEmployeeId(1);
        activeEmployee.setStatus(EmployeeStatus.ACTIVE);
    }

    @Test
    void performWireTransfer_whenMongoNoteFails_postgresStaysCommittedAndReturnsWarning() {
        when(accountNoteService.normalizeAndValidateTags(List.of("wire-transfer")))
                .thenReturn(List.of("wire-transfer"));
        when(transactionService.wireTransfer(1, 2, new BigDecimal("500.00"), 1))
                .thenReturn(true);
        when(accountNoteService.createNote(any(), eq(1), isNull(), anyString(), anyList()))
                .thenThrow(new DatabaseException("MongoDB down", new RuntimeException()));
        when(activityLogService.logAction(any(), eq(ActivityActionType.WIRE_TRANSFER), isNull(), eq(1), anyString()))
                .thenReturn(false);

        OperationResult result = employeeTransferService.performWireTransfer(
                activeEmployee, 1, 2, new BigDecimal("500.00"), "Customer wire request", List.of("wire-transfer"));

        assertTrue(result.success());
        assertTrue(result.hasWarning());
        verify(transactionService).wireTransfer(1, 2, new BigDecimal("500.00"), 1);
    }
}