package com.dalcs.quickcash.ui;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.model.Application;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.dalcs.quickcash.firebase.ApplicationCRUD;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

/**
 * Employee-facing screen that shows the list of jobs the current
 * user has applied to, with their statuses.
 *
 * Supports tracking all applications and their states.
 */
public class MyApplicationsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MyApplicationsAdapter adapter;
    private List<Application> applications = new ArrayList<>();
    private String currentUserId;
    private ApplicationCRUD applicationCRUD;


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_applications);

        recyclerView = findViewById(R.id.recyclerMyApplications);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new MyApplicationsAdapter(this, applications);
        recyclerView.setAdapter(adapter);
        applicationCRUD = new ApplicationCRUD();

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
        applicationCRUD.getApplicationsByApplicantId(currentUserId,
                // OnApplicationsLoadedListener
                loadedApplications -> {
                    applications.clear();
                    applications.addAll(loadedApplications);
                    adapter.notifyDataSetChanged();
                },
                // OnErrorListener
                error -> {
                    Toast.makeText(MyApplicationsActivity.this,
                            "Failed to load applications.", Toast.LENGTH_SHORT).show();
                }
        );
    }
}
