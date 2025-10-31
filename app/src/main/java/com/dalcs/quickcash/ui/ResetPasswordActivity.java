package com.dalcs.quickcash.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.dalcs.quickcash.util.EmailValidator;
import com.dalcs.quickcash.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.Locale;

public class ResetPasswordActivity extends AppCompatActivity {

    private EditText etEmail;
    private Button btnSubmit;
    private EmailValidator emailValidator;
    private String emailAuth;
    private static final String TAG = "ResetPasswordUI";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        etEmail = findViewById(R.id.etEmail);
        btnSubmit = findViewById(R.id.btnSubmit);

        emailValidator = new EmailValidator();

        btnSubmit.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            handleReset(email);
        });
    }

    private void handleReset(String email) {
        emailAuth= authEmail();
        if (!email.equals(emailAuth)) {
            if (!emailValidator.isValid(email)) {
                etEmail.setError("Enter a valid email");
                Toast.makeText(this, "Enter a valid email", Toast.LENGTH_SHORT).show();
            }else {
                Toast.makeText(this, "Enter current account's email", Toast.LENGTH_SHORT).show();
            }
            return;
        }
        btnSubmit.setEnabled(false);

        FirebaseAuth auth = FirebaseAuth.getInstance();
        auth.fetchSignInMethodsForEmail(emailAuth).addOnCompleteListener(t -> {
            java.util.List<String> methods = (t.isSuccessful() && t.getResult()!=null) ? t.getResult().getSignInMethods() : null;
            android.util.Log.d("ResetPwd", "providers=" + methods);

            // Anti-enumeration: always attempt to send; show generic success.
            auth.sendPasswordResetEmail(emailAuth).addOnCompleteListener(send -> {
                btnSubmit.setEnabled(true);
                if (send.isSuccessful()) {
                    Toast.makeText(this, "A reset email has been sent", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, "Failed to send reset email", Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    private String authEmail() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null && !TextUtils.isEmpty(user.getEmail())) {
            return normalizeEmail(user.getEmail());     // source of truth when signed in
        }
        return "No account found for this email";
    }

    private static String normalizeEmail(String s) {
        return s == null ? "" : s.trim().toLowerCase(Locale.US);
    }

}