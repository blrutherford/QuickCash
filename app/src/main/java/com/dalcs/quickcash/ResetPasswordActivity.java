package com.dalcs.quickcash;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ResetPasswordActivity extends AppCompatActivity {

    private EditText etEmail;
    private Button btnSubmit;
    private ProgressBar progress;

    private AuthManager authManager;
    private EmailValidator emailValidator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        etEmail = findViewById(R.id.etEmail);
        btnSubmit = findViewById(R.id.btnSubmit);
        progress = findViewById(R.id.progress);

        authManager = new AuthManager();
        emailValidator = new EmailValidator();

        btnSubmit.setOnClickListener(v -> {
            String email = etEmail.getText() == null ? "" : etEmail.getText().toString().trim();
            handleReset(email);
        });
    }

    private void handleReset(String email) {
        if (!emailValidator.isValid(email)) {
            etEmail.setError("Enter a valid email");
            Toast.makeText(this, "Enter a valid email", Toast.LENGTH_SHORT).show();
            return;
        } else {
            etEmail.setError(null);
        }

        setLoading(true);

        authManager.sendPasswordReset(
                email,
                () -> {
                    setLoading(false);
                    Toast.makeText(this, "Reset email sent. Check your inbox.", Toast.LENGTH_LONG).show();
                },
                e -> {
                    setLoading(false);
                    String msg = (e instanceof java.util.NoSuchElementException)
                            ? "No account found for this email"
                            : (e != null && e.getMessage() != null) ? e.getMessage() : "Failed to send reset email";
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                }
        );
    }

    private void setLoading(boolean loading) {
        btnSubmit.setEnabled(!loading);
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
    }
}
