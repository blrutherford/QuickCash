package com.dalcs.quickcash.util;

import java.util.regex.Pattern;
import android.util.Patterns;
public class Validator {
    private static final Pattern PAY_RATE_PATTERN = Pattern.compile("^\\d+(\\.\\d{1,2})?$");

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
    "[a-zA-Z0-9+._%\\-]{1,256}" +
            "@" +
            "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,64}" +
            "(" +
            "\\." +
            "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,25}" +
            ")+"
    );

    //General Validations for all utilities
    public static boolean isStringNotEmpty(String string){
        return !isStringEmpty(string);
    }

    public static boolean isStringEmpty(String string) {
        if (string == null) return true;
        return string.trim().isEmpty();
    }


    //JobForm validations
    public static boolean isPayRateValid(String payRate) {
        if (isStringEmpty(payRate)) {
            return false;
        }

        if (!PAY_RATE_PATTERN.matcher(payRate).matches()) {
            return false; // Does not match the format (e.g., "abc", "20.", "15.123")
        }

        try {
            // Final check to ensure the numeric value is greater than zero.
            return Double.parseDouble(payRate) > 0;
        } catch (NumberFormatException e) {
            // This is a fallback, but the regex should prevent it.
            return false;
        }
    }

    //Login and Register Validators
    public static boolean checkValidPassword(String password) {
        if (password == null || password.isEmpty()) {
            return false;
        }
        return password.length() >= 6;
    }

    public static boolean checkValidEmail(String email) {
        if (Validator.isStringEmpty(email)) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean checkDALEmail(String email) {
        if (!checkValidEmail(email)) {
            return false;
        }
        return email.toLowerCase().endsWith("@dal.ca");
    }

    public static boolean checkPasswordLength(String password) {
        return password != null && password.length() >= 6;
    }

    public static String validateCredentials(String email, String password) {
        String e = (email == null) ? "" : email.trim();
        String p = (password == null) ? "" : password;

        // 1) empty email
        if (e.isEmpty()) {
            return "Email field cannot be empty.";
        }
        // 2) invalid email
        if (!EMAIL_PATTERN.matcher(e).matches()) {
            return "Please enter a valid email address.";
        }
        // 3) empty  password
        if (p.isEmpty()) {
            return "Password field cannot be empty.";
        }
        // 4) short password
        if (p.length() < 6) {
            return "Password must be at least 6 characters long.";
        }
        // 5) pass
        return "";
    }

    public static boolean isLocationValid(String location) {
        if (location == null) {
            return false;
        }
        String trimmed = location.trim();
        if (trimmed.isEmpty()) {
            return false;
        }
        String[] parts = trimmed.split(",");
        if (parts.length < 4) {
            return false;
        }
        for (String part : parts) {
            if (part.trim().isEmpty()) {
                return false;
            }
        }
        String lastPart = parts[parts.length - 1].trim();
        if (lastPart.length() < 3) {
            return false;
        }

        return true;
    }
}
