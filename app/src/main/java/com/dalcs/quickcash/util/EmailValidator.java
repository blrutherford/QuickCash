package com.dalcs.quickcash.util;

public class EmailValidator {
    public boolean isValid(String email) {
        if (email == null) return false;
        String s = email.trim();
        return !s.isEmpty() && android.util.Patterns.EMAIL_ADDRESS.matcher(s).matches();
    }
}