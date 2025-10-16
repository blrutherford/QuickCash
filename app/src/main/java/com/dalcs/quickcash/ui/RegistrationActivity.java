package com.dalcs.quickcash.ui;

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

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.firebase.UserCRUD;

import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import java.util.regex.Pattern;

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
        regSubmitButton.setOnClickListener(v -> checkValidityThenRegister());
    }

    private void checkValidityThenRegister() {

        //get values from fields
        EditText regEmailEditText = findViewById(R.id.regEmailEditText);
        EditText regPasswordEditText = findViewById(R.id.regPasswordEditText);
        String email = regEmailEditText.getText().toString().trim();
        String password = regPasswordEditText.getText().toString().trim();
        String role = regRoleSpinner.getSelectedItem().toString();

        //validate and set-up toast messages for errors here
        if (isEmpty(email) || isEmpty(password) || regRoleSpinner.getSelectedItem() == null) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            Toast.makeText(this, "Invalid email format", Toast.LENGTH_SHORT).show();
            return;
        }

        if ("Select role".equalsIgnoreCase(role)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        //if everything seems valid, then register user
        UserCRUD userCRUD = new UserCRUD();
        userCRUD.registerUser(email, password, role)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Registration successful!", Toast.LENGTH_SHORT).show();

                        //redirect to login page upon success
                        Intent intent = new Intent(RegistrationActivity.this, loginActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(this, "Registration failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
    //Judge the format of the email
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    //Determine the user's email address filling status
    private String mapFirebaseError(Throwable t) {
        if (t instanceof FirebaseAuthUserCollisionException) {
            return "Email already in use";
        }
        if (t instanceof FirebaseAuthException) {
            String code = ((FirebaseAuthException) t).getErrorCode();
            if ("ERROR_INVALID_EMAIL".equals(code))          return "Invalid email format";
            if ("ERROR_WEAK_PASSWORD".equals(code))          return "Password too weak";
            if ("ERROR_NETWORK_REQUEST_FAILED".equals(code)) return "Network error. Please try again.";
        }
        return "Registration failed. Please try again.";
    }
}