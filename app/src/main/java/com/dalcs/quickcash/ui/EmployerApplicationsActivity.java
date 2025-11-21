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
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.List;

// Employer view for a single job's applications.
// AT-8: allow employer to update the application status (APPLIED -> ACCEPTED -> COMPLETED).
public class EmployerApplicationsActivity extends AppCompatActivity {

    private String jobTitle;
    private String employerName;

    private FirebaseFirestore db;
    private ListenerRegistration applicationsListener;

    // Backing lists for the adapter (one for data, one for Firestore IDs).
    private final List<JobApplication> applications = new ArrayList<>();
    private final List<String> applicationIds = new ArrayList<>();
    private EmployerApplicationsAdapter adapter;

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

    // AT-8: query the applications collection for this job and update list in real time.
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

    // AT-10: Close this job by deleting all its applications.
    private void closeJob() {
        db.collection("applications")
                .whereEqualTo("jobTitle", jobTitle)
                .whereEqualTo("employerName", employerName)
                .get()
                .addOnSuccessListener(snapshots -> {
                    if (snapshots.isEmpty()) {
                        Toast.makeText(this,
                                "Job Closed",
                                Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }

                    WriteBatch batch = db.batch();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        batch.delete(doc.getReference());
                    }

                    batch.commit()
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(this,
                                        "Job Closed",
                                        Toast.LENGTH_SHORT).show();
                                finish(); // go back to My Posted Jobs
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(this,
                                            "Failed to close job: " + e.getMessage(),
                                            Toast.LENGTH_SHORT).show());
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Failed to close job: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (applicationsListener != null) {
            applicationsListener.remove();
        }
    }
}
