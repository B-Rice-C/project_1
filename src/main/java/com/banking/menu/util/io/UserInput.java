package com.banking.menu.util.io;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

import com.banking.enums.ActivityActionType;


public class UserInput {

    private static final Scanner scanner = new Scanner(System.in);

    // TODO Hashed passwords - don't know the best way to handle this yet

    // ********************
    // Read Input
    // ********************

    public String readString(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    public String readRequiredString(String message){
        String value = readString(message);
        while(value == null || value.isBlank()) {
            System.out.println("This field is required.");
            value = readString(message);
        }
        return value;
    }

    public int readInt(String message) {
        while (true) {
            try {
                return Integer.parseInt(readString(message));
            } catch (NumberFormatException e) {
                System.out.println("Failed - Please enter a valid integer.");
            }
        }
    }

    public Integer readOptionalInt(String message) {
        String value = readString(message);
        if(value.isBlank()){
            return null;
        }

        return Integer.valueOf(value);
    }

    public int readMenu(int numOfMenuOptions) {
        while (true) {
            try {
                int choice = Integer.parseInt(readString("Select an option: "));

                if (choice >= 1 && choice <= numOfMenuOptions)
                    return choice;
            } catch (NumberFormatException e) {
//                System.out.println("Failed - Please enter a number 1 through " + numOfMenuOptions + ".");
            }
            System.out.println("Failed - Please enter a number 1 through " + numOfMenuOptions + ".");
        }
    }

    public BigDecimal readBigDecimal(String message) {
        while (true) {
            try {
                BigDecimal amount = new BigDecimal(readString(message));
                if (amount.compareTo(BigDecimal.ZERO) > 0) {
                    return amount;
                }

                System.out.println("Failed - Please enter a positive amount greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("Failed - Please enter a valid amount.");
            }
        }
    }

    public LocalDate readDate(String message) {
        while (true) {
            try {
                return LocalDate.parse(readString(message));
            } catch (DateTimeParseException e) {
                System.out.println("Failed - Please enter a date in YYYY-MM-DD format.");
            }
        }
    }

    // reads localdate and converts to Instant to search timestamps
    public Instant readDate(String message, boolean endOfDay){
        String value = readString(message);
        if(value.isBlank()){
            return null;
        }

        while (true) {
            try {
                LocalDate date =  LocalDate.parse(value);
                ZoneId zone = ZoneId.systemDefault();

                // gets one millisecond before midnight of given day
                if(endOfDay){
                    return date.plusDays(1).atStartOfDay(zone).toInstant().minusMillis(1);
                }
                return date.atStartOfDay(zone).toInstant();

            } catch (DateTimeParseException e) {
                System.out.println("Failed - Please enter a date in YYYY-MM-DD format.");
            }   
        }
        
        
    }

    public boolean readBoolean(String message) {
        while (true) {
            String input = readString(message + " (Y/N): ");

            if ("Y".equalsIgnoreCase(input))
                return true;

            if ("N".equalsIgnoreCase(input))
                return false;

            System.out.println("Failed - Please enter Y or N.");
        }
    }

    public String readPassword(String message) {
        return readString(message);
    }

    public ActivityActionType readAction(String message){
        while (true) {
            String input = readString(message);
            if(input.isBlank()){
                return null;
            }

            String normalized = input.trim()
                            .toUpperCase()
                            .replaceAll("[\\s-]+", "_")   // spaces or hyphens into underscores
                            .replaceAll("_{2,}", "_")     // removes duplicate underscores
                            .replaceAll("^_|_$", "");     // removes leading/trailing hyphens
        
            try {
                return ActivityActionType.valueOf(normalized);
            } catch (IllegalArgumentException e) {
                System.out.println("Not an action type");
            }
        }
        
    }

    // ********************
    // Close Scanner
    // ********************

    public static void closeScanner() {
        scanner.close();
    }
}
