package com.dalcs.quickcash.util;

import android.text.TextUtils;
import java.util.regex.Pattern;

/**
 * A utility class for validating fields in the job posting form.
 * This separates the business logic (validation rules) from the UI logic (the Activity).
 */
public class JobFormValidator {

    // Regex to ensure pay rate is a valid positive number, allowing for up to two decimal places.
    // Examples: "20", "18.5", "18.50" are valid. "20.", "18.500", "abc" are invalid.
    private static final Pattern PAY_RATE_PATTERN = Pattern.compile("^\\d+(\\.\\d{1,2})?$");

    /**
     * Checks if the job title is valid.
     * @param title The job title string from the EditText.
     * @return True if the title is not null and not empty after trimming whitespace, false otherwise.
     */
    public static boolean isTitleValid(String title) {

        return !title.trim().isEmpty();
    }

    /**
     * Checks if the job description is valid.
     * @param description The job description string.
     * @return True if not empty, false otherwise.
     */
    public static boolean isDescriptionValid(String description) {
        return !description.trim().isEmpty();
    }

    /**
     * Checks if the job location is valid.
     * @param location The job location string.
     * @return True if not empty, false otherwise.
     */
    public static boolean isLocationValid(String location) {
        return !location.trim().isEmpty();
    }

    /**
     * Checks if the pay rate is a valid positive number.
     * @param payRate The pay rate string from the EditText.
     * @return True if the pay rate is a valid positive number (integer or decimal), false otherwise.
     */
    public static boolean isPayRateValid(String payRate) {
        if (payRate.trim().isEmpty()) {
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
