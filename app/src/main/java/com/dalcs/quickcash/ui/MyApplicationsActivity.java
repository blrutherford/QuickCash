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

// "My Applications" screen for employees.
// Now uses ONLY Realtime Database: /jobApplications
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
