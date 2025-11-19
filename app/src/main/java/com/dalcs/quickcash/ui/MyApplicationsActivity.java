package com.dalcs.quickcash.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.model.JobApplication;

import java.util.ArrayList;
import java.util.List;

// "My Applications" screen for employees.
// For now using fake data so I can get AT-1 working and the app compiling locallu.
public class MyApplicationsActivity extends AppCompatActivity {

    private List<JobApplication> applications;
    private MyApplicationsAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_applications);

        RecyclerView recyclerView = findViewById(R.id.recyclerMyApplications);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Fake list for now – this makes the screen work for AT-1 visually.
        applications = new ArrayList<>();
        applications.add(new JobApplication("Plumbing", "Walmart", "APPLIED"));
        applications.add(new JobApplication("Tutoring", "Dalhousie", "ACCEPTED"));
        applications.add(new JobApplication("Moving", "U-Haul", "COMPLETED"));

        adapter = new MyApplicationsAdapter(this, applications);
        recyclerView.setAdapter(adapter);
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
