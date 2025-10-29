package com.dalcs.quickcash;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.SignInMethodQueryResult;
import com.google.android.gms.tasks.Task;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

public class AuthManager {

    private final FirebaseAuth auth;
    private final Executor post;

    public AuthManager(FirebaseAuth auth, Executor postToMain) {
        this.auth = auth;
        this.post = postToMain;
    }

    public void sendPasswordReset(String email, Runnable onSuccess, Consumer<Exception> onFailure) {
        try {
            Task<SignInMethodQueryResult> checkTask = auth.fetchSignInMethodsForEmail(email);
            checkTask.addOnCompleteListener(resultTask -> {
                if (!resultTask.isSuccessful()) {
                    post.execute(() -> onFailure.accept(resultTask.getException()));
                    return;
                }

                List<String> methods = resultTask.getResult() != null
                        ? resultTask.getResult().getSignInMethods()
                        : null;

                boolean exists = methods != null && !methods.isEmpty();
                if (!exists) {
                    post.execute(() -> onFailure.accept(
                            new RuntimeException("No account found for " + email)));
                    return;
                }

                Task<Void> resetTask = auth.sendPasswordResetEmail(email);
                resetTask.addOnCompleteListener(t -> {
                    if (t.isSuccessful()) post.execute(onSuccess);
                    else post.execute(() -> onFailure.accept(t.getException()));
                });
            });
        } catch (Exception e) {
            // Ensures JVM unit tests don't crash on Android SDK calls
            post.execute(() -> onFailure.accept(e));
        }
    }
}
