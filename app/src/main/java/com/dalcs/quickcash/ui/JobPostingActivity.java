package com.dalcs.quickcash.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import com.dalcs.quickcash.util.Validator;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.firebase.JobCRUD;
import com.dalcs.quickcash.firebase.UserCRUD;
import com.dalcs.quickcash.util.Job;
import com.google.android.material.snackbar.BaseTransientBottomBar;
import com.google.android.material.snackbar.Snackbar;

/**
 * Employer screen for posting a new job.
 *
 * <p>Collects job information, validates it and writes the job
 * into Realtime Database using JobCRUD.</p>
 */
public class JobPostingActivity extends AppCompatActivity {

    // 1. Define UI Elements
    private EditText jobNameEditText;
    private EditText jobDescriptionEditText;
    private EditText jobLocationEditText;
    private EditText payRateEditText; // Added this from previous steps
    private Spinner jobCategorySpinner;
    private Button submitJobButton;

    private JobCRUD jobCRUD;
    private UserCRUD userCRUD;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_job_posting);

        // Initialize the CRUD helper
        jobCRUD = new JobCRUD();
        userCRUD = new UserCRUD();


        // 2. Initialize UI elements
        jobNameEditText = findViewById(R.id.jobNameEditText);
        jobDescriptionEditText = findViewById(R.id.jobDescriptionEditText);
        jobLocationEditText = findViewById(R.id.jobLocationEditText);
        payRateEditText = findViewById(R.id.payRateEditText);
        jobCategorySpinner = findViewById(R.id.jobCategorySpinner);
        submitJobButton = findViewById(R.id.submitJobButton);

        // 3. Set the Click Listener for the Submit Button
        submitJobButton.setOnClickListener(v -> postJobIfValid());
    }
        /**
         * This new method reads data from the form and uses JobFormValidator
         * to check each field before attempting to post the job.
         */
    private void postJobIfValid() {
        String title = jobNameEditText.getText().toString().trim();
        String description = jobDescriptionEditText.getText().toString().trim();
        String location = jobLocationEditText.getText().toString().trim();
        String payRate = payRateEditText.getText().toString().trim();
        String category = jobCategorySpinner.getSelectedItem().toString();

        // --- REFACTORED VALIDATION LOGIC ---
        // Check each field using the validator and show a specific error message.
        if (Validator.isStringEmpty(title)) {
            Snackbar.make(submitJobButton, R.string.error_invalid_job_title , BaseTransientBottomBar.LENGTH_LONG).show();
            return;
        }

        if (Validator.isStringEmpty(description)) {
            Snackbar.make(submitJobButton, R.string.error_invalid_job_description , BaseTransientBottomBar.LENGTH_LONG).show();
            return;
        }

        if (Validator.isStringEmpty(location)) {
            Snackbar.make(submitJobButton, R.string.error_invalid_job_location , BaseTransientBottomBar.LENGTH_LONG).show();
            return;
        }

        if (!Validator.isPayRateValid(payRate)) {
            Snackbar.make(submitJobButton, R.string.error_invalid_pay_rate, BaseTransientBottomBar.LENGTH_LONG).show();
            return;
        }

        String posterId = userCRUD.getUserId();
        if (posterId == null) {
            Snackbar.make(submitJobButton, R.string.error_invalid_user_posting_job, BaseTransientBottomBar.LENGTH_LONG).show();
            return;
        }

        // If all checks pass, proceed to create and post the job.
        long currentTimeMillis = System.currentTimeMillis();
        Job newJob = new Job(title, description, payRate, location, category, posterId, currentTimeMillis);

        postNewJob(newJob);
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
