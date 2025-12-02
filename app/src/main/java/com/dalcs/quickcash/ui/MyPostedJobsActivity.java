package com.dalcs.quickcash.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.model.EmployerJobSummary;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

/**
 * Employer-facing screen that lists all jobs posted by the
 * currently logged-in employer.
 * Loads data from the Realtime Database /jobs node and passes
 * summary objects to MyPostedJobsAdapter.
 */
public class MyPostedJobsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MyPostedJobsAdapter adapter;
    private List<EmployerJobSummary> jobsList = new ArrayList<>();

    private String currentEmployerId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_posted_jobs);

        recyclerView = findViewById(R.id.recyclerMyPostedJobs);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new MyPostedJobsAdapter(this, jobsList);
        recyclerView.setAdapter(adapter);

        currentEmployerId = FirebaseAuth.getInstance().getUid();

        if (currentEmployerId == null) {
            Toast.makeText(this, "Not logged in.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadEmployerJobs();
    }

    /**
     * Reads the /jobs node, filters jobs that belong to the current
     * employer id, builds EmployerJobSummary items and refreshes
     * the adapter whenever data changes.
     */
    private void loadEmployerJobs() {
        FirebaseDatabase.getInstance().getReference("jobs")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        jobsList.clear();

                        for (DataSnapshot jobSnap : snapshot.getChildren()) {
                            String employerId = jobSnap.child("employerId").getValue(String.class);
                            String title = jobSnap.child("title").getValue(String.class);
                            String description = jobSnap.child("description").getValue(String.class);
                            String jobId = jobSnap.getKey();

                            if (employerId != null && employerId.equals(currentEmployerId)) {
                                EmployerJobSummary job =
                                        new EmployerJobSummary(jobId, title, description);
                                jobsList.add(job);
                            }
                        }

                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(MyPostedJobsActivity.this, "Failed to load jobs.", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
