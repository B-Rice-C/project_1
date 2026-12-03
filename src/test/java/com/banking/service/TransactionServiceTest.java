package com.banking.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.banking.dao.AccountDao;
import com.banking.dao.TransactionDao;
import com.banking.model.Account;
import com.banking.model.Transaction;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private AccountDao accountDao;
    @Mock
    private TransactionDao transactionDao;

    private TransactionService transactionService;

    @BeforeEach
    void setUp() {
        transactionService = new TransactionService(accountDao, transactionDao);
    }

    private Account mockAccount(String status, String balance) {
        return new Account(
            1,
            1,
            "100000001",
            "CHECKING",
            new BigDecimal(balance),
            status,
            null
        );
    }


    @Test
    void deposit_validActiveAccount_createsTransaction() {
        when(accountDao.getAccountById(1)).thenReturn(mockAccount("ACTIVE", "100.00"));
        when(transactionDao.createTransaction(any(Transaction.class))).thenReturn(true);

        assertTrue(transactionService.deposit(1, new BigDecimal("50.00")));
        verify(transactionDao).createTransaction(any(Transaction.class));
    }

    @Test
    void deposit_zeroNegativeOrTooManyDecimals_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () ->
                transactionService.deposit(1, BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () ->
                transactionService.deposit(1, new BigDecimal("-10.00")));
        assertThrows(IllegalArgumentException.class, () ->
                transactionService.deposit(1, new BigDecimal("10.123")));

        verifyNoInteractions(transactionDao);
    }

    @Test
    void withdraw_insufficientFunds_throwsIllegalState() {
        when(accountDao.getAccountById(1)).thenReturn(mockAccount("ACTIVE", "40.00"));

        assertThrows(IllegalStateException.class, () ->
                transactionService.withdraw(1, new BigDecimal("50.00")));

        verifyNoInteractions(transactionDao);
    }

    @Test
    void withdraw_frozenOrClosedAccount_throwsIllegalState() {
        when(accountDao.getAccountById(1)).thenReturn(mockAccount("FROZEN", "500.00"));
        when(accountDao.getAccountById(2)).thenReturn(mockAccount("CLOSED", "500.00"));

        assertThrows(IllegalStateException.class, () ->
                transactionService.withdraw(1, new BigDecimal("20.00")));
        assertThrows(IllegalStateException.class, () ->
                transactionService.withdraw(2, new BigDecimal("20.00")));

        verifyNoInteractions(transactionDao);
    }


    @Test
    void transfer_validAccounts_createsPairedTransactions() {
        when(accountDao.getAccountById(1)).thenReturn(mockAccount("ACTIVE", "300.00"));
        when(accountDao.getAccountById(2)).thenReturn(mockAccount("ACTIVE", "100.00"));
        when(transactionDao.createTransaction(any(Transaction.class), any(Transaction.class)))
                .thenReturn(true);

        assertTrue(transactionService.transfer(1, 2, new BigDecimal("150.00")));
        verify(transactionDao).createTransaction(any(Transaction.class), any(Transaction.class));
    }

    @Test
    void transfer_sameAccountOrOverdraft_throwsException() {
        assertThrows(IllegalArgumentException.class, () ->
                transactionService.transfer(1, 1, new BigDecimal("25.00")));

        when(accountDao.getAccountById(1)).thenReturn(mockAccount("ACTIVE", "20.00"));
        when(accountDao.getAccountById(2)).thenReturn(mockAccount("ACTIVE", "100.00"));
        assertThrows(IllegalStateException.class, () ->
                transactionService.transfer(1, 2, new BigDecimal("50.00")));

        verifyNoInteractions(transactionDao);
    }

    @Test
    void wireTransfer_invalidEmployeeId_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () ->
                transactionService.wireTransfer(1, 2, new BigDecimal("100.00"), 0));

        verifyNoInteractions(transactionDao);
    }

    @Test
    void wireTransfer_validEmployeeAndAccounts_createsPairedTransactions() {
        when(accountDao.getAccountById(1)).thenReturn(mockAccount("ACTIVE", "1000.00"));
        when(accountDao.getAccountById(2)).thenReturn(mockAccount("ACTIVE", "200.00"));
        when(transactionDao.createTransaction(any(Transaction.class), any(Transaction.class)))
                .thenReturn(true);

        assertTrue(transactionService.wireTransfer(1, 2, new BigDecimal("500.00"), 3));
        verify(transactionDao).createTransaction(any(Transaction.class), any(Transaction.class));
    }

    @Test
    void getTransactionsByDateAndType_invalidInputs_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () ->
                transactionService.getTransactionsByDate(
                        1, LocalDate.of(2026, 11, 10), LocalDate.of(2026, 11, 1)));

        assertThrows(IllegalArgumentException.class, () ->
                transactionService.getTransactionsByType(1, "INVALID_TYPE"));

        verifyNoInteractions(transactionDao);
    }

    @Test
    void getTransactionsByAccountId_validId_returnsTransactionsFromDao() {
        Transaction tx = new Transaction(1, "DEPOSIT", new BigDecimal("100.00"), new BigDecimal("100.00"));
        when(transactionDao.getTransactionsByAccountId(1)).thenReturn(List.of(tx));

        List<Transaction> result = transactionService.getTransactionsByAccountId(1);

        assertEquals(1, result.size());
        assertEquals("DEPOSIT", result.get(0).getTransactionType());
        verify(transactionDao).getTransactionsByAccountId(1);
    }

    @Test
    void getTransactionsByDate_validDateRange_returnsTransactionsFromDao() {
        LocalDate start = LocalDate.of(2026, 11, 1);
        LocalDate end = LocalDate.of(2026, 11, 30);
        Transaction tx = new Transaction(1, "WITHDRAWAL", new BigDecimal("50.00"), new BigDecimal("50.00"));

        when(transactionDao.getTransactionsByDate(1, start, end)).thenReturn(List.of(tx));

        List<Transaction> result = transactionService.getTransactionsByDate(1, start, end);

        assertEquals(1, result.size());
        assertEquals(new BigDecimal("50.00"), result.get(0).getAmount());
        verify(transactionDao).getTransactionsByDate(1, start, end);
    }

    @Test
    void getTransactionsByType_validTypeWithWhitespace_trimsAndDelegatesToDao() {
        Transaction tx = new Transaction(1, "WIRE_OUT", new BigDecimal("500.00"), new BigDecimal("500.00"));
        when(transactionDao.getTransactionsByType(1, "WIRE_OUT")).thenReturn(List.of(tx));

        List<Transaction> result = transactionService.getTransactionsByType(1, "  WIRE_OUT  ");

        assertEquals(1, result.size());
        verify(transactionDao).getTransactionsByType(1, "WIRE_OUT");
    }
}