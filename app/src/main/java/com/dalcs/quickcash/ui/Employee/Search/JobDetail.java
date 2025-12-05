package com.dalcs.quickcash.ui.Employee.Search;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.ui.Employee.Application.ApplicationActivity;
import com.dalcs.quickcash.model.Job;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Activity that displays detailed information about a job posting.
 * Shows job title, category, employer ID, location, pay rate, timestamp, and description.
 * Provides functionality to apply for the job, view the job on a map, or navigate back.
 */
public class JobDetail extends AppCompatActivity {
    /**
     * Initializes the activity and sets up the UI components.
     * Retrieves the job object from the intent and populates all text views with job information.
     * Sets up click listeners for the application, back, and view on map buttons.
     *
     * @param savedInstanceState If the activity is being re-initialized after previously being shut down,
     *                           this Bundle contains the data it most recently supplied.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activiy_jobdetail);

        // Configure window insets to handle system bars properly
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize all UI components from the layout
        TextView title_xml = findViewById(R.id.title);
        TextView category_xml = findViewById(R.id.Category);
        TextView employerId_xml = findViewById(R.id.employerId);
        TextView location_xml = findViewById(R.id.Location);
        TextView payRate_xml = findViewById(R.id.payRate);
        TextView timestamp_xml = findViewById(R.id.timestamp);
        TextView description_xml = findViewById(R.id.description);
        Button application_xml = findViewById(R.id.application);
        Button back_xml = findViewById(R.id.back);
        Button ViewOnMap_xml = findViewById(R.id.viewOnMap);
        // connect components

        // Retrieve the job object passed from the previous activity
        Job job = (Job) getIntent().getSerializableExtra("JOB_OBJECT");

        // Validate that the job object was successfully passed
        if (job == null) {
            Toast.makeText(this, "Error: Could not load job details.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Populate all text views with job information, using "N/A" as fallback for null values
        title_xml.setText("Title: " + (job.getTitle() != null ? job.getTitle() : "N/A"));
        category_xml.setText("Category: " + (job.getCategory() != null ? job.getCategory() : "N/A"));
        employerId_xml.setText("EmployerId: " + (job.getEmployerId() != null ? job.getEmployerId() : "N/A"));
        location_xml.setText("Location: " + (job.getLocation() != null ? job.getLocation() : "N/A"));
        payRate_xml.setText("PayRate: $" + (job.getPayRate() != null ? job.getPayRate() : "0.00"));

        // Format and display the timestamp if it exists and is valid
        if (job.getTimestamp() != null && job.getTimestamp() > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            timestamp_xml.setText("Posted: " + sdf.format(new Date(job.getTimestamp())));
        } else {
            timestamp_xml.setText("Posted: N/A");
        }

        description_xml.setText("Description: " + (job.getDescription() != null ? job.getDescription() : "N/A"));

        // Set up click listener for the application button - navigates to ApplicationActivity
        application_xml.setOnClickListener(view -> {
            Intent intent = new Intent(JobDetail.this, ApplicationActivity.class);
            intent.putExtra("JOB_OBJECT", job);
            startActivity(intent);
        });

        // Set up click listener for the back button - closes the current activity
        back_xml.setOnClickListener(view -> finish());

        // Set up click listener for the view on map button - opens JobMapActivity if location is valid
        ViewOnMap_xml.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Validate that the job has a valid location before opening the map
                if (job.getLocation() == null || job.getLocation().trim().isEmpty() || "N/A".equalsIgnoreCase(job.getLocation().trim())) {
                    Toast.makeText(JobDetail.this, "No valid location for this job.", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Navigate to JobMapActivity with the job location and title
                Intent mapIntent = new Intent(JobDetail.this, JobMapActivity.class);
                mapIntent.putExtra("location", job.getLocation());
                mapIntent.putExtra("title", job.getTitle());
                startActivity(mapIntent);
            }
        });
    }
}
