package com.dalcs.quickcash.ui;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.model.JobApplication;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

/**
 * Employee-facing screen that shows the list of jobs the current
 * user has applied to, with their statuses.
 *
 * Supports tracking all applications and their states.
 */
public class MyApplicationsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MyApplicationsAdapter adapter;
    private List<JobApplication> applications = new ArrayList<>();
    private String currentUserId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_applications);

        recyclerView = findViewById(R.id.recyclerMyApplications);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new MyApplicationsAdapter(this, applications);
        recyclerView.setAdapter(adapter);

        // Logged-in employee ID
        currentUserId = FirebaseAuth.getInstance().getUid();
        if (currentUserId == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadMyApplications();
    }

    /**
     * Subscribes to the /jobApplications node, filtered by the logged-in
     * user id, and updates the RecyclerView whenever data changes.
     */
    private void loadMyApplications() {
        FirebaseDatabase.getInstance().getReference("jobApplications")
                .orderByChild("applicantId")
                .equalTo(currentUserId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        applications.clear();

                        for (DataSnapshot appSnap : snapshot.getChildren()) {

                            String jobTitle = appSnap.child("jobTitle").getValue(String.class);
                            String employer = appSnap.child("employerName").getValue(String.class);
                            String status = appSnap.child("status").getValue(String.class);

                            if (jobTitle == null || employer == null || status == null) {
                                continue;
                            }

                            // Build JobApplication from database data.
                            JobApplication app = new JobApplication(jobTitle, employer, status);

                            // Store the Realtime Database key.
                            String applicationId = appSnap.getKey();
                            app.setApplicationId(applicationId);

                            applications.add(app);
                        }

                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(MyApplicationsActivity.this,
                                "Failed to load applications.", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
