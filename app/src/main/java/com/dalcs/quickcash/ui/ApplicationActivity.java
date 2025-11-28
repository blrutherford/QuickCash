package com.dalcs.quickcash.ui;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.dalcs.quickcash.R;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.HashMap;
import java.util.Map;

public class ApplicationActivity extends AppCompatActivity {

    private EditText etCoverLetter;
    private Button btnSubmit;
    private String jobTitle;

    @Override // runs when activity is created
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_application);

        etCoverLetter = findViewById(R.id.etCoverLetter);
        btnSubmit = findViewById(R.id.btnSubmitApplication);

        jobTitle = getIntent().getStringExtra("jobTitle");

        btnSubmit.setOnClickListener(v -> {
            String coverLetter = etCoverLetter.getText().toString().trim();

            if (coverLetter.isEmpty()) {
                Toast.makeText(this, "Cover letter cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }

            saveToFirebase(coverLetter);
        });
    }

    // saves application to firebase with relevant toast message
    private void saveToFirebase(String coverLetter) {
        FirebaseDatabase db = FirebaseDatabase.getInstance();
        DatabaseReference ref = db.getReference("jobApplications").push();

        String formattedDate = new SimpleDateFormat("MMM dd, yyyy 'at' h:mm a", Locale.getDefault())
                .format(new Date());

        Map<String, Object> data = new HashMap<>();
        data.put("coverLetter", coverLetter);
        data.put("jobTitle", jobTitle);
        data.put("appliedAt", formattedDate);

        ref.setValue(data)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Application sent successfully", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}

