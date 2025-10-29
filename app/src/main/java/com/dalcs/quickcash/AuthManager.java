//package com.dalcs.quickcash;
//
//import android.util.Log;
//import com.google.firebase.auth.FirebaseAuth;
//import com.google.firebase.auth.SignInMethodQueryResult;
//import java.util.concurrent.Executor;
//import java.util.function.Consumer;
//
//public class AuthManager {
//    private static final String TAG = "AuthManager";
//    private final FirebaseAuth auth;
//    private final Executor executor;
//
//    public AuthManager() { this(FirebaseAuth.getInstance(), Runnable::run); }
//    public AuthManager(FirebaseAuth auth) { this(auth, Runnable::run); }
//    public AuthManager(FirebaseAuth auth, Executor executor) {
//        this.auth = auth;
//        this.executor = executor;
//    }
//
//    public void sendPasswordReset(String email, Runnable onSuccess, Consumer<Exception> onFailure) {
//        if (auth == null) {
//            Log.e(TAG, "FirebaseAuth is null");
//            onFailure.accept(new IllegalStateException("Auth not initialized"));
//            return;
//        }
//        Log.d(TAG, "Checking sign-in methods for: " + email);
//
//        auth.fetchSignInMethodsForEmail(email)
//                .addOnCompleteListener(executor, task -> {
//                    String proj = auth.getApp() != null && auth.getApp().getOptions() != null
//                            ? auth.getApp().getOptions().getProjectId() : "<unknown>";
//                    Log.d(TAG, "Firebase projectId = " + proj + " ; email=" + email);
//
//                    if (!task.isSuccessful()) {
//                        Exception e = task.getException();
//                        Log.e(TAG, "fetchSignInMethods failed", e);
//                        onFailure.accept(e != null ? e : new Exception("Network error"));
//                        return;
//                    }
//
//                    java.util.List<String> methods =
//                            task.getResult() != null ? task.getResult().getSignInMethods() : null;
//                    Log.d(TAG, "signInMethods(" + email + ") = " + methods);
//
//                    if (methods == null || methods.isEmpty()) {
//                        onFailure.accept(new java.util.NoSuchElementException("NO_ACCOUNT"));
//                        return;
//                    }
//                    if (!methods.contains("password")) {
//                        onFailure.accept(new IllegalStateException("ACCOUNT_HAS_NO_PASSWORD"));
//                        return;
//                    }
//
//                    auth.sendPasswordResetEmail(email)
//                            .addOnCompleteListener(executor, resetTask -> {
//                                if (resetTask.isSuccessful()) {
//                                    Log.d(TAG, "Password reset email sent");
//                                    onSuccess.run();
//                                } else {
//                                    Exception e = resetTask.getException();
//                                    Log.e(TAG, "sendPasswordResetEmail failed", e);
//                                    onFailure.accept(e != null ? e : new Exception("Failed to send reset email"));
//                                }
//                            });
//                });
//    }
//}
