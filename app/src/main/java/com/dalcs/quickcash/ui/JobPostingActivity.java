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
    private EditText payRateEditText;
    private Spinner jobCategorySpinner;
    private Button submitJobButton;

    private JobCRUD jobCRUD;
    private UserCRUD userCRUD;

    private interface LocationVerificationListener {
        void onLocationVerified();
        void onLocationError(String errorMessage);
    }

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

        // All local form validations passed. Now, create the job object and verify its location.
        Job newJob = new Job(title, description, payRate, location, category, posterId, System.currentTimeMillis());

        submitJobButton.setEnabled(false);

        verifyLocationAsync(newJob, new LocationVerificationListener() {
            @Override
            public void onLocationVerified() {
                postNewJob(newJob);
            }

            @Override
            public void onLocationError(String errorMessage) {
                Toast.makeText(JobPostingActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                submitJobButton.setEnabled(true);
            }
        });
    }

    /**
     * FIX: Renamed and refactored. This method's ONLY responsibility is to verify the location.
     * It uses a listener to communicate the result asynchronously.
     * @param newJob The Job object containing the location to verify.
     * @param listener The callback to be invoked with the verification result.
     */
    private void verifyLocationAsync(Job newJob, LocationVerificationListener listener) {
        String[] locationParts = newJob.getLocation().split(",");
        String postalFromInput = null;

        if (locationParts.length >= 4) {
            String postalPart = locationParts[3];
            if (postalPart != null) {
                postalFromInput = postalPart.trim().replaceAll("\\s+", "");
            }
        }
        final String finalPostalFromInput = postalFromInput;

        new Thread(() -> {
            Geocoder geocoder = new Geocoder(JobPostingActivity.this, Locale.CANADA);
            //find address from location, and check address is in canada or not or invalid.
            try {
                List<Address> result = geocoder.getFromLocationName(newJob.getLocation(), 1);
                if (result == null || result.isEmpty()) {
                    runOnUiThread(() -> listener.onLocationError("Address not found. Check again."));
                    return;
                }

                Address address = result.get(0);

                if (address.getCountryCode() == null || !"CA".equalsIgnoreCase(address.getCountryCode())) {
                    runOnUiThread(() -> listener.onLocationError("Address must be in Canada."));
                    return;
                }
                // get country number like CA, US. and check it is must CA

                String geoPostal = address.getPostalCode();
                if (finalPostalFromInput != null && geoPostal != null) {
                    String geoNormalized = geoPostal.replaceAll("\\s+", "");
                    if (!geoNormalized.equalsIgnoreCase(finalPostalFromInput)) {
                        runOnUiThread(() -> listener.onLocationError("Postal code does not match address."));
                        return;
                    }
                }
                // If we reach here, location is valid.
                runOnUiThread(listener::onLocationVerified);

            } catch (Exception e) {
                runOnUiThread(() -> listener.onLocationError("Failed to verify location. Check your network."));
            }
        }).start();
    }

    /**
     * This method's responsibility is to post the job to Firebase.
     */
    public void postNewJob(Job newJob) {
        jobCRUD.postJob(newJob,
                // Success listener
                () -> {
                    Toast.makeText(JobPostingActivity.this, "Job posted successfully!", Toast.LENGTH_LONG).show();
                    JobNotificationHelper helper = new JobNotificationHelper(this);
                    helper.sendNotifToDevice(newJob);
                    finish(); // Closes the activity
                },
                // Failure listener
                e -> {
                    Toast.makeText(JobPostingActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    submitJobButton.setEnabled(true);
                }
        );
    }
}
