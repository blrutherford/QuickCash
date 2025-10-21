package com.dalcs.quickcash;

import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;

import java.util.function.Consumer;

public class AuthManager {

    private final FirebaseAuth auth;

    public AuthManager() {
        auth = FirebaseAuth.getInstance();
    }

    //String emailTest; // Use signed in email to replace emailTest

    public AuthManager(FirebaseAuth auth) {
        this.auth = auth;
    }

    public void sendPasswordReset(String email, Runnable onSuccess, Consumer<Exception> onFailure) {
        auth.fetchSignInMethodsForEmail(email).addOnCompleteListener(task -> {
            //Log.d("test", String.valueOf(task.isSuccessful()));
//            if (task.isSuccessful() && task.getResult() != null &&
//                    task.getResult().getSignInMethods() != null &&
//                    !task.getResult().getSignInMethods().isEmpty()) {

            if (task.isSuccessful()
                    && task.getResult() != null
                    && task.getResult().getSignInMethods() != null
                    && !task.getResult().getSignInMethods().isEmpty()) {
                Log.d("test1", String.valueOf(task.isSuccessful()));

                auth.sendPasswordResetEmail(email)
                        .addOnCompleteListener(resetTask -> {
                            if (resetTask.isSuccessful()) {
                                Log.d("test2", String.valueOf(task.isSuccessful()));
                                onSuccess.run();
                            } else {
                                onFailure.accept(resetTask.getException());
                            }
                        });
            } else {
                onFailure.accept(new Exception("No account found with that email"));
            }

            Log.d("AuthManager", "Sign-in methods for " + email + ": " + task.getResult().getSignInMethods());

        });
    }
}