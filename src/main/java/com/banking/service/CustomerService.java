package com.banking.service;

import java.util.List;

import com.banking.dao.CustomerDao;
import com.banking.enums.CustomerStatus;
import com.banking.model.Customer;
import com.banking.service.util.PasswordUtil;

public class CustomerService {

    private final CustomerDao customerDao;

    public CustomerService(CustomerDao customerDao) {
        this.customerDao = customerDao;
    }

    // ********************
    // Create Customer
    // ********************

    // TODO Hashed passwords - don't know the best way to handle this yet
    public boolean createCustomer(String firstName, String lastName,
            String username, String passwordHash, String phone,
            String streetAddress, String city, String state, String zipCode) {

        Customer customer = new Customer(
                0,
                firstName,
                lastName,
                username,
                passwordHash,
                phone,
                streetAddress,
                city,
                state,
                zipCode,
                null,
                null);

        validateProfile(customer);

        if (username == null || username.isBlank())
            throw new IllegalArgumentException("Failed - Username is required.");

        if (passwordHash == null || passwordHash.isBlank())
            throw new IllegalArgumentException("Failed - Password is required.");

        if (customerDao.searchByUsername(username) != null)
            throw new IllegalStateException("Failed - Username is already taken.");

        return customerDao.create(customer);
    }

    // ********************
    // Get Customer/s
    // ********************

    public Customer getCustomerById(int customerId) {

        if (customerId <= 0)
            throw new IllegalArgumentException("Failed - Invalid customer ID.");

        return customerDao.searchById(customerId);
    }

    public Customer getCustomerByUsername(String username) {

        if (username == null || username.isBlank())
            throw new IllegalArgumentException("Failed - Username is required.");

        return customerDao.searchByUsername(username);
    }

    public List<Customer> getAllCustomers() {
        return customerDao.selectAll();
    }

    // ********************
    // Update Customer
    // ********************

    public Customer updateCustomerProfile(Customer customer) {

        if (customer == null)
            throw new IllegalArgumentException("Failed - Customer is required.");

        if (getCustomerById(customer.getCustomerId()) == null)
            throw new IllegalStateException("Failed - Customer not found.");

        validateProfile(customer);

        return customerDao.updateProfile(customer);
    }

    public boolean updateCustomerStatus(int customerId, CustomerStatus status) {

        if (status == null)
            throw new IllegalArgumentException("Failed - Customer status is required.");

        Customer customer = getCustomerById(customerId);

        if (customer == null)
            throw new IllegalStateException("Failed - Customer not found.");

        if (status == customer.getStatus())
            throw new IllegalStateException("Failed - Customer already has this status.");

        return customerDao.updateStatus(customerId, status);
    }

    // ********************
    // Login
    // ********************

    public int login(String username, String password) {

        Customer customer = customerDao.searchByUsername(username);

        if (customer == null)
            return -1;

        if (!PasswordUtil.verifyPassword(password, customer.getPasswordHash()))
            return -1;

        if (customer.getStatus() != CustomerStatus.ACTIVE)
            return -1;

        return customer.getCustomerId();
    }

    // ********************
    // Shared
    // ********************

    private void validateProfile(Customer customer) {

        if (customer.getFirstName() == null || customer.getFirstName().isBlank())
            throw new IllegalArgumentException("Failed - First name is required.");

        if (customer.getLastName() == null || customer.getLastName().isBlank())
            throw new IllegalArgumentException("Failed - Last name is required.");

        if (customer.getPhone() == null || customer.getPhone().isBlank())
            throw new IllegalArgumentException("Failed - Phone number is required.");

        if (!customer.getPhone().matches("[0-9]{10}"))
            throw new IllegalArgumentException("Failed - Phone number must be 10 digits.");

        if (customer.getStreetAddress() == null || customer.getStreetAddress().isBlank())
            throw new IllegalArgumentException("Failed - Street address is required.");

        if (customer.getCity() == null || customer.getCity().isBlank())
            throw new IllegalArgumentException("Failed - City is required.");

        if (customer.getState() == null || customer.getState().isBlank())
            throw new IllegalArgumentException("Failed - State is required.");

        if (!customer.getState().matches("[A-Z]{2}"))
            throw new IllegalArgumentException("Failed - State must be a two letter abbreviation.");

        if (customer.getZipCode() == null || customer.getZipCode().isBlank())
            throw new IllegalArgumentException("Failed - ZIP code is required.");

        if (!customer.getZipCode().matches("[0-9]{5}"))
            throw new IllegalArgumentException("Failed - ZIP code must be 5 digits.");
    }
}