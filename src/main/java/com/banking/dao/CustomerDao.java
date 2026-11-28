package com.banking.dao;

import java.util.List;

import com.banking.enums.CustomerStatus;
import com.banking.model.Customer;

public interface CustomerDao {
    Customer searchByUsername(String username);
    Customer searchById(int customerId);
    List<Customer> selectAll();

    boolean create(Customer customer);
    Customer updateProfile(Customer customer);
    boolean updateStatus(int customerId, CustomerStatus status);
}