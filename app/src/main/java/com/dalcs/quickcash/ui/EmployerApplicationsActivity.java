package com.dalcs.quickcash.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.model.JobApplication;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.List;

/**
 * Employer view for managing applications for a single job.
 *
 * <p>Displays all applications for one job, allows the employer
 * to advance statuses (APPLIED → ACCEPTED → COMPLETED) and
 * to close the job (delete or archive applications).</p>
 *
 * <p>Supports AT-7, AT-8, AT-9 and AT-10.</p>
 */
public class EmployerApplicationsActivity extends AppCompatActivity {

    private String jobTitle;
    private String employerName;

    private FirebaseFirestore db;
    private ListenerRegistration applicationsListener;

    // Backing lists for the adapter (one for data, one for Firestore IDs).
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

        TextView titleView = findViewById(R.id.textEmployerJobTitle);
        TextView employerView = findViewById(R.id.textEmployerJobEmployer);

        titleView.setText(jobTitle);
        employerView.setText(employerName);

        RecyclerView recyclerView = findViewById(R.id.recyclerEmployerApplications);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Adapter now gets the list of applications + their Firestore document IDs.
        adapter = new EmployerApplicationsAdapter(
                this,
                applications,
                applicationIds
        );
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        // Start listening for applications for this specific job.
        startListeningForApplications();

        // AT-10: Close Job button – deletes all applications for this job.
        Button closeJobButton = findViewById(R.id.buttonCloseJob);
        closeJobButton.setOnClickListener(v -> closeJob());
    }

    /**
     * Attaches a real-time listener to the Firestore "applications"
     * collection filtered by job title and employer name, and updates
     * the adapter whenever applications change.
     */
    private void startListeningForApplications() {
        if (applicationsListener != null) {
            applicationsListener.remove();
        }

        applicationsListener = db.collection("applications")
                .whereEqualTo("jobTitle", jobTitle)
                .whereEqualTo("employerName", employerName)
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot snapshots,
                                        @Nullable FirebaseFirestoreException e) {
                        if (e != null || snapshots == null) {
                            // Silently ignore errors.
                            return;
                        }

                        applications.clear();
                        applicationIds.clear();

                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            JobApplication app = doc.toObject(JobApplication.class);
                            if (app != null) {
                                applications.add(app);
                                applicationIds.add(doc.getId());
                            }
                        }

                        adapter.notifyDataSetChanged();
                    }
                });
    }

    /**
     * Attempts to close this job by deleting all matching application
     * documents and then returning to the previous screen.
     *
     * <p>If no applications are found, the method still shows a
     * "Job Closed" message (AT-9).</p>
     */
    private void closeJob() {
        // Close job in Realtime Database
        String jobId = getIntent().getStringExtra("JOB_ID");
        if (jobId != null) {
            FirebaseDatabase.getInstance()
                    .getReference("jobs")
                    .child(jobId)
                    .child("closed")
                    .setValue(true);
        }

        // Delete related applications
        db.collection("applications")
                .whereEqualTo("jobTitle", jobTitle)
                .whereEqualTo("employerName", employerName)
                .get()
                .addOnSuccessListener(snapshots -> {

                    WriteBatch batch = db.batch();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        batch.delete(doc.getReference());
                    }

                    batch.commit().addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Job Closed", Toast.LENGTH_SHORT).show();
                        finish(); // return to MyPostedJobsActivity
                    });

                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Failed to close job: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show());
    }

    /**
     * Cleans up Firestore listeners when the activity is destroyed
     * to avoid memory leaks.
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (applicationsListener != null) {
            applicationsListener.remove();
        }
    }
}
