package com.dalcs.quickcash;

import com.google.firebase.auth.FirebaseAuth;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

public class AuthManager {

    private final FirebaseAuth auth;
    private final Executor executor;
    public AuthManager() {
        this(FirebaseAuth.getInstance(), Runnable::run);
    }
    public AuthManager(FirebaseAuth auth) {
        this(auth, Runnable::run);
    }
    public AuthManager(FirebaseAuth auth, Executor executor) {
        this.auth = auth;
        this.executor = executor;
    }

    public void sendPasswordReset(String email, Runnable onSuccess, Consumer<Exception> onFailure) {
        auth.fetchSignInMethodsForEmail(email)
                .addOnCompleteListener(executor, task -> {
                    if (!task.isSuccessful()) {
                        onFailure.accept(task.getException() != null
                                ? task.getException()
                                : new Exception("Network error while checking email"));
                        return;
                    }
                    if (task.getResult() == null || task.getResult().getSignInMethods() == null) {
                        onFailure.accept(new Exception("Unexpected response from server"));
                        return;
                    }
                    if (task.getResult().getSignInMethods().isEmpty()) {
                        onFailure.accept(new java.util.NoSuchElementException("NO_ACCOUNT"));
                        return;
                    }

                    auth.sendPasswordResetEmail(email)
                            .addOnCompleteListener(executor, resetTask -> {
                                if (resetTask.isSuccessful()) {
                                    onSuccess.run();
                                } else {
                                    onFailure.accept(resetTask.getException() != null
                                            ? resetTask.getException()
                                            : new Exception("Failed to send reset email"));
                                }
                            });
                });
    }
}