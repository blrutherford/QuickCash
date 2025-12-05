package com.dalcs.quickcash.firebase;

import androidx.annotation.NonNull;

import com.dalcs.quickcash.model.User;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class UserCRUD {

    private final FirebaseAuth mAuth;
    private final DatabaseReference usersDbRef;

    public UserCRUD() {
        mAuth = FirebaseAuth.getInstance();
        usersDbRef = FirebaseDatabase.getInstance().getReference("users");
    }

    public String loginWithEmailAndPassword(String email, String password){
        String message = "";
        AuthResult result = mAuth.signInWithEmailAndPassword(email, password).getResult();
        message = result.toString();
        return message;
    }

    public interface LoginCallBack {
        void onLoginResult(String message, boolean success);
    }

    public interface OnUserLoadedListener {
        void onUserLoaded(User user);
        void onError(Exception e);
    }
    public void loginWithEmailAndPassword(String email, String password, LoginCallBack callBack){
        mAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
            if (task.isSuccessful()){
                String userEmail = mAuth.getCurrentUser() != null
                        ? mAuth.getCurrentUser().getEmail()
                        : "Unknown email";
                callBack.onLoginResult("Successful Login", true);
            } else {
                Exception e = task.getException();
                String message = e.getMessage();
                callBack.onLoginResult(message, false);
            }
        });
    }

    public boolean isUserLoggedIn(){
        return mAuth.getCurrentUser() != null;
    }
    public Task<AuthResult> registerUser(String firstName, String lastName, String email, String password, String role) {
        return mAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    String uid = authResult.getUser().getUid();
                    User user = new User(firstName, lastName, email, role);
                    usersDbRef.child(uid).setValue(user);
                });
    }

    public String getUserId(){
        String userId;
        try {
            userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        } catch (NullPointerException e) {
            userId = "";
        }

        return userId;
    }

    public static String getUserEmail(){
        if (FirebaseAuth.getInstance().getCurrentUser() != null){
            return FirebaseAuth.getInstance().getCurrentUser().getEmail();
        }
        return null;
    }


    //create interface to collect role of current user
    public interface RoleCallback {
        void onRoleReceived(String role);
        void onError(Exception e);
    }

    //get users current role
    public void getRole(RoleCallback callback){
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference roleRef = FirebaseDatabase.getInstance().getReference("users")
                .child(uid).child("role");
        roleRef.get().addOnSuccessListener(dataSnapshot -> {
            String role = dataSnapshot.getValue(String.class);
            callback.onRoleReceived(role);
        }).addOnFailureListener(e -> {
            callback.onError(e);
        });
    }

    //update role in Firebase
    public void updateRole(String email, String newRole){
        String currEmail = getUserEmail();
        if(currEmail.equals(email)){
            String uid = getUserId();
            if (!uid.isEmpty()){
                usersDbRef.child(uid).child("role").setValue(newRole);
            }
        }
    }

    public void getUserById(String userId, @NonNull OnUserLoadedListener listener) {
        usersDbRef.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    User user = snapshot.getValue(User.class);
                    listener.onUserLoaded(user);
                } else {
                    listener.onError(new Exception("User not found."));
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                listener.onError(error.toException());
            }
        });
    }
}
