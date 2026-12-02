package com.banking.service;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import org.mockito.Mock;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.banking.dao.AccountDao;
import com.banking.dao.AccountNoteDao;
import com.banking.enums.ActivityActionType;
import com.banking.enums.EmployeeStatus;
import com.banking.exception.UnauthorizedException;
import com.banking.exception.ValidationException;
import com.banking.model.Account;
import com.banking.model.AccountNote;
import com.banking.model.Employee;

@ExtendWith(MockitoExtension.class)
public class AccountNoteServiceTest {

    @Mock
    private AccountNoteDao accountNoteDao;
    @Mock
    private AccountDao accountDao;
    @Mock
    private ActivityLogService activityLogService;

    private AccountNoteService accountNoteService;
    private Employee activeEmployee;
    private Employee terminatedEmployee;

    @BeforeEach
    void setUp() {
        accountNoteService = new AccountNoteService(accountNoteDao, accountDao, activityLogService);

        activeEmployee = new Employee();
        activeEmployee.setEmployeeId(1);
        activeEmployee.setStatus(EmployeeStatus.ACTIVE);

        terminatedEmployee = new Employee();
        terminatedEmployee.setEmployeeId(2);
        terminatedEmployee.setStatus(EmployeeStatus.TERMINATED);
    }

    @Test
    void normalizeTags_trimsLowercasesHyphenatesAndDeduplicates() {
        List<String> rawTags = List.of(
                " Customer Request ",
                "customer-request",
                "SUSPICIOUS   ACTIVITY",
                "fraud_review"
        );

        List<String> result = accountNoteService.normalizeAndValidateTags(rawTags);

        assertEquals(List.of("customer-request", "suspicious-activity", "fraud-review"), result);
    }

    @Test
    void normalizeTags_rejectsEmptyListAndBlankOrInvalidTags() {
        assertThrows(ValidationException.class, () ->
                accountNoteService.normalizeAndValidateTags(List.of()));

        assertThrows(ValidationException.class, () ->
                accountNoteService.normalizeAndValidateTags(List.of("valid-tag", "   ")));

        assertThrows(ValidationException.class, () ->
                accountNoteService.normalizeAndValidateTags(Arrays.asList("valid-tag", null)));

        assertThrows(ValidationException.class, () ->
                accountNoteService.normalizeAndValidateTags(List.of("bad@tag!")));
    }

    @Test
    void createNote_validInput_normalizesTagsSavesAndLogsAction() {
        when(accountDao.getAccountById(101)).thenReturn(mock(Account.class));
        when(accountNoteDao.create(any(AccountNote.class))).thenAnswer(inv -> {
            AccountNote n = inv.getArgument(0);
            n.setId("6748f1a2c3b4d5e6f7a8b9c0");
            return n;
        });

        AccountNote saved = accountNoteService.createNote(
                activeEmployee,
                101,
                55,
                "  Customer requested large wire.  ",
                List.of(" Wire Transfer ", "customer-request", "WIRE TRANSFER")
        );

        assertEquals("6748f1a2c3b4d5e6f7a8b9c0", saved.getId());
        assertEquals("Customer requested large wire.", saved.getContent());
        assertEquals(List.of("wire-transfer", "customer-request"), saved.getTags());

        verify(activityLogService).logAction(
                eq(activeEmployee),
                eq(ActivityActionType.CREATE_NOTE),
                isNull(),
                eq(101),
                contains("wire-transfer")
        );
    }

    @Test
    void createNote_nonExistentAccountOrBlankContent_throwsValidation() {
        when(accountDao.getAccountById(999)).thenReturn(null);
        assertThrows(ValidationException.class, () ->
                accountNoteService.createNote(activeEmployee, 999, null, "Note", List.of("general")));

        when(accountDao.getAccountById(101)).thenReturn(mock(Account.class));
        assertThrows(ValidationException.class, () ->
                accountNoteService.createNote(activeEmployee, 101, null, "   ", List.of("general")));

        verifyNoInteractions(accountNoteDao);
    }


    @Test
    void noteOperations_nonActiveEmployee_throwsUnauthorized() {
        assertThrows(UnauthorizedException.class, () ->
                accountNoteService.createNote(null, 101, null, "Note", List.of("general")));

        assertThrows(UnauthorizedException.class, () ->
                accountNoteService.getNotesForAccount(terminatedEmployee, 101));

        assertThrows(UnauthorizedException.class, () ->
                accountNoteService.searchNotesByTags(terminatedEmployee, null, List.of("fraud-review"), false));

        verifyNoInteractions(accountNoteDao);
    }

    @Test
void getNotesForAccount_activeEmployee_returnsNotesFromDao() {
    AccountNote note = new AccountNote("1", 101, 1, null, "Called customer", List.of("customer-contact"), Instant.now());
    when(accountNoteDao.findByAccountId(101)).thenReturn(List.of(note));

    List<AccountNote> result = accountNoteService.getNotesForAccount(activeEmployee, 101);

    assertEquals(1, result.size());
    assertEquals("Called customer", result.get(0).getContent());
    verify(accountNoteDao).findByAccountId(101);
}

    @Test
    void filterNotes_normalizesTagAndRejectsInvalidDateRange() {
        Instant start = Instant.parse("2026-11-01T00:00:00Z");
        Instant end = Instant.parse("2026-11-10T00:00:00Z");

        accountNoteService.filterNotes(activeEmployee, 101, 1, " Fraud Review ", start, end);
        verify(accountNoteDao).findByFilter(101, 1, "fraud-review", start, end);

        assertThrows(ValidationException.class, () ->
                accountNoteService.filterNotes(activeEmployee, 101, 1, null, end, start));
    }

    @Test
    void getAvailableTags_mergesSuggestedAndExistingWithoutDuplicates() {
        when(accountNoteDao.findAllDistinctTags())
                .thenReturn(List.of("wire-transfer", "custom-audit-tag"));

        List<String> available = accountNoteService.getAvailableTags(activeEmployee);

        assertTrue(available.contains("wire-transfer"));
        assertTrue(available.contains("custom-audit-tag"));
        assertEquals(1, available.stream().filter("wire-transfer"::equals).count());
    }

    @Test
    void searchNotesByTags_singleAccount_usesAnyAndAllWithNormalizedTags() {
        accountNoteService.searchNotesByTags(activeEmployee, 101, List.of(" Fraud Review "), false);
        verify(accountNoteDao).findByAccountIdAndAnyTags(101, List.of("fraud-review"));

        accountNoteService.searchNotesByTags(activeEmployee, 101, List.of("Wire Transfer", "Customer Request"), true);
        verify(accountNoteDao).findByAccountIdAndAllTags(101, List.of("wire-transfer", "customer-request"));
    }

    @Test
    void searchNotesByTags_allAccounts_usesAnyAndAllWithNormalizedTags() {
        accountNoteService.searchNotesByTags(activeEmployee, null, List.of("Suspicious Activity"), false);
        verify(accountNoteDao).findByAnyTags(List.of("suspicious-activity"));

        accountNoteService.searchNotesByTags(activeEmployee, null, List.of("wire-transfer", "fraud-review"), true);
        verify(accountNoteDao).findByAllTags(List.of("wire-transfer", "fraud-review"));
    }

    @Test
    void getAccountsWithOpenSuspiciousFlags_handlesUnresolvedResolvedAndReflagged() {
        Instant day1 = Instant.parse("2026-11-01T10:00:00Z");
        Instant day2 = Instant.parse("2026-11-02T10:00:00Z");
        Instant day3 = Instant.parse("2026-11-03T10:00:00Z");

        // Account 10: flagged on day 1, never resolved -> OPEN
        AccountNote a10Flag = new AccountNote("1", 10, 1, null, "Odd transfer", List.of("suspicious-activity"), day1);

        // Account 20: flagged on day 1, resolved on day 2 -> CLOSED
        AccountNote a20Flag = new AccountNote("2", 20, 1, null, "Odd login", List.of("suspicious-activity"), day1);
        AccountNote a20Resolved = new AccountNote("3", 20, 1, null, "Verified with customer", List.of("resolved"), day2);

        // Account 30: flagged day 1, resolved day 2, re-flagged day 3 -> OPEN
        AccountNote a30Flag1 = new AccountNote("4", 30, 1, null, "First flag", List.of("suspicious-activity"), day1);
        AccountNote a30Resolved = new AccountNote("5", 30, 1, null, "Cleared", List.of("resolved"), day2);
        AccountNote a30Flag2 = new AccountNote("6", 30, 1, null, "Second flag", List.of("suspicious-activity"), day3);

        when(accountNoteDao.findByAnyTags(List.of("suspicious-activity", "resolved")))
                .thenReturn(List.of(a10Flag, a20Flag, a20Resolved, a30Flag1, a30Resolved, a30Flag2));

        List<Integer> openAccounts = accountNoteService.getAccountsWithOpenSuspiciousFlags(activeEmployee);

        assertEquals(List.of(30, 10), openAccounts);
    }
}