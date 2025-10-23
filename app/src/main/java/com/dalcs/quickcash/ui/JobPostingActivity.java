package com.dalcs.quickcash.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.firebase.JobCRUD;
import com.dalcs.quickcash.firebase.UserCRUD;
import com.dalcs.quickcash.util.Job;

// No more Firebase imports needed here!

public class JobPostingActivity extends AppCompatActivity {

    // 1. Define UI Elements
    private EditText jobNameEditText;
    private EditText jobDescriptionEditText;
    private EditText jobLocationEditText;
    private EditText payRateEditText; // Added this from previous steps
    private Spinner jobCategorySpinner;
    private Button submitJobButton;

    // A single instance of JobCRUD to handle database operations
    private JobCRUD jobCRUD;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_job_posting);

        // Initialize the CRUD helper
        jobCRUD = new JobCRUD();


        // 2. Initialize UI elements
        jobNameEditText = findViewById(R.id.jobNameEditText);
        jobDescriptionEditText = findViewById(R.id.jobDescriptionEditText);
        jobLocationEditText = findViewById(R.id.jobLocationEditText);
        payRateEditText = findViewById(R.id.payRateEditText);
        jobCategorySpinner = findViewById(R.id.jobCategorySpinner);
        submitJobButton = findViewById(R.id.submitJobButton);

        // 3. Set the Click Listener for the Submit Button
        submitJobButton.setOnClickListener(v -> {
            String title = jobNameEditText.getText().toString().trim();
            String description = jobDescriptionEditText.getText().toString().trim();
            String location = jobLocationEditText.getText().toString().trim();
            String payRate = payRateEditText.getText().toString().trim();
            String category = jobCategorySpinner.getSelectedItem().toString();

            // Placeholder employerId
            String posterId = UserCRUD.getUserId();

            // Basic Validation
            if (title.isEmpty() || description.isEmpty() || location.isEmpty() || payRate.isEmpty()) {
                Toast.makeText(JobPostingActivity.this, "Please fill out all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // Create the Job object (the Model)
            long currentTimeMillis = System.currentTimeMillis();
            Job newJob = new Job(title, description, payRate, location, category, posterId, currentTimeMillis);

            // Pass the job object to the CRUD class to handle posting
            postNewJob(newJob);
        });
    }

    /**
     * This method now uses JobCRUD to post the job to Firebase.
     * The Firebase logic is completely gone from the activity.
     */
    public void postNewJob(Job newJob) {
        jobCRUD.postJob(newJob,
                // Success listener
                () -> {
                    Toast.makeText(JobPostingActivity.this, "Job posted successfully!", Toast.LENGTH_LONG).show();
                    finish(); // Closes the activity
                },
                // Failure listener
                e -> Toast.makeText(JobPostingActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show()
        );
    }
}
