package com.dalcs.quickcash.util;

import java.util.regex.Pattern;

/**
 * Responsible for local validation
 */
public class AuthValidator {

    private AuthValidator() {
        throw new IllegalStateException("Utility Class");
    }

    /**
     *
     * @param email
     * @param password
     * @return empty string when credentials are valid
     */

    //Judge the format of the email
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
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
}
