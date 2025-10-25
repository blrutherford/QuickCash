package com.dalcs.quickcash.util;

import android.widget.Toast;

import java.util.regex.Pattern;

/**
 * Responsible for local validation
 */
public class AuthValidator {

    /**
     *
     * @param email
     * @param password
     * @return empty string when credentials are valid
     */
    public static String validateCredentials(String email, String password) {

        if (isEmpty(email) || isEmpty(password) || regRoleSpinner.getSelectedItem() == null) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            Toast.makeText(this, "Invalid email format", Toast.LENGTH_SHORT).show();
            return;
        }

        return "";
    }

    //Judge the format of the email
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }
}
