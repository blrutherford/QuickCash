package com.dalcs.quickcash.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.dalcs.quickcash.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

/**
 * Shows the full details for a single job selected from the
 * JobSearch list and lets the user start an application.
 */
public class JobDetail extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activiy_jobdetail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextView title_xml = findViewById(R.id.title);
        TextView category_xml = findViewById(R.id.Category);
        TextView employerId_xml = findViewById(R.id.employerId);
        TextView location_xml = findViewById(R.id.Location);
        TextView payRate_xml = findViewById(R.id.payRate);
        TextView timestamp_xml = findViewById(R.id.timestamp);
        TextView description_xml = findViewById(R.id.description);
        Button Application_xml = findViewById(R.id.application);
        Button Back_xml = findViewById(R.id.back);
        // connect components

        Intent intent = getIntent();
        final String title = intent.getStringExtra("title");
        final String category = intent.getStringExtra("category");
        final String employerId = intent.getStringExtra("employerId");
        final String location = intent.getStringExtra("location"); // note: lower-case key here
        final String payRate = intent.getStringExtra("payRate");
        final long timestamp = intent.getLongExtra("timestamp", 0);
        final String description = intent.getStringExtra("description");
        // get the information in firebase

        if (title == null || title.trim().isEmpty()) {
            title_xml.setText("Title: N/A");
        } else {
            title_xml.setText("Title: " + title);
        }
        if (category == null || category.trim().isEmpty()) {
            category_xml.setText("Category: N/A");
        } else {
            category_xml.setText("Category: " + category);
        }
        if (employerId == null || employerId.trim().isEmpty()) {
            employerId_xml.setText("EmployerId: N/A");
        } else {
            employerId_xml.setText("EmployerId: " + employerId);
        }
        if (location == null || location.trim().isEmpty()) {
            location_xml.setText("Location: N/A");
        } else {
            location_xml.setText("Location: " + location);
        }
        if (payRate == null || payRate.trim().isEmpty()) {
            payRate_xml.setText("PayRate: N/A");
        } else {
            payRate_xml.setText("PayRate: " + payRate);
        }
        if (timestamp <= 0) {
            timestamp_xml.setText("Timestamp: N/A");
        } else {
            timestamp_xml.setText("Timestamp: " + timestamp);
        }
        if (description == null || description.trim().isEmpty()) {
            description_xml.setText("Description: N/A");
        } else {
            description_xml.setText("Description: " + description);
        }
        // Upload different information to different components.

        Application_xml.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String uid = FirebaseAuth.getInstance().getUid();
                if (uid == null) {
                    Toast.makeText(JobDetail.this,
                            "Please log in before applying.",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                // Write a new application under /jobApplications
                DatabaseReference ref =
                        FirebaseDatabase.getInstance()
                                .getReference("jobApplications")
                                .push();

                Map<String, Object> appData = new HashMap<>();
                appData.put("applicantId", uid);
                appData.put("jobTitle", title);
                // Store employerId as employerName string – then MyApplications just shows it
                appData.put("employerName", employerId);
                appData.put("status", "APPLIED");
                appData.put("appliedAt", System.currentTimeMillis());

                ref.setValue(appData)
                        .addOnSuccessListener(unused ->
                                Toast.makeText(JobDetail.this,
                                        "Application Successful!",
                                        Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(e ->
                                Toast.makeText(JobDetail.this,
                                        "Failed to apply: " + e.getMessage(),
                                        Toast.LENGTH_SHORT).show());
            }
        });
        // use application button, it now writes to Realtime DB and shows a toast

        Back_xml.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
        // if use back button, go back search page
    }
}
