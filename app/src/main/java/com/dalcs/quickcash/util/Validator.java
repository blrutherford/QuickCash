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

}
