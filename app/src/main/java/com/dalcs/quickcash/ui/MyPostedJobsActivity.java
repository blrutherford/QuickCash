package com.dalcs.quickcash.ui;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.model.EmployerJobSummary;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Employer view: "My Posted Jobs" + application counts (AT-6).
// Use the same "applications" collection and group by job title.
public class MyPostedJobsActivity extends AppCompatActivity {

    private static final String CURRENT_EMPLOYER_NAME = "Dalhousie"; // fake employer for testing

    private final List<EmployerJobSummary> jobs = new ArrayList<>();
    private MyPostedJobsAdapter adapter;

    private FirebaseFirestore db;
    private ListenerRegistration jobsListener;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_posted_jobs);

        RecyclerView recyclerView = findViewById(R.id.recyclerMyPostedJobs);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new MyPostedJobsAdapter(this, jobs);
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        // Start listening so the employer list updates in real time.
        startListeningForEmployerJobs();
    }

    private void startListeningForEmployerJobs() {
        if (jobsListener != null) {
            jobsListener.remove();
        }

        // Listen to all applications, then group by job for the employer.
        jobsListener = db.collection("applications")
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot snapshots,
                                        @Nullable FirebaseFirestoreException e) {
                        if (e != null || snapshots == null) {
                            return; // keeping it quiet
                        }

                        // key = jobTitle, value = count
                        Map<String, Integer> counts = new HashMap<>();

                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            String title = doc.getString("jobTitle");
                            String employerName = doc.getString("employerName");

                            if (title == null || employerName == null) {
                                continue;
                            }

                            // Only show jobs for the current employer.
                            if (!CURRENT_EMPLOYER_NAME.equals(employerName)) {
                                continue;
                            }

                            int current = counts.containsKey(title) ? counts.get(title) : 0;
                            counts.put(title, current + 1);
                        }

                        jobs.clear();
                        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
                            String title = entry.getKey();
                            int count = entry.getValue();
                            jobs.add(new EmployerJobSummary(title, CURRENT_EMPLOYER_NAME, count));
                        }

                        adapter.notifyDataSetChanged();
                    }
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (jobsListener != null) {
            jobsListener.remove();
        }
    }
}
