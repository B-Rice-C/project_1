package com.banking;

import static com.banking.config.PostgresConnection.*;
import static com.banking.config.MongoConnection.*;
import java.sql.SQLException;


import com.banking.menu.MainMenu;
import com.banking.menu.util.io.UserInput;



public class Main {
    public static void main(String[] args) {
        postgresConnectionSanityTest();
        getMongoClient();

        MainMenu mainMenu = new MainMenu();

        try {
            mainMenu.show();
        } finally { 
            UserInput.closeScanner();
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
