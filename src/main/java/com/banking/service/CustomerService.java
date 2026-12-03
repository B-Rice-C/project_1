package com.banking.service;

import java.util.List;

import com.banking.dao.CustomerDao;
import com.banking.enums.CustomerStatus;
import com.banking.model.Customer;
import com.banking.service.util.PasswordUtil;
import com.banking.service.util.ValidationUtil;

public class CustomerService {

    private final CustomerDao customerDao;

    public CustomerService(CustomerDao customerDao) {
        this.customerDao = customerDao;
    }

    // ********************
    // Create Customer
    // ********************

    public boolean createCustomer(String firstName, String lastName,
            String username, String password, String phone,
            String streetAddress, String city, String state, String zipCode) {

        Customer customer = new Customer(
                firstName,
                lastName,
                username,
                null,
                phone,
                streetAddress,
                city,
                state,
                zipCode);

        validateProfile(customer);

        ValidationUtil.validateRequired(username, "Username");
        ValidationUtil.validateRequired(password, "Password");

        if (customerDao.searchByUsername(username) != null)
            throw new IllegalStateException("Failed - Username is already taken.");

        customer.setPasswordHash(PasswordUtil.hashPassword(password));

        return customerDao.create(customer);
    }

    // ********************
    // Get Customer/s
    // ********************

    public Customer getCustomerById(int customerId) {

        ValidationUtil.validateId(customerId, "customer");

        return customerDao.searchById(customerId);
    }

    public Customer getCustomerByUsername(String username) {

        ValidationUtil.validateRequired(username, "Username");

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

    ValidationUtil.validateRequired(customer.getFirstName(), "First name");
    ValidationUtil.validateRequired(customer.getLastName(), "Last name");
    ValidationUtil.validatePhone(customer.getPhone());
    ValidationUtil.validateRequired(customer.getStreetAddress(), "Street address");
    ValidationUtil.validateRequired(customer.getCity(), "City");
    ValidationUtil.validateState(customer.getState());
    ValidationUtil.validateZipCode(customer.getZipCode());
    }
}