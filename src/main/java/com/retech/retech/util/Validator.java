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

    /** Spaces and dashes are removed before checking, so "077-123 4567" is accepted. */
    public static String requirePhone(String value) throws ValidationException {
        String phone = requireText(value, "Phone number").replaceAll("[\\s-]", "");
        if (!PHONE.matcher(phone).matches()) {
            throw new ValidationException("Phone number must be 10 digits starting with 0 (e.g. 0771234567) or +94 followed by 9 digits.");
        }
        return phone;
    }
}
