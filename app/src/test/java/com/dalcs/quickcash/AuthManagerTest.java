package com.dalcs.quickcash;

import org.junit.Test;
import static org.mockito.Mockito.*;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.SignInMethodQueryResult;

import java.util.Collections;

public class AuthManagerTest {

    @Test
    public void testSendPasswordReset_callsFirebase() {

        FirebaseAuth mockAuth = mock(FirebaseAuth.class);

        SignInMethodQueryResult mockResult = mock(SignInMethodQueryResult.class);
        when(mockResult.getSignInMethods()).thenReturn(Collections.singletonList("password"));
        Task<SignInMethodQueryResult> mockTask = Tasks.forResult(mockResult);

        AuthManager manager = new AuthManager(mockAuth);

        manager.sendPasswordReset("test@example.com", () -> {}, e -> {});

        verify(mockAuth).fetchSignInMethodsForEmail("test@example.com");
    }
}