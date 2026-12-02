package com.banking;

import static com.banking.config.MongoConnection.getMongoClient;
import static com.banking.config.PostgresConnection.postgresConnectionSanityTest;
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



    
    
}
