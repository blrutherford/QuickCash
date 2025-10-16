package com.dalcs.quickcash;

import android.util.Patterns;

public class EmailValidator {
    public boolean isValid(String email) {
        return email != null && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }
}