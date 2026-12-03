package com.banking.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import com.banking.dao.EmployeeDao;
import com.banking.enums.EmployeeStatus;
import com.banking.exception.DatabaseException;
import com.banking.model.Employee;
import com.banking.service.util.PasswordUtil;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeDao employeeDao;

    @InjectMocks
    private EmployeeService employeeService;

    private static final String PASSWORD_HASH = PasswordUtil.hashPassword("password123");

    private final Employee person = new Employee(
            1, "Brice", "Creager", "Brice", PASSWORD_HASH,
            "9378675309", "123 Main St", "Urbana", "OH",
            "43078", EmployeeStatus.ACTIVE, null);

    // ***************
    // Create Employee
    // ***************

    @Test
    void testCreateEmployee() {
        when(employeeDao.create(any(Employee.class))).thenReturn(true);

        assertTrue(employeeService.createEmployee("Brice", "Creager", "Brice",
                PASSWORD_HASH, "9378675309", "123 Main St", "Urbana", "OH", "43078"));
        verify(employeeDao).create(any(Employee.class));
    }

    @Test
    void testCreateDuplicateUsername() {
        when(employeeDao.searchByUsername("Brice")).thenReturn(person);

        assertThrows(IllegalStateException.class, () ->
                employeeService.createEmployee("Brice", "Creager", "Brice",
                        PASSWORD_HASH, "9378675309", "123 Main St", "Urbana", "OH", "43078"));
        verify(employeeDao, never()).create(any(Employee.class));
    }

    @ParameterizedTest
    @CsvSource({
        "'', Creager, Brice, password123, 9378675309, 123 Main St, Urbana, OH, 43078",
        "' ', Creager, Brice, password123, 9378675309, 123 Main St, Urbana, OH, 43078",
        "Brice, '', Brice, password123, 9378675309, 123 Main St, Urbana, OH, 43078",
        "Brice, ' ', Brice, password123, 9378675309, 123 Main St, Urbana, OH, 43078",
        "Brice, Creager, '', password123, 9378675309, 123 Main St, Urbana, OH, 43078",
        "Brice, Creager, ' ', password123, 9378675309, 123 Main St, Urbana, OH, 43078",
        "Brice, Creager, Brice, , 9378675309, 123 Main St, Urbana, OH, 43078",
        "Brice, Creager, Brice, password123, '', 123 Main St, Urbana, OH, 43078",
        "Brice, Creager, Brice, password123, 123, 123 Main St, Urbana, OH, 43078",
        "Brice, Creager, Brice, password123, abcdefghij, 123 Main St, Urbana, OH, 43078",
        "Brice, Creager, Brice, password123, 9378675309, '', Urbana, OH, 43078",
        "Brice, Creager, Brice, password123, 9378675309, ' ', Urbana, OH, 43078",
        "Brice, Creager, Brice, password123, 9378675309, 123 Main St, '', OH, 43078",
        "Brice, Creager, Brice, password123, 9378675309, 123 Main St, ' ', OH, 43078",
        "Brice, Creager, Brice, password123, 9378675309, 123 Main St, Urbana, '', 43078",
        "Brice, Creager, Brice, password123, 9378675309, 123 Main St, Urbana, Ohio, 43078",
        "Brice, Creager, Brice, password123, 9378675309, 123 Main St, Urbana, oh, 43078",
        "Brice, Creager, Brice, password123, 9378675309, 123 Main St, Urbana, OH, ''",
        "Brice, Creager, Brice, password123, 9378675309, 123 Main St, Urbana, OH, 123",
        "Brice, Creager, Brice, password123, 9378675309, 123 Main St, Urbana, OH, abcde"
    })
    void testCreateInvalidEmployee(String firstName, String lastName,
            String username, String password, String phone, String street,
            String city, String state, String zip) {

        assertThrows(IllegalArgumentException.class, () ->
                employeeService.createEmployee(firstName, lastName,
                        username, password, phone, street, city, state, zip));
        verify(employeeDao, never()).create(any(Employee.class));
    }

    // **************
    // Employee Login
    // **************

    @ParameterizedTest
    @CsvSource({
        "password123, 1",
        "wrongPassword, -1"
    })
    void testLogin(String password, int expected) {
        when(employeeDao.searchByUsername("Brice")).thenReturn(person);
        assertEquals(expected, employeeService.login("Brice", password));
    }

    @Test
    void testLoginUnknownUsername() {
        assertEquals(-1, employeeService.login("unknown", "password123"));
    }

    @Test
    void testLoginInactive() {
        person.setStatus(EmployeeStatus.TERMINATED);
        when(employeeDao.searchByUsername("Brice")).thenReturn(person);
        assertEquals(-1, employeeService.login("Brice", "password123"));
    }

    // ************
    // Get Employee
    // ************

    @Test
    void testGetById() {
        when(employeeDao.searchById(1)).thenReturn(person);
        assertEquals(person, employeeService.getEmployeeById(1));
    }

    @Test
    void testGetByInvalidId() {
        assertThrows(IllegalArgumentException.class, () ->
                employeeService.getEmployeeById(0));
        verify(employeeDao, never()).searchById(anyInt());
    }

    @Test
    void testGetByUsername() {
        when(employeeDao.searchByUsername("Brice")).thenReturn(person);
        assertEquals(person, employeeService.getEmployeeByUsername("Brice"));
    }

    @Test
    void testGetByBlankUsername() {
        assertThrows(IllegalArgumentException.class, () ->
                employeeService.getEmployeeByUsername(""));
    }

    @Test
    void testGetAll() {
        when(employeeDao.selectAll()).thenReturn(List.of(person));
        assertEquals(List.of(person), employeeService.getAllEmployees());
    }

    // **************
    // Update Profile
    // **************

    @Test
    void testUpdateProfile() {
        person.setCity("Columbus");
        when(employeeDao.searchById(1)).thenReturn(person);
        when(employeeDao.updateProfile(person)).thenReturn(person);

        assertEquals(person, employeeService.updateEmployeeProfile(person));
        verify(employeeDao).updateProfile(person);
    }

    @Test
    void testUpdateInvalidProfile() {
        person.setPhone("123");
        when(employeeDao.searchById(1)).thenReturn(person);

        assertThrows(IllegalArgumentException.class, () ->
                employeeService.updateEmployeeProfile(person));
        verify(employeeDao, never()).updateProfile(any(Employee.class));
    }

    @Test
    void testUpdateMissingProfile() {
        assertThrows(IllegalStateException.class, () ->
                employeeService.updateEmployeeProfile(person));
        verify(employeeDao, never()).updateProfile(any(Employee.class));
    }

    @Test
    void testUpdateNullProfile() {
        assertThrows(IllegalArgumentException.class, () ->
                employeeService.updateEmployeeProfile(null));
    }

    // *************
    // Update Status
    // *************

    @Test
    void testUpdateStatus() {
        when(employeeDao.searchById(1)).thenReturn(person);
        when(employeeDao.updateStatus(1, EmployeeStatus.TERMINATED)).thenReturn(true);

        assertTrue(employeeService.updateEmployeeStatus(1, EmployeeStatus.TERMINATED));
        verify(employeeDao).updateStatus(1, EmployeeStatus.TERMINATED);
    }

    @Test
    void testUpdateSameStatus() {
        when(employeeDao.searchById(1)).thenReturn(person);

        assertThrows(IllegalStateException.class, () ->
                employeeService.updateEmployeeStatus(1, EmployeeStatus.ACTIVE));
        verify(employeeDao, never()).updateStatus(anyInt(), any(EmployeeStatus.class));
    }

    @Test
    void testUpdateNullStatus() {
        assertThrows(IllegalArgumentException.class, () ->
                employeeService.updateEmployeeStatus(1, null));
    }

    @Test
    void testUpdateMissingStatusRecord() {
        assertThrows(IllegalStateException.class, () ->
                employeeService.updateEmployeeStatus(1, EmployeeStatus.TERMINATED));
    }

    // ******************
    // Database Exception
    // ******************

    @Test
    void testDatabaseException() {
        when(employeeDao.searchById(1)).thenThrow(
                new DatabaseException("Database unavailable."));

        assertThrows(DatabaseException.class, () ->
                employeeService.getEmployeeById(1));
    }
}