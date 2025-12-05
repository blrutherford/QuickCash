package com.dalcs.quickcash.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.ui.Application.ApplicationActivity;
import com.dalcs.quickcash.model.Job;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class JobDetail extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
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
        Button application_xml = findViewById(R.id.application);
        Button back_xml = findViewById(R.id.back);

        Job job = (Job) getIntent().getSerializableExtra("JOB_OBJECT");

        if (job == null) {
            Toast.makeText(this, "Error: Could not load job details.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        title_xml.setText("Title: " + (job.getTitle() != null ? job.getTitle() : "N/A"));
        category_xml.setText("Category: " + (job.getCategory() != null ? job.getCategory() : "N/A"));
        employerId_xml.setText("EmployerId: " + (job.getEmployerId() != null ? job.getEmployerId() : "N/A"));
        location_xml.setText("Location: " + (job.getLocation() != null ? job.getLocation() : "N/A"));
        payRate_xml.setText("PayRate: $" + (job.getPayRate() != null ? job.getPayRate() : "0.00"));

        if (job.getTimestamp() != null && job.getTimestamp() > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            timestamp_xml.setText("Posted: " + sdf.format(new Date(job.getTimestamp())));
        } else {
            timestamp_xml.setText("Posted: N/A");
        }

        description_xml.setText("Description: " + (job.getDescription() != null ? job.getDescription() : "N/A"));

        application_xml.setOnClickListener(view -> {
            Intent intent = new Intent(JobDetail.this, ApplicationActivity.class);
            intent.putExtra("JOB_OBJECT", job);
            startActivity(intent);
        });

        back_xml.setOnClickListener(view -> finish());
    }
}
