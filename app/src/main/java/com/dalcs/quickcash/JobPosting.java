package com.dalcs.quickcash;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

// Make this class an AppCompatActivity to control the UI
public class JobPosting extends AppCompatActivity {

    // 1. Define UI Elements
    private EditText jobNameEditText;
    private EditText jobDescriptionEditText;
    private EditText jobLocationEditText;
    private Spinner jobCategorySpinner; // Assuming you add payRate and category later
    private Button submitJobButton;

    // Your inner Job data class (no changes needed here)
    public static class Job {
        public String title;
        public String description;
        public String payRate;
        public String location;
        public String category;
        public String employerId;
        public long timestamp;

        public Job() {
            // Default constructor required for calls to DataSnapshot.getValue(Job.class)
        }

        public Job(String title, String description, String payRate, String location,String category, String employerId, long timestamp) {
            this.title = title;
            this.description = description;
            this.payRate = payRate;
            this.location = location;
            this.category = category;
            this.employerId = employerId;
            this.timestamp = timestamp;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Link this Activity to your XML layout file
        setContentView(R.layout.job_posting);

        // 2. Initialize UI elements by finding them in the layout
        jobNameEditText = findViewById(R.id.jobNameEditText);
        jobDescriptionEditText = findViewById(R.id.jobDescriptionEditText);
        jobLocationEditText = findViewById(R.id.jobLocationEditText);
        jobCategorySpinner = findViewById(R.id.jobCategorySpinner);
        submitJobButton = findViewById(R.id.submitJobButton);


        // 3. Set the Click Listener for the Submit Button
        submitJobButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // When the button is clicked, call your posting logic
                String title = jobNameEditText.getText().toString().trim();
                String description = jobDescriptionEditText.getText().toString().trim();
                String location = jobLocationEditText.getText().toString().trim();
                String category = jobCategorySpinner.getSelectedItem().toString();

                // For now, let's use placeholder values for payRate and employerId
                String payRate = "N/A"; // You'll need to add an EditText for this
                String posterId = "user123"; // Replace with actual logged-in user ID later

                // Basic Validation
                if (title.isEmpty() || description.isEmpty() || location.isEmpty()) {
                    Toast.makeText(JobPosting.this, "Please fill out all fields", Toast.LENGTH_SHORT).show();
                    return; // Stop the function if validation fails
                }

                // Call the method to post the job to Firebase
                postNewJob(title, description, payRate, location, category, posterId);
            }
        });
    }

    // This is your exact logic, now part of the Activity
    public void postNewJob(String title, String description, String payRate, String location, String category, String posterId) {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference jobsRef = database.getReference("jobs");
        long currentTimeMillis = System.currentTimeMillis();
        Job newJob = new Job(title, description, payRate, location,category, posterId, currentTimeMillis);
        DatabaseReference newJobRef = jobsRef.push();

        newJobRef.setValue(newJob)
                .addOnSuccessListener(aVoid -> {
                    // Success: Show a message and close the form
                    Toast.makeText(JobPosting.this, "Job posted successfully!", Toast.LENGTH_LONG).show();
                    finish(); // Closes the activity
                })
                .addOnFailureListener(e -> {
                    // Failure: Show an error message
                    Toast.makeText(JobPosting.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

}
