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
}