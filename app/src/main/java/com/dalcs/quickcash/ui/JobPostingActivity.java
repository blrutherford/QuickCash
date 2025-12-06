package com.dalcs.quickcash.ui;

import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.dalcs.quickcash.util.JobNotificationHelper;
import com.dalcs.quickcash.util.Validator;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.firebase.JobCRUD;
import com.dalcs.quickcash.firebase.UserCRUD;
import com.dalcs.quickcash.util.Job;
import com.google.android.material.snackbar.BaseTransientBottomBar;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;
import java.util.Locale;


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
        String Location1 = location;
        String[] x = Location1.split(",");
        String Postal;

        if (x.length >= 4) {
            String y = x[3];

            if (y != null) {
                y = y.trim();
                y = y.replaceAll("\\s+", "");
                Postal = y;
            }else {
                Postal = null;
            }
        }else {
            Postal = null;
        }
        //get post code from location

        new Thread(() -> {
            Geocoder geocoder = new Geocoder(JobPostingActivity.this, Locale.CANADA);
            try {
                List<Address> result = geocoder.getFromLocationName(Location1, 1);
                if (result == null || result.isEmpty()) {
                    runOnUiThread(() -> {
                        submitJobButton.setEnabled(true);
                        Toast.makeText(JobPostingActivity.this, "Address not found. Check again.", Toast.LENGTH_LONG).show();
                    });
                    return;
                }
                //find address from location, and check address is in canada or not or invaild.

                Address address = result.get(0);

                if (address.getCountryCode() == null || !"CA".equalsIgnoreCase(address.getCountryCode())) {
                    runOnUiThread(() -> {
                        submitJobButton.setEnabled(true);
                        Toast.makeText(JobPostingActivity.this, "Address must be in Canada.", Toast.LENGTH_LONG).show();
                    });
                    return;
                }
                // get country number like CA, US. and check it is must CA

                String geoPostal = address.getPostalCode();

                if (Postal != null && geoPostal != null) {
                    String geoNormalized = geoPostal.replaceAll("\\s+", "");
                    if (!geoNormalized.equalsIgnoreCase(Postal)) {
                        runOnUiThread(() -> {
                            submitJobButton.setEnabled(true);
                            Toast.makeText(JobPostingActivity.this, "Postal code no match address.", Toast.LENGTH_LONG).show();
                        });
                        return;
                    }
                }
                //get post code, and check the post code is this adress, if not return the message.

                runOnUiThread(() -> {
                    submitJobButton.setEnabled(true);

                    long currentTimeMillis = System.currentTimeMillis();
                    Job newJob = new Job(title, description, payRate, Location1, category, posterId, currentTimeMillis);

                    postNewJob(newJob);
                });

                //if all real, it is post.

            } catch (Exception e) {
                runOnUiThread(() -> {
                    submitJobButton.setEnabled(true);
                    Toast.makeText(JobPostingActivity.this, "Fail! Check your network.", Toast.LENGTH_LONG).show();
                });
            }
            //if fail, return the message.
        }).start();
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
                    JobNotificationHelper helper = new JobNotificationHelper(this);
                    helper.sendNotifToDevice(newJob.getTitle(), newJob.getLocation(), newJob.getJobId());
                    finish(); // Closes the activity
                },
                // Failure listener
                e -> Toast.makeText(JobPostingActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show()
        );
    }
}
