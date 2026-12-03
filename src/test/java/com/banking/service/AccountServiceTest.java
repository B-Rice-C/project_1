package com.banking.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.banking.dao.AccountDao;
import com.banking.model.Account;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountDao accountDao;

    @InjectMocks
    private AccountService accountService;

    private final Account account = new Account(
            1, 1, "123456", "CHECKING", BigDecimal.ZERO, "ACTIVE", null);

    // **************
    // Create Account
    // **************

    @ParameterizedTest
    @ValueSource(strings = { "CHECKING", "SAVINGS" })
    void testCreateAccount(String type) {
        Account saved = new Account(
                1, 1, "123456", type, BigDecimal.ZERO, "ACTIVE", null);
        when(accountDao.createAccount(any(Account.class))).thenReturn(saved);

        assertEquals(saved, accountService.createAccount(1, type));
        verify(accountDao).createAccount(any(Account.class));
    }

    @ParameterizedTest
    @CsvSource({ "1, OTHER", "0, CHECKING", "1, " })
    void testCreateInvalidAccount(int customerId, String type) {
        assertThrows(IllegalArgumentException.class, () -> accountService.createAccount(customerId, type));
        verify(accountDao, never()).createAccount(any(Account.class));
    }

    // ***********
    // Get Account
    // ***********

    @Test
    void testGetAccountById() {
        when(accountDao.getAccountById(1)).thenReturn(account);
        assertEquals(account, accountService.getAccountById(1));
    }

    @Test
    void testGetAccountByInvalidId() {
        assertThrows(IllegalArgumentException.class, () -> accountService.getAccountById(0));
        verify(accountDao, never()).getAccountById(anyInt());
    }

    @Test
    void testGetAccountNotFound() {
        assertNull(accountService.getAccountById(1));
    }

    @Test
    void testGetAccountByNumber() {
        when(accountDao.getAccountByNumber("123456")).thenReturn(account);
        assertEquals(account, accountService.getAccountByNumber(" 123456 "));
        verify(accountDao).getAccountByNumber("123456");
    }

    @ParameterizedTest
    @ValueSource(strings = { "", " ", "abc", "123a" })
    void testGetAccountByInvalidNumber(String number) {
        assertThrows(IllegalArgumentException.class, () -> accountService.getAccountByNumber(number));
    }

    @Test
    void testGetAccountsByCustomerId() {
        when(accountDao.getAccountsByCustomerId(1)).thenReturn(List.of(account));
        assertEquals(List.of(account), accountService.getAccountsByCustomerId(1));
    }

    @Test
    void testGetAccountsByInvalidCustomerId() {
        assertThrows(IllegalArgumentException.class, () -> accountService.getAccountsByCustomerId(0));
    }

    @Test
    void testGetAllAccounts() {
        when(accountDao.getAllAccounts()).thenReturn(List.of(account));
        assertEquals(List.of(account), accountService.getAllAccounts());
    }

    // *********************
    // Update Account Status
    // *********************

    @ParameterizedTest
    @CsvSource({
            "ACTIVE, CLOSED",
            "ACTIVE, FROZEN",
            "FROZEN, ACTIVE"
    })
    void testUpdateAccountStatus(String currentStatus, String newStatus) {
        account.setStatus(currentStatus);
        when(accountDao.getAccountById(1)).thenReturn(account);
        when(accountDao.updateAccountStatus(1, newStatus)).thenReturn(true);

        assertTrue(updateStatus(newStatus));
        verify(accountDao).updateAccountStatus(1, newStatus);
    }

    @ParameterizedTest
    @ValueSource(strings = { "CLOSED", "FROZEN", "ACTIVE" })
    void testUpdateMissingAccount(String newStatus) {
        assertThrows(IllegalStateException.class, () -> updateStatus(newStatus));
        verify(accountDao, never()).updateAccountStatus(anyInt(), anyString());
    }

    @ParameterizedTest
    @CsvSource({
            "CLOSED, CLOSED",
            "FROZEN, CLOSED",
            "CLOSED, FROZEN",
            "FROZEN, FROZEN",
            "CLOSED, ACTIVE",
            "ACTIVE, ACTIVE"
    })
    void testUpdateInvalidStatus(String currentStatus, String newStatus) {
        account.setStatus(currentStatus);
        when(accountDao.getAccountById(1)).thenReturn(account);

        assertThrows(IllegalStateException.class, () -> updateStatus(newStatus));
        verify(accountDao, never()).updateAccountStatus(anyInt(), anyString());
    }

    @Test
    void testCloseAccountWithBalance() {
        account.setBalance(new BigDecimal("100.00"));
        when(accountDao.getAccountById(1)).thenReturn(account);

        assertThrows(IllegalStateException.class, () -> accountService.closeAccount(1));
        verify(accountDao, never()).updateAccountStatus(anyInt(), anyString());
    }

    @Test
    void testFreezeAccountDaoFailure() {
        when(accountDao.getAccountById(1)).thenReturn(account);
        assertFalse(accountService.freezeAccount(1));
        verify(accountDao).updateAccountStatus(1, "FROZEN");
    }

    // *************
    // Helper Method
    // *************

    private boolean updateStatus(String status) {
        return switch (status) {
            case "CLOSED" -> accountService.closeAccount(1);
            case "FROZEN" -> accountService.freezeAccount(1);
            case "ACTIVE" -> accountService.unfreezeAccount(1);
            default -> throw new IllegalArgumentException("Invalid status.");
        };
    }
}