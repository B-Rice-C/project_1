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

import com.banking.dao.CustomerDao;
import com.banking.enums.CustomerStatus;
import com.banking.exception.DatabaseException;
import com.banking.model.Customer;
import com.banking.service.util.PasswordUtil;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerDao customerDao;

    @InjectMocks
    private CustomerService customerService;

    private static final String PASSWORD_HASH = PasswordUtil.hashPassword("password123");

    private final Customer person = new Customer(
            1, "Brice", "Creager", "Brice", PASSWORD_HASH,
            "9378675309", "123 Main St", "Urbana", "OH",
            "43078", CustomerStatus.ACTIVE, null);

    // ***************
    // Create Customer
    // ***************

    @Test
    void testCreateCustomer() {
        when(customerDao.create(any(Customer.class))).thenReturn(true);

        assertTrue(customerService.createCustomer("Brice", "Creager", "Brice",
                "password123", "9378675309", "123 Main St", "Urbana", "OH", "43078"));
        verify(customerDao).create(any(Customer.class));
    }

    @Test
    void testCreateDuplicateUsername() {
        when(customerDao.searchByUsername("Brice")).thenReturn(person);

        assertThrows(IllegalStateException.class, () ->
                customerService.createCustomer("Brice", "Creager", "Brice",
                        "password123", "9378675309", "123 Main St", "Urbana", "OH", "43078"));
        verify(customerDao, never()).create(any(Customer.class));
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
    void testCreateInvalidCustomer(String firstName, String lastName,
            String username, String password, String phone, String street,
            String city, String state, String zip) {

        assertThrows(IllegalArgumentException.class, () ->
                customerService.createCustomer(firstName, lastName,
                        username, password, phone, street, city, state, zip));
        verify(customerDao, never()).create(any(Customer.class));
    }

    // **************
    // Customer Login
    // **************

    @ParameterizedTest
    @CsvSource({
        "password123, 1",
        "wrongPassword, -1"
    })
    void testLogin(String password, int expected) {
        when(customerDao.searchByUsername("Brice")).thenReturn(person);
        assertEquals(expected, customerService.login("Brice", password));
    }

    @Test
    void testLoginUnknownUsername() {
        assertEquals(-1, customerService.login("unknown", "password123"));
    }

    @Test
    void testLoginInactive() {
        person.setStatus(CustomerStatus.CLOSED);
        when(customerDao.searchByUsername("Brice")).thenReturn(person);
        assertEquals(-1, customerService.login("Brice", "password123"));
    }

    // ************
    // Get Customer
    // ************

    @Test
    void testGetById() {
        when(customerDao.searchById(1)).thenReturn(person);
        assertEquals(person, customerService.getCustomerById(1));
    }

    @Test
    void testGetByInvalidId() {
        assertThrows(IllegalArgumentException.class, () ->
                customerService.getCustomerById(0));
        verify(customerDao, never()).searchById(anyInt());
    }

    @Test
    void testGetByUsername() {
        when(customerDao.searchByUsername("Brice")).thenReturn(person);
        assertEquals(person, customerService.getCustomerByUsername("Brice"));
    }

    @Test
    void testGetByBlankUsername() {
        assertThrows(IllegalArgumentException.class, () ->
                customerService.getCustomerByUsername(""));
    }

    @Test
    void testGetAll() {
        when(customerDao.selectAll()).thenReturn(List.of(person));
        assertEquals(List.of(person), customerService.getAllCustomers());
    }

    // **************
    // Update Profile
    // **************

    @Test
    void testUpdateProfile() {
        person.setCity("Columbus");
        when(customerDao.searchById(1)).thenReturn(person);
        when(customerDao.updateProfile(person)).thenReturn(person);

        assertEquals(person, customerService.updateCustomerProfile(person));
        verify(customerDao).updateProfile(person);
    }

    @Test
    void testUpdateInvalidProfile() {
        person.setPhone("123");
        when(customerDao.searchById(1)).thenReturn(person);

        assertThrows(IllegalArgumentException.class, () ->
                customerService.updateCustomerProfile(person));
        verify(customerDao, never()).updateProfile(any(Customer.class));
    }

    @Test
    void testUpdateMissingProfile() {
        assertThrows(IllegalStateException.class, () ->
                customerService.updateCustomerProfile(person));
        verify(customerDao, never()).updateProfile(any(Customer.class));
    }

    @Test
    void testUpdateNullProfile() {
        assertThrows(IllegalArgumentException.class, () ->
                customerService.updateCustomerProfile(null));
    }

    // *************
    // Update Status
    // *************

    @Test
    void testUpdateStatus() {
        when(customerDao.searchById(1)).thenReturn(person);
        when(customerDao.updateStatus(1, CustomerStatus.CLOSED)).thenReturn(true);

        assertTrue(customerService.updateCustomerStatus(1, CustomerStatus.CLOSED));
        verify(customerDao).updateStatus(1, CustomerStatus.CLOSED);
    }

    @Test
    void testUpdateSameStatus() {
        when(customerDao.searchById(1)).thenReturn(person);

        assertThrows(IllegalStateException.class, () ->
                customerService.updateCustomerStatus(1, CustomerStatus.ACTIVE));
        verify(customerDao, never()).updateStatus(anyInt(), any(CustomerStatus.class));
    }

    @Test
    void testUpdateNullStatus() {
        assertThrows(IllegalArgumentException.class, () ->
                customerService.updateCustomerStatus(1, null));
    }

    @Test
    void testUpdateMissingStatusRecord() {
        assertThrows(IllegalStateException.class, () ->
                customerService.updateCustomerStatus(1, CustomerStatus.CLOSED));
    }

    // ******************
    // Database Exception
    // ******************

    @Test
    void testDatabaseException() {
        when(customerDao.searchById(1)).thenThrow(
                new DatabaseException("Database unavailable."));

        assertThrows(DatabaseException.class, () ->
                customerService.getCustomerById(1));
    }
}