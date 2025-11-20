package com.dalcs.quickcash.ui;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dalcs.quickcash.R;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

// Employer view for a single job's applications.
// AT-8: allow employer to update the application status (APPLIED -> ACCEPTED -> COMPLETED).
public class EmployerApplicationsActivity extends AppCompatActivity {

    private String jobTitle;
    private String employerName;

    private FirebaseFirestore db;
    private ListenerRegistration applicationsListener;

    private final List<DocumentSnapshot> applicationDocs = new ArrayList<>();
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

        adapter = new EmployerApplicationsAdapter(
                applicationDocs,
                this::onStatusChangeRequested   // callback for AT-8
        );
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        // Start listening for applications for this specific job.
        startListeningForApplications();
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

                        applicationDocs.clear();
                        applicationDocs.addAll(snapshots.getDocuments());
                        adapter.notifyDataSetChanged();
                    }
                });
    }

    // Called when employer presses an application row.
    private void onStatusChangeRequested(DocumentSnapshot doc) {
        String current = doc.getString("status");
        String next = getNextStatus(current);

        // If already COMPLETED or unknown, do nothing.
        if (next == null || next.equalsIgnoreCase(current)) {
            Toast.makeText(this, "Status is already COMPLETED.", Toast.LENGTH_SHORT).show();
            return;
        }

        doc.getReference().update("status", next)
                .addOnSuccessListener(unused ->
                        Toast.makeText(this,
                                "Status updated to " + next,
                                Toast.LENGTH_SHORT).show())
                .addOnFailureListener(err ->
                        Toast.makeText(this,
                                "Failed to update status: " + err.getMessage(),
                                Toast.LENGTH_SHORT).show());
    }

    // Simple state machine: APPLIED -> ACCEPTED -> COMPLETED.
    private String getNextStatus(@Nullable String current) {
        if (current == null) {
            return "ACCEPTED";
        }
        if ("APPLIED".equalsIgnoreCase(current)) {
            return "ACCEPTED";
        }
        if ("ACCEPTED".equalsIgnoreCase(current)) {
            return "COMPLETED";
        }
        return current;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (applicationsListener != null) {
            applicationsListener.remove();
        }
    }
}
