package com.dalcs.quickcash.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.firebase.UserCRUD;

import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;

public class RegistrationActivity extends AppCompatActivity {

    private Spinner regRoleSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registration);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //set up role choosing spinner
        regRoleSpinner = findViewById(R.id.regRoleSpinner);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.user_roles,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        regRoleSpinner.setAdapter(adapter);

        //set up listener for register button
        Button regSubmitButton = findViewById(R.id.regSubmitButton);
        regSubmitButton.setOnClickListener(v -> registerButtonClicked());
    }

    private void registerButtonClicked() {

        //get values from fields
        EditText regEmailEditText = findViewById(R.id.regEmailEditText);
        EditText regPasswordEditText = findViewById(R.id.regPasswordEditText);
        String email = regEmailEditText.getText().toString().trim();
        String password = regPasswordEditText.getText().toString().trim();
        String role = regRoleSpinner.getSelectedItem().toString();

        //local validation and toast messages for errors
        if (email.isEmpty()) {
            Toast.makeText(this, "Email is required", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Please enter a valid email", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.isEmpty()) {
            Toast.makeText(this, "Password is required", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        //local validation passed, attempt to register user
        UserCRUD userCRUD = new UserCRUD();
        userCRUD.registerUser(email, password, role)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Registration successful!", Toast.LENGTH_SHORT).show();

                        //redirect to login page upon success
                        Intent intent = new Intent(RegistrationActivity.this, loginActivity.class);
                        startActivity(intent);
                        finish();
                    }
                    //get failure reason from firebase
                    else {
                        Exception firebaseRegException = task.getException();
                        if (firebaseRegException instanceof FirebaseAuthUserCollisionException) {
                            Toast.makeText(this, "Email already in use", Toast.LENGTH_SHORT).show();
                        }
                        else if (firebaseRegException instanceof FirebaseAuthWeakPasswordException) {
                            Toast.makeText(this, "Weak password: " + ((FirebaseAuthWeakPasswordException) firebaseRegException).getReason(), Toast.LENGTH_SHORT).show();
                        }
                        else {
                            Toast.makeText(this, "Registration failed: " + firebaseRegException.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }
}