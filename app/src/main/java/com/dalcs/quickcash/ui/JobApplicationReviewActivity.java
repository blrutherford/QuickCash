package com.dalcs.quickcash.ui;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.util.Job;

public class JobApplicationReviewActivity extends AppCompatActivity {

    private TextView jobTitleTextView;
    private TextView jobPayRateTextView;
    private TextView jobTypeTextView;
    private TextView jobDescriptionTextView;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_job_application_review);

        jobTitleTextView = findViewById(R.id.jobDetailsTitle);
        jobPayRateTextView = findViewById(R.id.jobDetailsPayRate);
        jobTypeTextView = findViewById(R.id.jobDetailsType);
        jobDescriptionTextView = findViewById(R.id.jobDetailsDescription);

        Job job = (Job) getIntent().getSerializableExtra("JOB_OBJECT");

        if (job != null) {
            populateJobDetails(job);
        } else {
            Toast.makeText(this, "Error: Job details not found.", Toast.LENGTH_LONG).show();
            finish();
        }

        // TODO: Here is where we will add the logic to fetch and display job applicants
    }

    private void populateJobDetails(Job job) {
        jobTitleTextView.setText(job.getTitle());
        jobPayRateTextView.setText(String.format("$%s / hour", job.getPayRate()));

        jobTypeTextView.setText(job.getCategory());

        jobDescriptionTextView.setText(job.getDescription());
    }
}
