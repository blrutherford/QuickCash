package com.dalcs.quickcash;

import android.content.Intent;
import android.os.Bundle;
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

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class RegistrationActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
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

        //firebase prereqs
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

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
        regSubmitButton.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {

        //get values from fields
        EditText regEmailEditText = findViewById(R.id.regEmailEditText);
        EditText regPasswordEditText = findViewById(R.id.regPasswordEditText);
        String email = regEmailEditText.getText().toString().trim();
        String password = regPasswordEditText.getText().toString().trim();
        String role = regRoleSpinner.getSelectedItem().toString();

        //validate and set-up toast messages for errors here


        //if everything seems good, then register user
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {

                    if (task.isSuccessful()) {

                        //store user and role in the "users" database
                        String userId = mAuth.getCurrentUser().getUid();
                        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users").child(userId);
                        userRef.setValue(new User(email, role));

                        //successful toast message
                        Toast.makeText(this, "Registration successful!", Toast.LENGTH_SHORT).show();

                        //redirect to login page when finished
                        //startActivity(new Intent(this, LoginActivity.class));
                    }
                    else {
                        Toast.makeText(this, "Registration failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}