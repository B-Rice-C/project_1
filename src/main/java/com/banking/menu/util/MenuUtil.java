package com.banking.menu.util;

import com.banking.exception.DatabaseException;
import com.banking.exception.ValidationException;
import com.banking.exception.UnauthorizedException;

public class MenuUtil {

    // In - error message and a lambda
    // performs action, displays a message if exception
    public static void performAction(String errorMessage, Runnable action) {

        try {
            action.run();

        } catch (DatabaseException e) {
            System.out.println(errorMessage);

        } catch (IllegalArgumentException | IllegalStateException |
                ValidationException | UnauthorizedException e) {
            System.out.println(e.getMessage());
        }
    }
}