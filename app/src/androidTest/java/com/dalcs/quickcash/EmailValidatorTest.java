package com.dalcs.quickcash;

import org.junit.Test;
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
}
