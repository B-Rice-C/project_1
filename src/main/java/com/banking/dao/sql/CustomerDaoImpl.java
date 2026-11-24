package com.banking.dao.sql;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import com.banking.dao.CustomerDao;
import com.banking.model.Customer;
import com.banking.model.Employee;
import com.banking.util.ConnectionUtil;

public class CustomerDaoImpl implements CustomerDao{
    @Override 
    public List<Customer> selectAllCustomers(){
        PreparedStatement ps = null;
        Statement stm = null;
        List<Customer> customers = new ArrayList<Customer>();

        String query = "SELECT * FROM bank.customers";
        

        try (Connection conn = ConnectionUtil.getConnection()){
            stm = conn.createStatement();

            stm.execute(query);

            ResultSet rs = stm.getResultSet();

  
            while (rs.next()) {
                customers.add(
                        new Customer (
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
                                rs.getString("status")
                                

                        )
                );
            }
        } catch (SQLException sqle) {
            sqle.printStackTrace();
        }

        return customers;

    }

    @Override
    public Customer selectCustomerByName(String name) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'selectCustomerByName'");
    }

    @Override
    public Boolean insertIntoCustomer(Customer customer) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'insertIntoCustomer'");
    }

    @Override
    public Boolean updateCustomberByName(String name, Customer Customer) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'updateCustomberByName'");
    }

    @Override
    public Boolean deleteCustomerByName(String name) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'deleteCustomerByName'");
    }
}
