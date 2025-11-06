package com.dalcs.quickcash.util;

import java.util.regex.Pattern;

public class Validator {
    private static final Pattern PAY_RATE_PATTERN = Pattern.compile("^\\d+(\\.\\d{1,2})?$");

    //General Validations for all utilities
    public static boolean isStringNotEmpty(String string){
        return !string.trim().isEmpty();
    }

    public static boolean isStringEmpty(String string) {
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
        if (email == null || email.isEmpty()) {
            return false;
        }
        String emailPattern = "^[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
        return Pattern.matches(emailPattern, email);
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
}
