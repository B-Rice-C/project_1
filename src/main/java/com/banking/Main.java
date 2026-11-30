package com.banking;

import static com.banking.config.PostgresConnection.*;
import static com.banking.config.MongoConnection.*;
import java.sql.SQLException;

import com.banking.dao.*;
import com.banking.dao.sql.*;
import com.banking.menu.MainMenu;
import com.banking.menu.util.UserInput;
import com.banking.model.*;


public class Main {
    public static void main(String[] args) {

        MainMenu mainMenu = new MainMenu();

        try {
            mainMenu.show();
        } finally { 
            UserInput.closeScanner();
        }
        
        postgresConnectionSanityTest();
        printAllCustomers();
        getMongoClient();
    }


    // Testing access to customer database
    public static void printAllCustomers(){
        CustomerDao CDao = new CustomerDaoImpl();
        for(Customer c : CDao.selectAll()){
            System.out.println(c);
        }
        Customer jordan = CDao.searchByUsername("jrivera");
        System.out.println(jordan);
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
