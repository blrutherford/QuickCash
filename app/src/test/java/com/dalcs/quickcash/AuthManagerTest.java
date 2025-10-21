package com.dalcs.quickcash;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.SignInMethodQueryResult;

import org.junit.Test;
import java.util.Collections;

import static org.mockito.Mockito.*;
public class AuthManagerTest {

    @Test
    public void testSendPasswordReset_callsFirebase() {
        FirebaseAuth mockAuth = mock(FirebaseAuth.class);
        AuthManager manager = new AuthManager(mockAuth);
        manager.sendPasswordReset("test@example.com", () -> {}, e -> {});
        verify(mockAuth).fetchSignInMethodsForEmail("test@example.com");
    }
}