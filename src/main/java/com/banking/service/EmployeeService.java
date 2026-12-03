package com.banking.service;

import java.util.List;

import com.banking.dao.EmployeeDao;
import com.banking.enums.EmployeeStatus;
import com.banking.model.Employee;
import com.banking.service.util.PasswordUtil;
import com.banking.service.util.ValidationUtil;

public class EmployeeService {

    private final EmployeeDao employeeDao;

    public EmployeeService(EmployeeDao employeeDao) {
        this.employeeDao = employeeDao;
    }

    // ********************
    // Create Employee
    // ********************

    public boolean createEmployee(String firstName, String lastName,
            String username, String passwordHash, String phone,
            String streetAddress, String city, String state, String zipCode) {

        Employee employee = new Employee(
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

        validateProfile(employee);

        ValidationUtil.validateRequired(username, "Username");
        ValidationUtil.validateRequired(passwordHash, "Password");

        if (employeeDao.searchByUsername(username) != null)
            throw new IllegalStateException("Failed - Username is already taken.");

        return employeeDao.create(employee);
    }

    // ********************
    // Get Employee/s
    // ********************

    public Employee getEmployeeById(int employeeId) {

        ValidationUtil.validateId(employeeId, "employee");

        return employeeDao.searchById(employeeId);
    }

    public Employee getEmployeeByUsername(String username) {

        ValidationUtil.validateRequired(username, "Username");

        return employeeDao.searchByUsername(username);
    }

    public List<Employee> getAllEmployees() {
        return employeeDao.selectAll();
    }

    // ********************
    // Update Employee
    // ********************

    public Employee updateEmployeeProfile(Employee employee) {

        if (employee == null)
            throw new IllegalArgumentException("Failed - Employee is required.");

        if (getEmployeeById(employee.getEmployeeId()) == null)
            throw new IllegalStateException("Failed - Employee not found.");

        validateProfile(employee);

        return employeeDao.updateProfile(employee);
    }

    public boolean updateEmployeeStatus(int employeeId, EmployeeStatus status) {

        if (status == null)
            throw new IllegalArgumentException("Failed - Employee status is required.");

        Employee employee = getEmployeeById(employeeId);

        if (employee == null)
            throw new IllegalStateException("Failed - Employee not found.");

        if (status == employee.getStatus())
            throw new IllegalStateException("Failed - Employee already has this status.");

        return employeeDao.updateStatus(employeeId, status);
    }

    // ********************
    // Login
    // ********************

    public int login(String username, String password) {

        Employee employee = employeeDao.searchByUsername(username);

        if (employee == null)
            return -1;

        if (!PasswordUtil.verifyPassword(password, employee.getPasswordHash()))
            return -1;

        if (employee.getStatus() != EmployeeStatus.ACTIVE)
            return -1;

        return employee.getEmployeeId();
    }

    // ********************
    // Shared
    // ********************

    private void validateProfile(Employee employee) {
        ValidationUtil.validateRequired(employee.getFirstName(), "First name");
        ValidationUtil.validateRequired(employee.getLastName(), "Last name");
        ValidationUtil.validatePhone(employee.getPhone());
        ValidationUtil.validateRequired(employee.getStreetAddress(), "Street address");
        ValidationUtil.validateRequired(employee.getCity(), "City");
        ValidationUtil.validateState(employee.getState());
        ValidationUtil.validateZipCode(employee.getZipCode());
    }
}