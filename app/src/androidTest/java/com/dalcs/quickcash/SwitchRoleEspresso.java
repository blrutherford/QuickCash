package com.dalcs.quickcash;

import static org.junit.Assert.assertEquals;

import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import org.junit.BeforeClass;
import org.junit.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class SwitchRoleEspresso {

    @BeforeClass
    public static void setup() throws InterruptedException {

        final CountDownLatch latch = new CountDownLatch(1);

        FirebaseAuth.getInstance().signInWithEmailAndPassword("testrole3@gmail.com", "password")
                .addOnCompleteListener(task -> {
                    latch.countDown();
                });
        latch.await(10, TimeUnit.SECONDS);
    }

    @Test
    public void employerRoleUpdate() throws InterruptedException, UnsupportedOperationException {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        String newRole = "Employee";

        DatabaseReference dbRef = FirebaseDatabase.getInstance()
                .getReference("users")
                .child(uid)
                .child("role");

        CountDownLatch latch = new CountDownLatch(1);

        dbRef.setValue(newRole).addOnCompleteListener(task -> {
            if (task.isSuccessful()){
                dbRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        String updatedRole = snapshot.getValue(String.class);
                        assertEquals(newRole, updatedRole);
                        latch.countDown();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        //is not needed for test
                    }
                });
            }
        });
        latch.await(5, TimeUnit.SECONDS);
    }

    @Test
    public void employeeRoleUpdate() throws InterruptedException, UnsupportedOperationException {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        String newRole = "Employer";

        DatabaseReference dbRef = FirebaseDatabase.getInstance()
                .getReference("users")
                .child(uid)
                .child("role");

        CountDownLatch latch = new CountDownLatch(1);

        dbRef.setValue(newRole).addOnCompleteListener(task -> {
            if (task.isSuccessful()){
                dbRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        String updatedRole = snapshot.getValue(String.class);
                        assertEquals(newRole, updatedRole);
                        latch.countDown();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        //is not needed for test
                    }
                });
            }
        });
        latch.await(5, TimeUnit.SECONDS);
    }

}
