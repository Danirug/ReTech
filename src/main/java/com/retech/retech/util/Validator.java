package com.retech.retech.util;

import com.retech.retech.service.ValidationException;

import java.util.regex.Pattern;

/**
 * Reusable input checks. Each method returns the cleaned value or throws a
 * ValidationException with a message that names the field.
 */
public final class Validator {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    // Sri Lankan numbers: 0771234567 or +94771234567
    private static final Pattern PHONE = Pattern.compile("^(0\\d{9}|\\+94\\d{9})$");

    private Validator() {
    }

    public static String requireText(String value, String fieldName) throws ValidationException {
        if (value == null || value.isBlank()) {
            throw new ValidationException(fieldName + " is required.");
        }
        return value.trim();
    }

    public static String requireEmail(String value) throws ValidationException {
        String email = requireText(value, "Email");
        if (!EMAIL.matcher(email).matches()) {
            throw new ValidationException("Email must be a valid address, e.g. name@example.com.");
        }
        return email;
    }

    public static <T> T requireSelection(T value, String fieldName) throws ValidationException {
        if (value == null) {
            throw new ValidationException("Please select " + fieldName + ".");
        }
        return value;
    }

    /** Returns null for a blank optional field, otherwise the trimmed text. */
    public static String optionalText(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    /** For prices and charges: a number that is zero or more, e.g. "1500" or "1500.50". */
    public static double requireNonNegativeAmount(String value, String fieldName) throws ValidationException {
        String text = requireText(value, fieldName);
        double amount;
        try {
            amount = Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName + " must be a number.");
        }
        if (amount < 0 || Double.isNaN(amount) || Double.isInfinite(amount)) {
            throw new ValidationException(fieldName + " cannot be negative.");
        }
        return amount;
    }

    /** For stock levels: a whole number that is zero or more. */
    public static int requireNonNegativeInt(String value, String fieldName) throws ValidationException {
        int number = parseInt(value, fieldName);
        if (number < 0) {
            throw new ValidationException(fieldName + " cannot be negative.");
        }
        return number;
    }

    /** For quantities being added or allocated: a whole number greater than zero. */
    public static int requirePositiveInt(String value, String fieldName) throws ValidationException {
        int number = parseInt(value, fieldName);
        if (number <= 0) {
            throw new ValidationException(fieldName + " must be greater than zero.");
        }
        return number;
    }

    private static int parseInt(String value, String fieldName) throws ValidationException {
        String text = requireText(value, fieldName);
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName + " must be a whole number.");
        }
    }

    /** Spaces and dashes are removed before checking, so "077-123 4567" is accepted. */
    public static String requirePhone(String value) throws ValidationException {
        String phone = requireText(value, "Phone number").replaceAll("[\\s-]", "");
        if (!PHONE.matcher(phone).matches()) {
            throw new ValidationException("Phone number must be 10 digits starting with 0 (e.g. 0771234567) or +94 followed by 9 digits.");
        }
        return phone;
    }
}
