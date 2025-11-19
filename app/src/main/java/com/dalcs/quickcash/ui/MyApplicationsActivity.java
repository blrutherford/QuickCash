package com.dalcs.quickcash.ui;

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

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_applications);

        RecyclerView recyclerView = findViewById(R.id.recyclerMyApplications);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Fake list for now – this makes the screen work for AT-1 visually.
        List<JobApplication> fakeList = new ArrayList<>();
        fakeList.add(new JobApplication("Plumbing", "Walmart", "APPLIED"));
        fakeList.add(new JobApplication("Tutoring", "Dalhousie", "ACCEPTED"));
        fakeList.add(new JobApplication("Moving", "U-Haul", "COMPLETED"));

        MyApplicationsAdapter adapter = new MyApplicationsAdapter(this, fakeList);
        recyclerView.setAdapter(adapter);
    }
}
