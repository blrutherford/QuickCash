package com.dalcs.quickcash.utilTest;
import static org.junit.Assert.*;
import com.dalcs.quickcash.R;
import com.dalcs.quickcash.util.AuthValidator;
import org.junit.Test;

public class AuthValidatorTest {

    /**
     * Testing for empty email
     */
    @Test
    public void validateCredentials_emptyEmailField() {
        String expected = "Email field cannot be empty.";
        assertEquals(expected, AuthValidator.validateCredentials("", "password"));
    }

    /**
     * Testing for invalid email
     */
    @Test
    public void validateCredentials_invalidEmail() {
        String expected = "Please enter a valid email address.";
        assertEquals(expected, AuthValidator.validateCredentials("asdfghjkl", "password"));
    }

    /**
     * Testing for empty password
     */
    @Test
    public void validateCredentials_emptyPasswordField() {
        String expected = "Password field cannot be empty.";
        assertEquals(expected, AuthValidator.validateCredentials("asdfghjkl@gmail.com", ""));
    }

    /**
     * Testing for short password
     */
    @Test
    public void validateCredentials_shortPassword() {
        String expected = "Password must be at least 6 characters long.";
        assertEquals(expected, AuthValidator.validateCredentials("asdfghjkl@gmail.com", "abcde"));
    }

    /**
     * Testing for valid credentials
     */
    @Test
    public void validateCredentials_valid() {
        String expected = "";
        assertEquals(expected, AuthValidator.validateCredentials("asdfghjkl@gmail.com", "abcdef123"));
    }
}