package com.dalcs.quickcash.util;

import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.SignInMethodQueryResult;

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

    public void sendPasswordReset(
            String email,
            Runnable onSuccess,
            Consumer<Exception> onFailure
    ) {
        try {
            Task<SignInMethodQueryResult> checkTask = auth.fetchSignInMethodsForEmail(email);
            // Support both “already complete” and “listener-based” fakes
            if (checkTask.isComplete()) {
                handleCheck(email, checkTask, onSuccess, onFailure);
            } else {
                checkTask.addOnCompleteListener(t ->
                        handleCheck(email, t, onSuccess, onFailure));
            }
        } catch (Exception e) {
            post.execute(() -> onFailure.accept(e));
        }
    }

    private void handleCheck(
            String email,
            Task<SignInMethodQueryResult> resultTask,
            Runnable onSuccess,
            Consumer<Exception> onFailure
    ) {
        if (!resultTask.isSuccessful()) {
            post.execute(() -> onFailure.accept(
                    resultTask.getException() != null
                            ? resultTask.getException()
                            : new RuntimeException("fetchSignInMethods failed")));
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
        if (resetTask.isComplete()) {
            finishReset(resetTask, onSuccess, onFailure);
        } else {
            resetTask.addOnCompleteListener(t -> finishReset(t, onSuccess, onFailure));
        }
    }

    private void finishReset(
            Task<Void> t,
            Runnable onSuccess,
            Consumer<Exception> onFailure
    ) {
        if (t.isSuccessful()) {
            post.execute(onSuccess);
        } else {
            post.execute(() -> onFailure.accept(
                    t.getException() != null ? t.getException()
                            : new RuntimeException("sendPasswordResetEmail failed")));
        }
    }
}
