package com.banking.service;

import java.util.List;

import com.banking.dao.EmployeeDao;
import com.banking.enums.EmployeeStatus;
import com.banking.model.Employee;
import com.banking.service.util.PasswordUtil;

public class EmployeeService {

    private final EmployeeDao employeeDao;

    public EmployeeService(EmployeeDao employeeDao) {
        this.employeeDao = employeeDao;
    }

    // TODO Hashed passwords - don't know the best way to handle this yet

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

        if (username == null || username.isBlank())
            throw new IllegalArgumentException("Failed - Username is required.");

        if (passwordHash == null || passwordHash.isBlank())
            throw new IllegalArgumentException("Failed - Password is required.");

        if (employeeDao.searchByUsername(username) != null)
            throw new IllegalStateException("Failed - Username is already taken.");

        return employeeDao.create(employee);
    }

    // ********************
    // Get Employee/s
    // ********************

    public Employee getEmployeeById(int employeeId) {

        if (employeeId <= 0)
            throw new IllegalArgumentException("Failed - Invalid employee ID.");

        return employeeDao.searchById(employeeId);
    }

    public Employee getEmployeeByUsername(String username) {

        if (username == null || username.isBlank())
            throw new IllegalArgumentException("Failed - Username is required.");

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

        if (employee.getFirstName() == null || employee.getFirstName().isBlank())
            throw new IllegalArgumentException("Failed - First name is required.");

        if (employee.getLastName() == null || employee.getLastName().isBlank())
            throw new IllegalArgumentException("Failed - Last name is required.");

        if (employee.getPhone() == null || employee.getPhone().isBlank())
            throw new IllegalArgumentException("Failed - Phone number is required.");

        if (!employee.getPhone().matches("[0-9]{10}"))
            throw new IllegalArgumentException("Failed - Phone number must be 10 digits.");

        if (employee.getStreetAddress() == null || employee.getStreetAddress().isBlank())
            throw new IllegalArgumentException("Failed - Street address is required.");

        if (employee.getCity() == null || employee.getCity().isBlank())
            throw new IllegalArgumentException("Failed - City is required.");

        if (employee.getState() == null || employee.getState().isBlank())
            throw new IllegalArgumentException("Failed - State is required.");

        if (!employee.getState().matches("[A-Z]{2}"))
            throw new IllegalArgumentException("Failed - State must be a two letter abbreviation.");

        if (employee.getZipCode() == null || employee.getZipCode().isBlank())
            throw new IllegalArgumentException("Failed - ZIP code is required.");

        if (!employee.getZipCode().matches("[0-9]{5}"))
            throw new IllegalArgumentException("Failed - ZIP code must be 5 digits.");
    }
}