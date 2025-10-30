package com.dalcs.quickcash.util;

import java.util.regex.Pattern;

public class LoginValidator {

    public boolean isEmailEmpty(String email) {
        return email == null || email.trim().isEmpty();
    }

    public boolean isPasswordEmpty(String password) {
        return password == null || password.trim().isEmpty();
    }

    public boolean checkValidEmail(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }
        String emailPattern = "^[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
        return Pattern.matches(emailPattern, email);
    }

    public boolean checkDALEmail(String email) {
        if (!checkValidEmail(email)) {
            return false;
        }
        return email.toLowerCase().endsWith("@dal.ca");
    }

    public boolean checkPasswordLength(String password) {
        return password != null && password.length() >= 6;
    }

    public boolean checkEmptyCredentials(String email, String password) {
        return isEmailEmpty(email) || isPasswordEmpty(password);
    }

    public boolean checkValidPassword(String password) {
        if (password == null || password.isEmpty()) {
            return false;
        }
        return password.length() >= 6;
    }
}