package com.dalcs.quickcash.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import android.widget.Button;
import android.view.View;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.firebase.UserCRUD;
import com.dalcs.quickcash.firebase.UserCRUD;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;


public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser == null) {
            goToLogin();
            return;
        }

        UserCRUD userCRUD = new UserCRUD();
        userCRUD.getRole(new UserCRUD.RoleCallback() {
            @Override
            public void onRoleReceived(String role) {
                redirectUser(role);
            }

            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error fetching user role", e);
                Toast.makeText(MainActivity.this, "Could not fetch user role. Logging out.", Toast.LENGTH_SHORT).show();
                FirebaseAuth.getInstance().signOut();
                goToLogin();
            }
        });
    }

    private void redirectUser(String role) {
        Intent intent;
        if ("Employer".equals(role)) {
            intent = new Intent(this, EmployerDashboardActivity.class);
        } else if ("Employee".equals(role)) {
            intent = new Intent(this, EmployeeDashboardActivity.class);
        } else {
            Toast.makeText(this, "Unknown user role: " + role, Toast.LENGTH_SHORT).show();
            goToLogin();
            return;
        }
        startActivity(intent);
        finish();
    }


    private void goToLogin() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
}
