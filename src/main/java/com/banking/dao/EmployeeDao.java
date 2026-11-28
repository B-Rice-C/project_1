package com.banking.dao;

import java.util.List;

import com.banking.enums.EmployeeStatus;
import com.banking.model.Employee;

public interface EmployeeDao {
    Employee searchByUsername(String username);
    Employee searchById(int employeeId);
    List<Employee> selectAll();

    boolean create(Employee employee);
    Employee updateProfile(Employee employee);
    boolean updateStatus(int employeeId, EmployeeStatus status);
}