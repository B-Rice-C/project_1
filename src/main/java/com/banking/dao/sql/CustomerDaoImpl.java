package com.banking.dao.sql;

import java.sql.*;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import static com.banking.config.PostgresConnection.*;
import com.banking.dao.CustomerDao;
import com.banking.enums.CustomerStatus;
import com.banking.exception.DatabaseException;
import com.banking.model.Customer;

public class CustomerDaoImpl implements CustomerDao {

    @Override
    public List<Customer> selectAll() {
        List<Customer> customers = new ArrayList<>();
        String query = "SELECT * FROM bank.customers";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                customers.add(customerResultSet(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving all customers", e);
        }

        return customers;
    }

    @Override
    public Customer searchByUsername(String username) {
        String query = "SELECT * FROM bank.customers WHERE username = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return customerResultSet(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error searching for customer by username: " + username, e);
        }

        return null;
    }

    @Override
    public Customer searchById(int customerId) {
        String query = "SELECT * FROM bank.customers WHERE customer_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, customerId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return customerResultSet(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error searching for customer by ID: " + customerId, e);
        }

        return null;
    }

    @Override
    public boolean create(Customer customer) {
        String query = """
                INSERT INTO bank.customers
                (first_name, last_name, username, password_hash, phone, street_address, city, state, zip_code)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, customer.getFirstName());
            ps.setString(2, customer.getLastName());
            ps.setString(3, customer.getUsername());
            ps.setString(4, customer.getPasswordHash());
            ps.setString(5, customer.getPhone());
            ps.setString(6, customer.getStreetAddress());
            ps.setString(7, customer.getCity());
            ps.setString(8, customer.getState());
            ps.setString(9, customer.getZipCode());

            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DatabaseException("Unable to create customer: " + customer.getUsername(), e);
        }
    }

    @Override
    public Customer updateProfile(Customer customer) {
        String query = """
                UPDATE bank.customers
                SET first_name = ?, last_name = ?, phone = ?,
                    street_address = ?, city = ?, state = ?, zip_code = ?
                WHERE customer_id = ?
                RETURNING *
                """;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, customer.getFirstName());
            ps.setString(2, customer.getLastName());
            ps.setString(3, customer.getPhone());
            ps.setString(4, customer.getStreetAddress());
            ps.setString(5, customer.getCity());
            ps.setString(6, customer.getState());
            ps.setString(7, customer.getZipCode());
            ps.setInt(8, customer.getCustomerId());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return customerResultSet(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error updating customer, ID: " + customer.getCustomerId(), e);
        }

        return null;
    }

    @Override
    public boolean updateStatus(int customerId, CustomerStatus status) {
        String query = """
                UPDATE bank.customers
                SET status = ?
                WHERE customer_id = ?
                """;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, status.name());
            ps.setInt(2, customerId);

            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating status for customer ID: " + customerId, e);
        }
    }

    private Customer customerResultSet(ResultSet rs) throws SQLException {
        return new Customer(
                rs.getInt("customer_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("username"),
                rs.getString("password_hash"),
                rs.getString("phone"),
                rs.getString("street_address"),
                rs.getString("city"),
                rs.getString("state"),
                rs.getString("zip_code"),
                CustomerStatus.valueOf(rs.getString("status")),
                rs.getObject("created_at", OffsetDateTime.class)
        );
    }
}