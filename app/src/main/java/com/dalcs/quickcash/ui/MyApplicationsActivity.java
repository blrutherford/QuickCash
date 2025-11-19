package com.dalcs.quickcash.ui;

import android.content.Intent;
import android.os.Bundle;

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


import java.util.ArrayList;
import java.util.List;

// "My Applications" screen for employees.
// For now using fake data so I can get AT-1 working and the app compiling locallu.
// the data comes from Firestore so AT-5 works.
public class MyApplicationsActivity extends AppCompatActivity {

    private List<JobApplication> applications;
    private MyApplicationsAdapter adapter;

    // Firestore pieces for real-time updates (AT-5)
    private FirebaseFirestore db;
    private ListenerRegistration applicationsListener;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_applications);

        RecyclerView recyclerView = findViewById(R.id.recyclerMyApplications);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        applications = new ArrayList<>();
        adapter = new MyApplicationsAdapter(this, applications);
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        // Start listening for changes to applications so the list updates in real time.
        startListeningForApplications();
    }

    // Listen to the "applications" collection in Firestore.
    // jobTitle (String), employerName (String), status (String)
    private void startListeningForApplications() {
        // Clean old listener
        if (applicationsListener != null) {
            applicationsListener.remove();
        }

        applicationsListener = db.collection("applications")
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot snapshots,
                                        @Nullable FirebaseFirestoreException e) {
                        if (e != null || snapshots == null) {
                            // For now ignore errors
                            return;
                        }

                        applications.clear();

                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            String title = doc.getString("jobTitle");
                            String employer = doc.getString("employerName");
                            String status = doc.getString("status");

                            // Simple null guard; skip broken docs
                            if (title == null || employer == null || status == null) {
                                continue;
                            }

                            applications.add(new JobApplication(title, employer, status));
                        }

                        adapter.notifyDataSetChanged();
                    }
                });
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (applicationsListener != null) {
            applicationsListener.remove();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1001 && resultCode == RESULT_OK && data != null) {
            int pos = data.getIntExtra("POSITION", -1);
            String newStatus = data.getStringExtra("NEW_STATUS");

            if (pos >= 0 && newStatus != null) {
                applications.get(pos).setStatus(newStatus);
                adapter.notifyItemChanged(pos);
            }
        }
    }
}
