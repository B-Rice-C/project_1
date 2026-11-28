package com.banking.dao.sql;

import java.sql.*;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import static com.banking.config.PostgresConnection.*;
import com.banking.dao.EmployeeDao;
import com.banking.enums.EmployeeStatus;
import com.banking.exception.DatabaseException;
import com.banking.model.Employee;

public class EmployeeDaoImpl implements EmployeeDao {

    @Override
    public List<Employee> selectAll() {
        List<Employee> employees = new ArrayList<>();
        String query = "SELECT * FROM bank.employees";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                employees.add(employeeResultSet(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving all employees", e);
        }

        return employees;
    }

    @Override
    public Employee searchByUsername(String username) {
        String query = "SELECT * FROM bank.employees WHERE username = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return employeeResultSet(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error searching for employee by username: " + username, e);
        }

        return null;
    }

    @Override
    public Employee searchById(int employeeId) {
        String query = "SELECT * FROM bank.employees WHERE employee_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, employeeId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return employeeResultSet(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error searching for employee by ID: " + employeeId, e);
        }

        return null;
    }

    @Override
    public boolean create(Employee employee) {
        String query = """
                INSERT INTO bank.employees
                (first_name, last_name, username, password_hash, phone, street_address, city, state, zip_code)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, employee.getFirstName());
            ps.setString(2, employee.getLastName());
            ps.setString(3, employee.getUsername());
            ps.setString(4, employee.getPasswordHash());
            ps.setString(5, employee.getPhone());
            ps.setString(6, employee.getStreetAddress());
            ps.setString(7, employee.getCity());
            ps.setString(8, employee.getState());
            ps.setString(9, employee.getZipCode());

            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DatabaseException("Unable to create employee: " + employee.getUsername(), e);
        }
    }

    @Override
    public Employee updateProfile(Employee employee) {
        String query = """
                UPDATE bank.employees
                SET first_name = ?, last_name = ?, phone = ?,
                    street_address = ?, city = ?, state = ?, zip_code = ?
                WHERE employee_id = ?
                RETURNING *
                """;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, employee.getFirstName());
            ps.setString(2, employee.getLastName());
            ps.setString(3, employee.getPhone());
            ps.setString(4, employee.getStreetAddress());
            ps.setString(5, employee.getCity());
            ps.setString(6, employee.getState());
            ps.setString(7, employee.getZipCode());
            ps.setInt(8, employee.getEmployeeId());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return employeeResultSet(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error updating employee, ID: " + employee.getEmployeeId(), e);
        }

        return null;
    }

    @Override
    public boolean updateStatus(int employeeId, EmployeeStatus status) {
        String query = """
                UPDATE bank.employees
                SET status = ?
                WHERE employee_id = ?
                """;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, status.name());
            ps.setInt(2, employeeId);

            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating status for employee ID: " + employeeId, e);
        }
    }

    private Employee employeeResultSet(ResultSet rs) throws SQLException {
        return new Employee(
                rs.getInt("employee_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("username"),
                rs.getString("password_hash"),
                rs.getString("phone"),
                rs.getString("street_address"),
                rs.getString("city"),
                rs.getString("state"),
                rs.getString("zip_code"),
                EmployeeStatus.valueOf(rs.getString("status")),
                rs.getObject("created_at", OffsetDateTime.class)
        );
    }
}