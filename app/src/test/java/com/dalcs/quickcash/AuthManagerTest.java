package com.dalcs.quickcash;

import org.junit.Test;
import static org.mockito.Mockito.*;

import com.google.firebase.auth.FirebaseAuth;

public class AuthManagerTest {

    @Test
    public void testSendPasswordReset_callsFirebase() {

        FirebaseAuth mockAuth = mock(FirebaseAuth.class);

        AuthManager manager = new AuthManager(mockAuth);

        manager.sendPasswordReset("test@example.com", () -> {}, e -> {});

        verify(mockAuth).fetchSignInMethodsForEmail("test@example.com");
    }
}