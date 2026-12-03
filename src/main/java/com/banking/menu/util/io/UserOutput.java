package com.banking.menu.util.io;

public class UserOutput {

    private final UserInput input = new UserInput();

    // ********************
    // Clear Screen
    // ********************

    public void clearScreen(String title) {
        System.out.print("\033[H\033[2J");
        System.out.flush();

        System.out.println("""
                ==========================================
                        M O N E Y B A G S  B A N K
                ==========================================
                %s
                ==========================================
                """.formatted(title));
    }

    public void clearConfirm(String title) {
        input.readString("\nPress Enter to continue...");
        clearScreen(title);
    }

    // ********************
    // Other helpers 
    // ********************

    // In - a message and displays a success message.
    public void success(String message) {
        System.out.println(message + " successful!");
    }

    // In - a message and displays a failure message.
    public void failure(String message) {
        System.out.println("Failed - " + message);
    }

    // In - the result and  name.
    // Displays a success or failure message
    public void printResult(boolean success, String action) {
        if (success)
            success(action);
        else
            failure("Unable to complete " + action.toLowerCase() + ".");
    }
}