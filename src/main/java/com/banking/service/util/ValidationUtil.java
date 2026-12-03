package com.banking.service.util;

public class ValidationUtil {

    // In - ID and name.
    // Throws an exception if the ID is not positive
    public static void validateId(int id, String name) {
        if (id <= 0)
            throw new IllegalArgumentException("Failed - Invalid " + name + " ID.");
    }

    // In - string  and field name.
    // Throws if string is null or blank
    public static void validateRequired(String value, String name) {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException("Failed - " + name + " is required.");
    }

    // In - a phone number and validates its format
    public static void validatePhone(String phone) {
        validateRequired(phone, "Phone number");

        if (!phone.matches("[0-9]{10}"))
            throw new IllegalArgumentException("Failed - Phone number must be 10 digits.");
    }

    // In state abbr and validates format
    public static void validateState(String state) {
        validateRequired(state, "State");

        if (!state.matches("[A-Z]{2}"))
            throw new IllegalArgumentException("Failed - State must be a two letter abbreviation.");
    }

    // in - zip code and validates format
    public static void validateZipCode(String zipCode) {
        validateRequired(zipCode, "ZIP code");

        if (!zipCode.matches("[0-9]{5}"))
            throw new IllegalArgumentException("Failed - ZIP code must be 5 digits.");
    }
}