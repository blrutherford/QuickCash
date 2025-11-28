package com.dalcs.quickcash.ui;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.dalcs.quickcash.R;

import com.dalcs.quickcash.firebase.JobCRUD;

public class ApplicationActivity extends AppCompatActivity {

    private EditText etCoverLetter;
    private Button btnSubmit;
    private String jobTitle;
    private JobCRUD jobCRUD;

    @Override // runs when activity is created
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_application);

        etCoverLetter = findViewById(R.id.etCoverLetter);
        btnSubmit = findViewById(R.id.btnSubmitApplication);

        jobTitle = getIntent().getStringExtra("jobTitle");

        jobCRUD = new JobCRUD();

        btnSubmit.setOnClickListener(v -> {
            String coverLetter = etCoverLetter.getText().toString().trim();

            if (coverLetter.isEmpty()) {
                Toast.makeText(this, "Cover letter cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }

            jobCRUD.submitApplication(
                    jobTitle,
                    coverLetter,
                    () -> {
                        Toast.makeText(this, "Application sent successfully", Toast.LENGTH_SHORT).show();
                        finish();
                    },
                    e -> Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
            );
        });
    }
}