package com.banking.service;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.banking.dao.ActivityLogDao;
import com.banking.enums.ActivityActionType;
import com.banking.enums.EmployeeStatus;
import com.banking.exception.DatabaseException;
import com.banking.exception.UnauthorizedException;
import com.banking.exception.ValidationException;
import com.banking.model.ActivityLog;
import com.banking.model.Employee;

@ExtendWith(MockitoExtension.class)
public class ActivityLogServiceTest {
    
    @Mock 
    private ActivityLogDao activityLogDao;
    private ActivityLogService activityLogService;

    private Employee activeEmployee;
    private Employee terminatedEmployee;

    @BeforeEach
    void setup(){
        activityLogService = new ActivityLogService(activityLogDao);

        activeEmployee = new Employee();
        activeEmployee.setEmployeeId(1);
        activeEmployee.setStatus(EmployeeStatus.ACTIVE);

        terminatedEmployee = new Employee();
        terminatedEmployee.setEmployeeId(2);
        terminatedEmployee.setStatus(EmployeeStatus.TERMINATED);
    }

    
    @Test 
    void logAction_validInput_activeEmployee_saveLog(){
        boolean saved = activityLogService.logAction(
            activeEmployee, 
            ActivityActionType.VIEW_CUSTOMER_ACCOUNTS, 
            10,
            null, 
            "Viewed customer account");

        assertTrue(saved);

        ArgumentCaptor<ActivityLog> captor = ArgumentCaptor.forClass(ActivityLog.class);
        verify(activityLogDao).create(captor.capture());        

        ActivityLog captured = captor.getValue();

        assertEquals(1, captured.getEmployeeId());
        assertEquals(ActivityActionType.VIEW_CUSTOMER_ACCOUNTS, captured.getActionType());
        assertEquals(10, captured.getCustomerId());
        assertEquals(null, captured.getAccountId());
        assertEquals("Viewed customer account", captured.getDetails());
    }

    @Test
    void logAction_terminatedEmployee_throwsUnauthorized(){
        assertThrows(UnauthorizedException.class, () ->
                    activityLogService.logAction(null, ActivityActionType.CREATE_NOTE, 10, null, "Added note"));

        
        assertThrows(UnauthorizedException.class, () ->
                    activityLogService.logAction(terminatedEmployee, ActivityActionType.CREATE_NOTE, 10, null, "Added note"));
                    
        verifyNoInteractions(activityLogDao);
    }

    @Test
    void getLogsAndFilter_nonActiveEmployee_throwsUnauthorized() {
        assertThrows(UnauthorizedException.class, () ->
                activityLogService.getLogsForAccount(terminatedEmployee, 101));

        assertThrows(UnauthorizedException.class, () ->
                activityLogService.filterLogs(null, 1, null, null, null));

        verifyNoInteractions(activityLogDao);
    }


    @Test
    void logAction_missingBothCustomerAndAccountId_throwsValidation() {
        assertThrows(ValidationException.class, () ->
                activityLogService.logAction(activeEmployee, ActivityActionType.VIEW_CUSTOMER_ACCOUNTS, null, null, "Viewed"));

        verifyNoInteractions(activityLogDao);
    }


    @Test
    void logAction_nullActionOrBlankDetails_throwsValidation() {
        assertThrows(ValidationException.class, () ->
                activityLogService.logAction(activeEmployee, null, 5, null, "Details"));

        assertThrows(ValidationException.class, () ->
                activityLogService.logAction(activeEmployee, ActivityActionType.FREEZE_ACCOUNT, null, 101, "   "));

        verifyNoInteractions(activityLogDao);
    }

    @Test
    void filterLogs_startDateAfterEndDate_throwsValidation() {
        Instant start = Instant.parse("2026-11-10T00:00:00Z");
        Instant end = Instant.parse("2026-11-01T00:00:00Z");

        assertThrows(ValidationException.class, () ->
                activityLogService.filterLogs(activeEmployee, null, null, start, end));

        verifyNoInteractions(activityLogDao);
    }

    @Test
    void filterLogs_validFilter_delegatesToDao() {
        ActivityLog expected = new ActivityLog(1, ActivityActionType.WIRE_TRANSFER, 10, 101, "Wire sent");
        when(activityLogDao.findByFilter(1, ActivityActionType.WIRE_TRANSFER, null, null))
                .thenReturn(List.of(expected));

        List<ActivityLog> result = activityLogService.filterLogs(
                activeEmployee, 1, ActivityActionType.WIRE_TRANSFER, null, null);

        assertEquals(1, result.size());
        assertEquals(ActivityActionType.WIRE_TRANSFER, result.get(0).getActionType());
    }

    @Test
    void getLogsForAccount_activeEmployee_returnsLogsFromDao() {
        ActivityLog log1 = new ActivityLog(1, ActivityActionType.FREEZE_ACCOUNT, null, 101, "Account frozen");
        ActivityLog log2 = new ActivityLog(1, ActivityActionType.CREATE_NOTE, null, 101, "Added fraud note");
        when(activityLogDao.findByAccountId(101)).thenReturn(List.of(log1, log2));

        List<ActivityLog> result = activityLogService.getLogsForAccount(activeEmployee, 101);

        assertEquals(2, result.size());
        assertEquals(ActivityActionType.FREEZE_ACCOUNT, result.get(0).getActionType());
        assertEquals(ActivityActionType.CREATE_NOTE, result.get(1).getActionType());
        verify(activityLogDao).findByAccountId(101);
    }

    @Test
    void logAction_whenMongoFails_returnsFalseWithoutThrowing() {
        when(activityLogDao.create(any(ActivityLog.class)))
                .thenThrow(new DatabaseException("MongoDB unreachable", new RuntimeException()));

        boolean saved = activityLogService.logAction(
                activeEmployee, ActivityActionType.WIRE_TRANSFER, 10, 101, "Wire $5000");

        assertFalse(saved);
    }


}
