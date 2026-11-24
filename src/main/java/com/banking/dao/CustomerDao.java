package com.banking.dao;

import java.util.List;

import com.banking.model.Customer;

public interface CustomerDao {
    public Customer selectCustomerByName(String name);
    public List<Customer> selectAllCustomers();

    public Boolean insertIntoCustomer(Customer customer);
    public Boolean updateCustomberByName(String name, Customer Customer);
    public Boolean deleteCustomerByName(String name);

} 
