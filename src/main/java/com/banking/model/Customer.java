package com.banking.model;

import com.banking.enums.CustomerStatus;
import java.time.OffsetDateTime;

public class Customer {
    private int customerId;
    private String firstName;
    private String lastName;
    private String username;
    private String passwordHash;
    private String phone;
    private String streetAddress;
    private String city;
    private String state;
    private String zipCode;
    private CustomerStatus status;
    private OffsetDateTime createdAt;

    public Customer() {
    }

    // For creating a new customer (DB generates id, status, createdAt)
    public Customer(String firstName, String lastName, String username,
                    String passwordHash, String phone, String streetAddress,
                    String city, String state, String zipCode) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.passwordHash = passwordHash;
        this.phone = phone;
        this.streetAddress = streetAddress;
        this.city = city;
        this.state = state;
        this.zipCode = zipCode;
    }

    // Full constructor (used by DAO mapRow)
    public Customer(int customerId, String firstName, String lastName,
                    String username, String passwordHash, String phone,
                    String streetAddress, String city, String state,
                    String zipCode, CustomerStatus status, OffsetDateTime createdAt) {
        this(firstName, lastName, username, passwordHash, phone, streetAddress, city, state, zipCode);
        this.customerId = customerId;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getStreetAddress() { return streetAddress; }
    public void setStreetAddress(String streetAddress) { this.streetAddress = streetAddress; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getZipCode() { return zipCode; }
    public void setZipCode(String zipCode) { this.zipCode = zipCode; }

    public CustomerStatus getStatus() { return status; }
    public void setStatus(CustomerStatus status) { this.status = status; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Customer [id=" + customerId
                + ", name=" + firstName + " " + lastName
                + ", username=" + username
                + ", phone=" + phone
                + ", Address=" + streetAddress + ", " + city + ", " + state + ", " + zipCode
                + ", status=" + status + "]";
    }
}