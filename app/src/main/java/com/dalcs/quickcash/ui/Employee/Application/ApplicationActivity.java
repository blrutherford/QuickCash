package com.dalcs.quickcash.ui.Employee.Application;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.firebase.ApplicationCRUD;
import com.dalcs.quickcash.model.Job;


public class ApplicationActivity extends AppCompatActivity {

    private EditText etCoverLetter;
    private Button btnSubmit;
    private Job job;
    private ApplicationCRUD applicationCRUD;

    // runs when activity is created
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_application);

        etCoverLetter = findViewById(R.id.etCoverLetter);
        btnSubmit = findViewById(R.id.btnSubmitApplication);

        job = (Job) getIntent().getSerializableExtra("JOB_OBJECT");
        if (job == null || job.getJobId() == null) {
            Toast.makeText(this, "Error: Job information is missing. Cannot apply.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        applicationCRUD = new ApplicationCRUD();

        btnSubmit.setOnClickListener(v -> {
            String coverLetter = etCoverLetter.getText().toString().trim();

            if (coverLetter.isEmpty()) {
                Toast.makeText(this, "Cover letter cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }

            saveToFirebase(coverLetter);
        });
    }

    //sends cover letter application via applicationCRUD
    private void saveToFirebase(String coverLetter) {
        applicationCRUD.submitApplication(
                job.getJobId(),
                job.getTitle(),
                coverLetter,
                () -> {
                    Toast.makeText(this, "Application sent successfully", Toast.LENGTH_SHORT).show();
                    finish();
                },
                e -> Toast.makeText(
                        this,
                        "Failed: " + e.getMessage(),
                        Toast.LENGTH_SHORT
                ).show()
        );
    }
}
