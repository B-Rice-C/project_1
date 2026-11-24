
package com.banking.model;

public class Customer {
    private int customer_id;
    private String first_name;
    private String last_name;

    private String username;
    private String password_hash;

    private String phone;

    private String street_address;
    private String city;
    private String state;
    private String zip_code;

    private String status;

    public Customer() {
    }

    public Customer(int customer_id, String first_name, String last_name,
                    String username, String password_hash, String phone,
                    String street_address, String city, String state,
                    String zip_code, String status) {
        this.customer_id = customer_id;
        this.first_name = first_name;
        this.last_name = last_name;
        this.username = username;
        this.password_hash = password_hash;
        this.phone = phone;
        this.street_address = street_address;
        this.city = city;
        this.state = state;
        this.zip_code = zip_code;
        this.status = status;
    }

    // Getters and Setters

    public int getCustomer_id() {
        return customer_id;
    }

    public void setCustomer_id(int customer_id) {
        this.customer_id = customer_id;
    }

    public String getFirst_name() {
        return first_name;
    }

    public void setFirst_name(String first_name) {
        this.first_name = first_name;
    }

    public String getLast_name() {
        return last_name;
    }

    public void setLast_name(String last_name) {
        this.last_name = last_name;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword_hash() {
        return password_hash;
    }

    public void setPassword_hash(String password_hash) {
        this.password_hash = password_hash;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getStreet_address() {
        return street_address;
    }

    public void setStreet_address(String street_address) {
        this.street_address = street_address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getZip_code() {
        return zip_code;
    }

    public void setZip_code(String zip_code) {
        this.zip_code = zip_code;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override 
    public String toString() {
        return "Customer [customer_id: " + customer_id +
                " , Customer Name: " + first_name + " " + last_name +
                " , Customer Phone: " + phone + "]"; 
    };
}
