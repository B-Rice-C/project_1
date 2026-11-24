package com.banking;

import static com.banking.util.ConnectionUtil.*;
import java.sql.SQLException;

import com.banking.dao.*;
import com.banking.dao.sql.*;

import com.banking.model.*;


public class Main {
    public static void main(String[] args) {
        postgresConnectionSanityTest();
        printAllCustomers();
    }


    // Testing access to customer database
    public static void printAllCustomers(){
        CustomerDao CDao = new CustomerDaoImpl();
        for(Customer c : CDao.selectAllCustomers()){
            System.out.println(c);
        }
    }

    // This acts as a sanity test to make sure our connection is working
     public static void postgresConnectionSanityTest() {
        
        try {
            System.out.println("Env Var");
            getConnection();

            System.out.println("Connection was successful");
        }catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Connection was NOT sucessful");
        }
    }
    
}
