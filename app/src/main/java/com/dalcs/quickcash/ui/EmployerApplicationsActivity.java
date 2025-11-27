package com.dalcs.quickcash.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.firebase.JobCRUD;
import com.dalcs.quickcash.model.JobApplication;
import com.google.firebase.database.ChildEventListener;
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
 * <p>Displays all applications for one job, allows the employer
 * to advance statuses (APPLIED → ACCEPTED → COMPLETED) and
 * to close the job (delete or archive applications).</p>
 *
 * <p>Supports AT-7, AT-8, AT-9 and AT-10 using Realtime Database only.</p>
 */
public class EmployerApplicationsActivity extends AppCompatActivity {

    private String jobTitle;
    private String employerName;
    private String jobId; // Realtime DB job id passed from MyPostedJobsActivity (if available)

    // Realtime DB refs / listeners
    private DatabaseReference realtimeDb;
    private ValueEventListener applicationsListener;

    // Backing lists for the adapter (one for data, one for Realtime DB keys).
    private final List<JobApplication> applications = new ArrayList<>();
    private final List<String> applicationIds = new ArrayList<>();
    private EmployerApplicationsAdapter adapter;

    /**
     * Initializes the UI, reads the job information from the intent,
     * configures the RecyclerView and starts listening for applications.
     *
     * @param savedInstanceState state bundle for configuration changes
     */
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employer_applications);

        // Read what was passed from MyPostedJobsAdapter (AT-7).
        jobTitle = getIntent().getStringExtra("JOB_TITLE");
        employerName = getIntent().getStringExtra("EMPLOYER_NAME");
        jobId = getIntent().getStringExtra("JOB_ID"); // may be null if not provided

        TextView titleView = findViewById(R.id.textEmployerJobTitle);
        TextView employerView = findViewById(R.id.textEmployerJobEmployer);

        titleView.setText(jobTitle);
        employerView.setText(employerName);

        RecyclerView recyclerView = findViewById(R.id.recyclerEmployerApplications);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Adapter now gets the list of applications + their Realtime DB IDs.
        adapter = new EmployerApplicationsAdapter(
                this,
                applications,
                applicationIds
        );
        recyclerView.setAdapter(adapter);

        realtimeDb = FirebaseDatabase.getInstance().getReference();

        // Start listening for applications for this specific job (Realtime DB).
        startListeningForApplications();

        // AT-10: Close Job button – marks job closed in Realtime DB and deletes related applications.
        Button closeJobButton = findViewById(R.id.buttonCloseJob);
        closeJobButton.setOnClickListener(v -> closeJob());
    }

    /**
     * Attaches a real-time listener to the Realtime DB "jobApplications"
     * node filtered by jobId (preferred) or jobTitle+employerName fallback,
     * and updates the adapter whenever applications change.
     */
    private void startListeningForApplications() {
        // Remove old listener if any
        if (applicationsListener != null) {
            realtimeDb.child("jobApplications").removeEventListener(applicationsListener);
        }

        // Build the query path. Prefer jobId if provided (more robust).
        DatabaseReference appsRef = realtimeDb.child("jobApplications");

        applicationsListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                applications.clear();
                applicationIds.clear();

                // Iterate over all jobApplications and filter locally (Realtime DB query-by-child is limited if schema differs)
                for (DataSnapshot appSnap : snapshot.getChildren()) {
                    // Expect each application node to contain jobId OR jobTitle & employerName & applicantId & status
                    String appJobId = appSnap.child("jobId").getValue(String.class);
                    String appJobTitle = appSnap.child("jobTitle").getValue(String.class);
                    String appEmployerName = appSnap.child("employerName").getValue(String.class);

                    boolean matches;
                    if (jobId != null && !jobId.trim().isEmpty()) {
                        matches = jobId.equals(appJobId);
                    } else {
                        // fallback to jobTitle + employerName matching
                        matches = jobTitle != null && employerName != null
                                && jobTitle.equals(appJobTitle)
                                && employerName.equals(appEmployerName);
                    }

                    if (!matches) continue;

                    String applicantName = appSnap.child("applicantName").getValue(String.class);
                    String applicantEmail = appSnap.child("applicantEmail").getValue(String.class);
                    String status = appSnap.child("status").getValue(String.class);
                    String jobTitleFromApp = appSnap.child("jobTitle").getValue(String.class);
                    String employerFromApp = appSnap.child("employerName").getValue(String.class);

                    // Build JobApplication object
                    JobApplication app = new JobApplication(
                            jobTitleFromApp != null ? jobTitleFromApp : jobTitle,
                            employerFromApp != null ? employerFromApp : employerName,
                            status != null ? status : "APPLIED"
                    );

                    applications.add(app);
                    applicationIds.add(appSnap.getKey());
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(EmployerApplicationsActivity.this,
                        "Failed to load applications: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        };

        // Attach listener
        appsRef.addValueEventListener(applicationsListener);
    }

    /**
     * Close this job by:
     * 1) Querying /jobApplications where jobId == jobId to collect application IDs
     * 2) Calling JobCRUD.finalizeCloseJob(...) to mark job closed and delete those applications
     */
    private void closeJob() {
        // read job id from intent — ensure MyPostedJobsActivity passes JOB_ID
        String jobId = getIntent().getStringExtra("JOB_ID");
        if (jobId == null || jobId.trim().isEmpty()) {
            Toast.makeText(this, "Job Not Found", Toast.LENGTH_SHORT).show();
            return;
        }

        // 1) call CRUD wrapper to mark job closed
        com.dalcs.quickcash.firebase.JobCRUD jobCRUD = new com.dalcs.quickcash.firebase.JobCRUD();
        jobCRUD.closeJob(jobId,
                // onSuccess -> now delete related jobApplications in Realtime DB
                () -> {
                    DatabaseReference appsRef = FirebaseDatabase.getInstance().getReference("jobApplications");
                    appsRef.orderByChild("jobId").equalTo(jobId)
                            .addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
                                @Override
                                public void onDataChange(@NonNull com.google.firebase.database.DataSnapshot snapshot) {
                                    if (!snapshot.exists()) {
                                        Toast.makeText(EmployerApplicationsActivity.this, "Job Closed", Toast.LENGTH_SHORT).show();
                                        finish();
                                        return;
                                    }

                                    // build a map of deletes (multi-path update)
                                    java.util.Map<String, Object> updates = new java.util.HashMap<>();
                                    for (com.google.firebase.database.DataSnapshot child : snapshot.getChildren()) {
                                        updates.put(child.getKey(), null); // delete by setting to null
                                    }
                                    // perform delete at /jobApplications
                                    appsRef.updateChildren(updates)
                                            .addOnSuccessListener(ignored -> {
                                                Toast.makeText(EmployerApplicationsActivity.this, "Job Closed", Toast.LENGTH_SHORT).show();
                                                finish();
                                            })
                                            .addOnFailureListener(e ->
                                                    Toast.makeText(EmployerApplicationsActivity.this,
                                                            "Failed to remove applications: " + e.getMessage(),
                                                            Toast.LENGTH_SHORT).show());
                                }

                                @Override
                                public void onCancelled(@NonNull com.google.firebase.database.DatabaseError error) {
                                    Toast.makeText(EmployerApplicationsActivity.this,
                                            "Failed to query applications: " + error.getMessage(),
                                            Toast.LENGTH_SHORT).show();
                                }
                            });
                },
                // onError
                e -> Toast.makeText(EmployerApplicationsActivity.this,
                        "Failed to close job: " + e.getMessage(), Toast.LENGTH_SHORT).show()
        );
    }

    /**
     * Cleans up Realtime DataBase listeners when the activity is destroyed
     * to avoid memory leaks.
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (applicationsListener != null) {
            realtimeDb.child("jobApplications").removeEventListener(applicationsListener);
        }
    }
}
