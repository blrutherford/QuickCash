package com.dalcs.quickcash.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.util.EmailValidator;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException;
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
        emailAuth = authEmail();

        if (TextUtils.isEmpty(emailAuth)) {
            Toast.makeText(this, "Please log in first.", Toast.LENGTH_LONG).show();
            return;
        }
        if (!emailValidator.isValid(email)) {
            etEmail.setError("Enter a valid email");
            Toast.makeText(this, "Enter a valid email", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!normalizeEmail(email).equals(emailAuth)) {
            etEmail.setError("Enter current account's email");
            Toast.makeText(this, "Enter current account's email", Toast.LENGTH_SHORT).show();
            return;
        }

        // Email confirmed – open password form
        showPasswordFormDialog(emailAuth);
    }

    private void showPasswordFormDialog(String email) {
        // Build the form
        int pad = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics());

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(pad, pad, pad, 0);

        EditText etCurrent = new EditText(this);
        etCurrent.setHint("Current password");
        etCurrent.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        container.addView(etCurrent);

        EditText etNew = new EditText(this);
        etNew.setHint("New password");
        etNew.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        container.addView(etNew);

        EditText etConfirm = new EditText(this);
        etConfirm.setHint("Confirm new password");
        etConfirm.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        container.addView(etConfirm);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Reset Password")
                .setMessage(email)
                .setView(container)
                .setPositiveButton("Update", null)
                .setNegativeButton("Cancel", (d, w) -> d.dismiss())
                .create();

        dialog.setOnShowListener(dlg -> {
            Button positive = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            positive.setOnClickListener(v -> tryUpdatePassword(email, etCurrent, etNew, etConfirm, dialog));
        });

        dialog.show();
    }

    private void tryUpdatePassword(String email,
                                   EditText etCurrent,
                                   EditText etNew,
                                   EditText etConfirm,
                                   AlertDialog dialog) {

        String cur = safeText(etCurrent);
        String p1  = safeText(etNew);
        String p2  = safeText(etConfirm);

        if (!isStrong(p1)) {
            etNew.setError("Min 8 chars, include letters & digits");
            return;
        }
        if (!p1.equals(p2)) {
            etConfirm.setError("Passwords do not match");
            return;
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Please log in again.", Toast.LENGTH_LONG).show();
            return;
        }

        btnSubmit.setEnabled(false);

        user.updatePassword(p1).addOnCompleteListener(t -> {
            if (t.isSuccessful()) {
                onPasswordUpdated(dialog);
            } else if (t.getException() instanceof FirebaseAuthRecentLoginRequiredException) {
                // Need re-auth then retry update
                if (TextUtils.isEmpty(cur)) {
                    etCurrent.setError("Enter current password to verify");
                    btnSubmit.setEnabled(true);
                    return;
                }
                user.reauthenticate(EmailAuthProvider.getCredential(email, cur))
                        .addOnCompleteListener(auth -> {
                            if (auth.isSuccessful()) {
                                user.updatePassword(p1).addOnCompleteListener(retry -> {
                                    if (retry.isSuccessful()) onPasswordUpdated(dialog);
                                    else onPasswordFailed();
                                });
                            } else {
                                etCurrent.setError("Wrong current password");
                                btnSubmit.setEnabled(true);
                            }
                        });
            } else {
                onPasswordFailed();
            }
        });
    }

    private void onPasswordUpdated(AlertDialog dialog) {
        Toast.makeText(this, "Password updated. Please log in again.", Toast.LENGTH_LONG).show();
        FirebaseAuth.getInstance().signOut();
        if (dialog != null) dialog.dismiss();
        // Jump back to login page and clear affinity to avoid go back to logged in page.
        Intent i = new Intent(this, com.dalcs.quickcash.ui.LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
            | Intent.FLAG_ACTIVITY_CLEAR_TASK
            | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(i);
        finish();

    }

    private void onPasswordFailed() {
        Toast.makeText(this, "Failed to update password. Try again.", Toast.LENGTH_LONG).show();
        btnSubmit.setEnabled(true);
    }

    private String authEmail() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null && !TextUtils.isEmpty(user.getEmail())) {
            return normalizeEmail(user.getEmail());
        }
        return "";
    }

    private static String normalizeEmail(String s) {
        return s == null ? "" : s.trim().toLowerCase(Locale.US);
    }

    private static String safeText(EditText e) {
        return e == null ? "" : e.getText().toString().trim();
    }

    // Local check to avoid extra utils
    private static boolean isStrong(String s) {
        if (s == null || s.length() < 8) return false;
        boolean hasL = false, hasD = false;
        for (char c : s.toCharArray()) {
            if (Character.isLetter(c)) hasL = true;
            if (Character.isDigit(c)) hasD = true;
        }
        return hasL && hasD;
    }
}
