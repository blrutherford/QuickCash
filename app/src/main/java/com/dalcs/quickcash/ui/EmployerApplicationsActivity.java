package com.dalcs.quickcash.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.model.JobApplication;

import java.util.ArrayList;
import java.util.List;

// Screen where an employer sees applications for a posted job.
// Showing the job info and an empty list so AT-7 compiles.
public class EmployerApplicationsActivity extends AppCompatActivity {

    private List<JobApplication> applications;
    private MyApplicationsAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employer_applications);

        TextView titleView = findViewById(R.id.textEmployerJobTitle);
        TextView employerView = findViewById(R.id.textEmployerEmployerName);
        RecyclerView recyclerView = findViewById(R.id.recyclerEmployerApplications);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        applications = new ArrayList<>();
        adapter = new MyApplicationsAdapter(this, applications);
        recyclerView.setAdapter(adapter);

        // Read data passed from MyPostedJobsAdapter
        Intent intent = getIntent();
        String jobTitle = intent.getStringExtra("JOB_TITLE");
        String employerName = intent.getStringExtra("EMPLOYER_NAME");

        titleView.setText(jobTitle);
        employerView.setText(employerName);

        // TODO (later for AT-7): load the applications for this job from Firestore
    }
}
