package com.dalcs.quickcash;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.dalcs.quickcash.util.CredentialValidator;

import org.junit.Before;
import org.junit.Test;

public class switchRoleTest {
    CredentialValidator validator;

    @Before
    public void setup(){
        validator = new CredentialValidator();
    }

    @Test
    public void validEmailTest(){
        assertTrue(validator.checkValidEmail("testing@xyz.com"));
    }

    @Test
    public void invalidEmailTest(){
        assertFalse(validator.checkValidEmail("test"));
    }
}