package com.dalcs.quickcash;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ResetPasswordActivity extends AppCompatActivity {

    private EditText etEmail;
    private Button btnSubmit;
    private AuthManager authManager;
    private EmailValidator emailValidator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        etEmail = findViewById(R.id.etEmail);
        btnSubmit = findViewById(R.id.btnSubmit);

        authManager = new AuthManager();
        emailValidator = new EmailValidator();

        btnSubmit.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            handleReset(email);
        });
    }

    private void handleReset(String email) {
        if (!emailValidator.isValid(email)) {
            Toast.makeText(this, "Enter a valid email", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSubmit.setEnabled(false);

        authManager.sendPasswordReset(email,
                unused -> {
                    Toast.makeText(ResetPasswordActivity.this,
                            "Reset email sent. Check your inbox.",
                            Toast.LENGTH_LONG).show();
                    finish();
                },
                e -> {
                    Toast.makeText(ResetPasswordActivity.this,
                            e != null ? e.getMessage() : "Failed to send reset email",
                            Toast.LENGTH_LONG).show();
                    btnSubmit.setEnabled(true);
                }
        );
    }
}