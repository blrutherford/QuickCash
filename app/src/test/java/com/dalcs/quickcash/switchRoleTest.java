package com.dalcs.quickcash;


import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.dalcs.quickcash.util.CredentialValidator;
import com.google.firebase.auth.FirebaseAuth;

import org.junit.Before;
import org.junit.Test;

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
public class switchRoleTest {
    FirebaseAuth auth;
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

    @Test
    public void employeeToEmployerTest(){
        String currentUser = "testing@xyz.com";
        //assertEquals("Employer", validator.swapRole(currentUser));
    }

    @Test
    public void employerToEmployeeTest(){
        String currentUser = "testing@xyz.com";
        //assertEquals("Employee", validator.swapRole(currentUser));
    }


}