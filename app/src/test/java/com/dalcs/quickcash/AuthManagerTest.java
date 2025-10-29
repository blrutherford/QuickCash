package com.dalcs.quickcash;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.SignInMethodQueryResult;

import org.junit.Test;
import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicBoolean;

public class AuthManagerTest {

    @Test
    public void sendPasswordReset_success_invokesOnSuccess() {
        FirebaseAuth mockAuth = mock(FirebaseAuth.class);

        // 1) fetch Sign-In Methods → non-empty list (account exists)
        SignInMethodQueryResult result = mock(SignInMethodQueryResult.class);
        when(result.getSignInMethods()).thenReturn(Arrays.asList("password"));
        Task<SignInMethodQueryResult> fetchTask = Tasks.forResult(result);
        when(mockAuth.fetchSignInMethodsForEmail("test@example.com")).thenReturn(fetchTask);

        // 2) sendPasswordResetEmail → success
        Task<Void> resetTask = Tasks.forResult((Void) null);
        when(mockAuth.sendPasswordResetEmail("test@example.com")).thenReturn(resetTask);

        AuthManager manager = new AuthManager(mockAuth, Runnable::run);
        AtomicBoolean ok = new AtomicBoolean(false);

        manager.sendPasswordReset("test@example.com", () -> ok.set(true), e -> {});

        assertTrue(ok.get());
        verify(mockAuth).fetchSignInMethodsForEmail("test@example.com");
        verify(mockAuth).sendPasswordResetEmail("test@example.com");
    }

    @Test
    public void sendPasswordReset_notFound_invokesOnFailure() {
        FirebaseAuth mockAuth = mock(FirebaseAuth.class);

        // fetch Sign-In Methods → empty (no account)
        SignInMethodQueryResult result = mock(SignInMethodQueryResult.class);
        when(result.getSignInMethods()).thenReturn(Collections.emptyList());
        Task<SignInMethodQueryResult> fetchTask = Tasks.forResult(result);
        when(mockAuth.fetchSignInMethodsForEmail("ghost@example.com")).thenReturn(fetchTask);

        AuthManager manager = new AuthManager(mockAuth, Runnable::run);
        AtomicBoolean failed = new AtomicBoolean(false);

        manager.sendPasswordReset("ghost@example.com", () -> {}, e -> failed.set(true));

        assertTrue(failed.get());
        verify(mockAuth).fetchSignInMethodsForEmail("ghost@example.com");
        verify(mockAuth, never()).sendPasswordResetEmail(anyString());
    }
}
