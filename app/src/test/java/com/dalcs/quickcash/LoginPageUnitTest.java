package com.dalcs.quickcash;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.dalcs.quickcash.util.LoginValidator;

import org.junit.Before;
import org.junit.Test;

public class LoginPageUnitTest {
    private LoginValidator validator;

    @Before
    public void setup(){
        validator = new LoginValidator();
    }

    /*
    * Test the validator methods needed for the rest of the test for extra security
    * */
    @Test
    public void emptyEmailIsDetected() {
        assertTrue(validator.isEmailEmpty(""));
        assertTrue(validator.isEmailEmpty("   "));
        assertTrue(validator.checkEmptyCredentials("", "pass"));
    }

    @Test
    public void emptyPasswordIsDetected() {
        assertTrue(validator.isPasswordEmpty(""));
        assertTrue(validator.isPasswordEmpty("   "));
        assertTrue(validator.checkEmptyCredentials("a@b.com", ""));
    }

    @Test
    public void emailValidationWorks() {
        assertTrue(validator.checkValidEmail("user@example.com"));
        assertFalse(validator.checkValidEmail("invalid"));
        assertFalse(validator.checkValidEmail("user@bad"));
    }

    @Test
    public void dalEmailValidationWorks() {
        assertTrue(validator.checkDALEmail("student@dal.ca"));
        assertFalse(validator.checkDALEmail("student@example.com"));
    }

    @Test
    public void passwordValidationWorks() {
        assertTrue(validator.checkValidPassword("123456"));
        assertFalse(validator.checkValidPassword("123"));
        assertTrue(validator.checkPasswordLength("abcdef"));
        assertFalse(validator.checkPasswordLength("abc"));
    }
}
