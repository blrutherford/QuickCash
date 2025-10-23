package com.dalcs.quickcash;


import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import androidx.annotation.NonNull;

import com.dalcs.quickcash.util.CredentialValidator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import org.junit.Before;
import org.junit.Test;

import java.util.concurrent.CountDownLatch;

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