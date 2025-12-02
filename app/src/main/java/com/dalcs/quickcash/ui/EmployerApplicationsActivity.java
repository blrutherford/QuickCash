package com.dalcs.quickcash.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.model.JobApplication;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

/**
 * Employer view for managing applications for a single job.
 *
 * Displays all applications for one job, allows the employer to
 * accept/decline, close or reopen the job, and delete the job.
 */
public class EmployerApplicationsActivity extends AppCompatActivity {

    private String jobTitle;
    private String employerName;
    private String jobId;

    private DatabaseReference realtimeDb;
    private ValueEventListener applicationsListener;

    private final List<JobApplication> applications = new ArrayList<>();
    private final List<String> applicationIds = new ArrayList<>();
    private EmployerApplicationsAdapter adapter;

    private Button closeJobButton;
    private Button deleteJobButton;
    private boolean isJobClosed = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employer_applications);

        jobTitle = getIntent().getStringExtra("JOB_TITLE");
        employerName = getIntent().getStringExtra("EMPLOYER_NAME");
        jobId = getIntent().getStringExtra("JOB_ID");

        TextView titleView = findViewById(R.id.textEmployerJobTitle);
        TextView employerView = findViewById(R.id.textEmployerJobEmployer);

        titleView.setText(jobTitle);
        employerView.setText(employerName);

        RecyclerView recyclerView = findViewById(R.id.recyclerEmployerApplications);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new EmployerApplicationsAdapter(
                this,
                applications,
                applicationIds
        );
        recyclerView.setAdapter(adapter);

        realtimeDb = FirebaseDatabase.getInstance().getReference();

        startListeningForApplications();

        closeJobButton = findViewById(R.id.buttonCloseJob);
        deleteJobButton = findViewById(R.id.buttonDeleteJob);

        closeJobButton.setOnClickListener(v -> toggleJobClosed());

        deleteJobButton.setOnClickListener(v -> showDeleteConfirmationDialog());

        // Load current "closed" flag and update Close/Open button label.
        loadJobClosedFlag();
    }

    /**
     * Loads the current "closed" flag for this job and sets the button text.
     */
    private void loadJobClosedFlag() {
        if (jobId == null || jobId.trim().isEmpty()) {
            return;
        }

        FirebaseDatabase.getInstance()
                .getReference("jobs")
                .child(jobId)
                .child("closed")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Boolean closed = snapshot.getValue(Boolean.class);
                        isJobClosed = Boolean.TRUE.equals(closed);
                        closeJobButton.setText(isJobClosed ? "Open Job" : "Close Job");
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        // Ignore; keep default button text.
                    }
                });
    }

    /**
     * Attaches a listener for all applications with this jobTitle.
     */
    private void startListeningForApplications() {
        if (applicationsListener != null) {
            FirebaseDatabase.getInstance()
                    .getReference("jobApplications")
                    .removeEventListener(applicationsListener);
        }

        if (jobTitle == null || jobTitle.trim().isEmpty()) {
            Toast.makeText(this, "Job title missing", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseReference appsRef = FirebaseDatabase.getInstance()
                .getReference("jobApplications");

        applicationsListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                applications.clear();
                applicationIds.clear();

                for (DataSnapshot appSnap : snapshot.getChildren()) {
                    String title = appSnap.child("jobTitle").getValue(String.class);
                    if (title == null || !title.equals(jobTitle)) {
                        continue;
                    }

                    String status = appSnap.child("status").getValue(String.class);
                    String employerFromApp = appSnap.child("employerName").getValue(String.class);

                    JobApplication app = new JobApplication(
                            jobTitle,
                            employerFromApp != null ? employerFromApp : employerName,
                            status != null ? status : "APPLIED"
                    );

                    String applicationKey = appSnap.getKey();
                    app.setApplicationId(applicationKey);

                    applications.add(app);
                    applicationIds.add(applicationKey);
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(
                        EmployerApplicationsActivity.this,
                        "Failed to load applications: " + error.getMessage(),
                        Toast.LENGTH_SHORT
                ).show();
            }
        };

        appsRef.orderByChild("jobTitle")
                .equalTo(jobTitle)
                .addValueEventListener(applicationsListener);
    }

    /**
     * Toggles the "closed" flag for this job.
     */
    private void toggleJobClosed() {
        if (jobId == null || jobId.trim().isEmpty()) {
            Toast.makeText(this, "Job not found.", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean newClosed = !isJobClosed;

        FirebaseDatabase.getInstance()
                .getReference("jobs")
                .child(jobId)
                .child("closed")
                .setValue(newClosed)
                .addOnSuccessListener(unused -> {
                    isJobClosed = newClosed;
                    if (isJobClosed) {
                        closeJobButton.setText("Open Job");
                        Toast.makeText(this, "Job closed.", Toast.LENGTH_SHORT).show();
                    } else {
                        closeJobButton.setText("Close Job");
                        Toast.makeText(this, "Job reopened.", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Failed to update job status: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show()
                );
    }

    /**
     * Shows a confirmation dialog before deleting the job.
     */
    private void showDeleteConfirmationDialog() {
        if (jobId == null || jobId.trim().isEmpty()) {
            Toast.makeText(this, "Job not found.", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Delete Job")
                .setMessage("Are you sure you want to permanently delete this job?")
                .setPositiveButton("Delete", (dialog, which) -> deleteJob())
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Deletes the job from the /jobs node so it disappears from My Posted Jobs.
     * Applications are left as-is; you can extend this to clean them up as well.
     */
    private void deleteJob() {
        if (jobId == null || jobId.trim().isEmpty()) {
            Toast.makeText(this, "Job not found.", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseDatabase.getInstance()
                .getReference("jobs")
                .child(jobId)
                .removeValue()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Job deleted.", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Failed to delete job: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show()
                );
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (applicationsListener != null) {
            FirebaseDatabase.getInstance()
                    .getReference("jobApplications")
                    .removeEventListener(applicationsListener);
        }
    }
}
