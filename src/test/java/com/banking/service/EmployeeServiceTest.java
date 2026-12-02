package com.banking.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.banking.dao.EmployeeDao;
import com.banking.enums.EmployeeStatus;
import com.banking.model.Employee;
import com.banking.service.util.PasswordUtil;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeDao employeeDao;

    private EmployeeService employeeService;

    @BeforeEach
    void setUp() {
        employeeService = new EmployeeService(employeeDao);
    }

    @Test
    void createEmployee_validInput_savesAndReturnsTrue() {
        when(employeeDao.searchByUsername("jdoe")).thenReturn(null);
        when(employeeDao.create(any(Employee.class))).thenReturn(true);

        boolean created = employeeService.createEmployee(
                "Jane", "Doe", "jdoe", "hashedPass",
                "2125550199", "100 Main St", "New York", "NY", "10001");

        assertTrue(created);
        verify(employeeDao).create(any(Employee.class));
    }

    @Test
    void createEmployee_duplicateUsername_throwsIllegalState() {
        when(employeeDao.searchByUsername("jdoe")).thenReturn(new Employee());

        assertThrows(IllegalStateException.class, () -> employeeService.createEmployee(
                "Jane", "Doe", "jdoe", "hashedPass",
                "2125550199", "100 Main St", "New York", "NY", "10001"));

        verify(employeeDao, never()).create(any());
    }

    @Test
    void createEmployee_invalidPhoneStateOrZip_throwsIllegalArgument() {

        assertThrows(IllegalArgumentException.class, () -> employeeService.createEmployee(
                "Jane", "Doe", "jdoe", "hashedPass",
                "123", "100 Main St", "New York", "NY", "10001"));


        assertThrows(IllegalArgumentException.class, () -> employeeService.createEmployee(
                "Jane", "Doe", "jdoe", "hashedPass",
                "2125550199", "100 Main St", "New York", "ny", "10001"));


        assertThrows(IllegalArgumentException.class, () -> employeeService.createEmployee(
                "Jane", "Doe", "jdoe", "hashedPass",
                "2125550199", "100 Main St", "New York", "NY", "1000"));

        verifyNoInteractions(employeeDao);
    }


    @Test
    void login_activeEmployeeWithValidPassword_returnsEmployeeId() {
        String hash = PasswordUtil.hashPassword("Secret123!");
        Employee active = new Employee();
        active.setEmployeeId(7);
        active.setUsername("jdoe");
        active.setPasswordHash(hash);
        active.setStatus(EmployeeStatus.ACTIVE);

        when(employeeDao.searchByUsername("jdoe")).thenReturn(active);

        assertEquals(7, employeeService.login("jdoe", "Secret123!"));
    }

    @Test
    void login_wrongPasswordOrUnknownUser_returnsMinusOne() {
        String hash = PasswordUtil.hashPassword("Secret123!");
        Employee active = new Employee();
        active.setEmployeeId(7);
        active.setPasswordHash(hash);
        active.setStatus(EmployeeStatus.ACTIVE);

        when(employeeDao.searchByUsername("jdoe")).thenReturn(active);
        when(employeeDao.searchByUsername("unknown")).thenReturn(null);

        assertEquals(-1, employeeService.login("jdoe", "WrongPass!"));
        assertEquals(-1, employeeService.login("unknown", "Secret123!"));
    }

    @Test
    void login_terminatedEmployee_returnsMinusOne() {
        String hash = PasswordUtil.hashPassword("Secret123!");
        Employee terminated = new Employee();
        terminated.setEmployeeId(8);
        terminated.setPasswordHash(hash);
        terminated.setStatus(EmployeeStatus.TERMINATED);

        when(employeeDao.searchByUsername("exemp")).thenReturn(terminated);

        assertEquals(-1, employeeService.login("exemp", "Secret123!"));
    }

    @Test
    void updateEmployeeStatus_sameStatus_throwsIllegalState() {
        Employee active = new Employee();
        active.setEmployeeId(7);
        active.setStatus(EmployeeStatus.ACTIVE);
        when(employeeDao.searchById(7)).thenReturn(active);

        assertThrows(IllegalStateException.class, () ->
                employeeService.updateEmployeeStatus(7, EmployeeStatus.ACTIVE));

        verify(employeeDao, never()).updateStatus(anyInt(), any());
    }

    
}