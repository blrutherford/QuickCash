package com.dalcs.quickcash;

import com.google.firebase.auth.FirebaseAuth;

import java.util.function.Consumer;

public class AuthManager {

    private final FirebaseAuth auth;

    public AuthManager() {
        auth = FirebaseAuth.getInstance();
    }

    public void sendPasswordReset(String email, Consumer<Void> onSuccess, Consumer<Exception> onFailure) {
        auth.fetchSignInMethodsForEmail(email).addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null &&
                    task.getResult().getSignInMethods() != null &&
                    !task.getResult().getSignInMethods().isEmpty()) {

                auth.sendPasswordResetEmail(email)
                        .addOnCompleteListener(resetTask -> {
                            if (resetTask.isSuccessful()) {
                                onSuccess.accept(null);
                            } else {
                                onFailure.accept(resetTask.getException());
                            }
                        });

            } else {
                onFailure.accept(new Exception("No account found with that email"));
            }
        });
    }
}