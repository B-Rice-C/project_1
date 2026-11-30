package com.banking.service.util;

import at.favre.lib.crypto.bcrypt.BCrypt;

public final class PasswordUtil {

    private PasswordUtil() {
    }

    public static String hashPassword(String password) {
        return BCrypt.withDefaults()
                .hashToString(12, password.toCharArray());
    }

    public static boolean verifyPassword(String password, String passwordHash) {
        return BCrypt.verifyer()
                .verify(password.toCharArray(), passwordHash)
                .verified;
    }
}