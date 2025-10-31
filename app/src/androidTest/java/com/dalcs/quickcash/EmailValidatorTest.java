package com.dalcs.quickcash;

import org.junit.Test;
import com.dalcs.quickcash.util.EmailValidator;

import static org.junit.Assert.*;

public class EmailValidatorTest {
    private final EmailValidator validator = new EmailValidator();

    @Test
    public void validEmail_returnsTrue() {
        assertTrue(validator.isValid("test@example.com"));
    }

    @Test
    public void invalidEmail_returnsFalse() {
        assertFalse(validator.isValid("not-an-email"));
    }

    @Test
    public void nullEmail_returnsFalse() {
        assertFalse(validator.isValid(null));
    }

    @Test public void email_withPlusAlias_isValid() {
        assertTrue(validator.isValid("first.last+note@dal.ca"));}

    @Test public void email_withSpaces_isTrimmedAndValid() {
        assertTrue(validator.isValid("  user@outlook.com  "));}

    @Test public void emptyOrBlank_returnsFalse() {
        assertFalse(validator.isValid(""));
        assertFalse(validator.isValid("   "));}

}
