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

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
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

//    @Test
//    public void employeeRoleUpdate(){
//        String testUid = "testrole@gmail.com";
//        String newRole = "Employer";
//
//        DatabaseReference dbRef = FirebaseDatabase.getInstance()
//                .getReference("users")
//                .child(testUid)
//                .child("role");
//
//        CountDownLatch latch = new CountDownLatch(1);
//
//        dbRef.setValue(newRole).addOnCompleteListener(task -> {
//            if (task.isSuccessful()){
//                dbRef.addListenerForSingleValueEvent(new ValueEventListener() {
//                    @Override
//                    public void onDataChange(@NonNull DataSnapshot snapshot) {
//                        String updatedRole = snapshot.getValue(String.class);
//                        assertEquals(newRole, updatedRole);
//                        latch.countDown();
//                    }
//
//                    @Override
//                    public void onCancelled(@NonNull DatabaseError error) {
//
//                    }
//                });
//            }
//        })
//        ;}
}