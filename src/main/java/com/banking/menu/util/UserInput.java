package com.banking.menu.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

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

    public int readInt(String message) {
        while (true) {
            try {
                return Integer.parseInt(readString(message));
            } catch (NumberFormatException e) {
                System.out.println("Failed - Please enter a valid integer.");
            }
        }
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
                return new BigDecimal(readString(message));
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
                System.out.println("Failed - Please enter a date in MM-DD-YYYY format.");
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

    // ********************
    // Close Scanner
    // ********************

    public static void closeScanner() {
        scanner.close();
    }
}
