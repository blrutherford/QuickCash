package com.dalcs.quickcash.ui;

import android.content.Intent;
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
 * <p>Supports AT-1 to AT-5 of the user story by loading applications
 * from Realtime Database and wiring each row to ApplicationDetailActivity.</p>
 */
public class MyApplicationsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MyApplicationsAdapter adapter;
    private List<JobApplication> applications = new ArrayList<>();
    private String currentUserId;

    /**
     * Initializes the My Applications screen and starts loading the
     * current user's applications from Realtime Database.
     *
     * @param savedInstanceState state bundle for configuration changes
     */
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
     *
     * <p>This provides real-time updates so changes made by the employer
     * (AT-5) show up automatically on the employee side.</p>
     */
    private void loadMyApplications() {
        FirebaseDatabase.getInstance().getReference("jobApplications")
                .orderByChild("applicantId")     // filter by employee ID
                .equalTo(currentUserId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        applications.clear();

                        for (DataSnapshot appSnap : snapshot.getChildren()) {

                            String jobTitle = appSnap.child("jobTitle").getValue(String.class);
                            String employer = appSnap.child("employerName").getValue(String.class);
                            String status = appSnap.child("status").getValue(String.class);

                            if (jobTitle == null || employer == null || status == null)
                                continue;

                            applications.add(new JobApplication(jobTitle, employer, status));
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
