package com.dalcs.quickcash;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;

import com.google.android.gms.tasks.Tasks;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.FirebaseDatabase;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.concurrent.ExecutionException;

public class FirebaseIntegrationInstrumentedTest {

    private FirebaseAuth auth;
    private FirebaseDatabase database;
    private final String testEmail = "test_fbit@example.com";
    private final String testPassword = "password123";
    private final String testEmail_authTest = "test_fbitauth@example.com";
    private final String testPassword_authTest = "password123A";
    private FirebaseUser testUser;


    @Before
    public void setUp() throws Exception {
        Context context = ApplicationProvider.getApplicationContext();
        FirebaseApp.initializeApp(context);
        auth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance();

        //setup sign-in for non firebase auth testing methods
        try {
            AuthResult result = Tasks.await(auth.createUserWithEmailAndPassword(testEmail, testPassword));
            testUser = result.getUser();
        } catch (ExecutionException e) {
            AuthResult result = Tasks.await(auth.signInWithEmailAndPassword(testEmail, testPassword));
            testUser = result.getUser();
        }
    }

    @Test
    public void testFirebaseAuth_CreateAndSignIn() throws Exception {

        //try to add user
        try {
            AuthResult result = Tasks.await(auth.createUserWithEmailAndPassword(testEmail_authTest, testPassword_authTest));
            testUser = result.getUser();
            assertNotNull("User should be created", testUser);
            assertEquals("Email should match", testEmail_authTest, testUser.getEmail());
        }
        //if user already exists, just sign in
        catch (ExecutionException e) {
            AuthResult result = Tasks.await(auth.signInWithEmailAndPassword(testEmail_authTest, testPassword_authTest));
            testUser = result.getUser();
            assertNotNull("User should exist and be signed in", testUser);
            assertEquals("Email should match", testEmail_authTest, testUser.getEmail());
        }
    }

    @Test
    public void testFirebaseRealtimeDB_createTestDBNodeAndDeleteIt() throws Exception{

        //create a test node
        String testNode = "testNode";
        String testValue = "test value, yay firebase";

        //add to db
        Tasks.await(database.getReference(testNode).setValue(testValue));

        //read from to db
        String valueInDB = Tasks.await(database.getReference(testNode).get()).getValue(String.class);
        assertEquals("Compare with db value", testValue, valueInDB);

        //delete test node
        Tasks.await(database.getReference(testNode).removeValue());

        //verify deletion
        Object deletedValue = Tasks.await(database.getReference(testNode).get()).getValue();
        assertNull("Node was deleted", deletedValue);
    }

    @After
    public void tearDown() {
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            FirebaseAuth.getInstance().signOut();
        }
    }

}