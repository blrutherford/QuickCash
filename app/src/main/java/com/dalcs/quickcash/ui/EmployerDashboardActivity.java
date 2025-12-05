package com.dalcs.quickcash.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import android.widget.LinearLayout;
import android.widget.TextView;


import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.firebase.JobCRUD;
import com.dalcs.quickcash.firebase.UserCRUD;
import com.dalcs.quickcash.ui.Application.JobApplicationReviewActivity;
import com.dalcs.quickcash.model.Job;

import java.util.List;


public class EmployerDashboardActivity extends AppCompatActivity {
    private LinearLayout jobsContainer;
    private List<Job> postedJobsList;
    private JobCRUD jobCRUD;
    private UserCRUD userCRUD;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_employer_dashboard2);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.employer), (v, insets) -> {
            Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(sb.left, sb.top, sb.right, sb.bottom);
            return insets;
        });

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        boolean shouldShowToast = getIntent().getBooleanExtra("SHOW_ROLE_SWITCH_TOAST_EMPLOYER", false);
        if (shouldShowToast){
            Toast.makeText(this, "Successfully changed to Employer", Toast.LENGTH_SHORT).show();
        }

        jobCRUD = new JobCRUD();
        userCRUD = new UserCRUD();

        jobsContainer = findViewById(R.id.jobsContainer);

        Button goToPostJobButton = findViewById(R.id.goToPostJobButton);
        goToPostJobButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(EmployerDashboardActivity.this, JobPostingActivity.class);
                startActivity(intent);
            }
        });
    }

    private void fetchPostedJobs() {
        String currentUserId = userCRUD.getUserId();
        if (currentUserId == null || currentUserId.isEmpty()) {
            Toast.makeText(this, "Error: Could not identify current user.", Toast.LENGTH_SHORT).show();
            return;
        }

        jobCRUD.getJobsByPosterId(currentUserId,
                jobs -> {
                    displayJobs(jobs);
                    if (jobs.isEmpty()) {
                        Toast.makeText(EmployerDashboardActivity.this, "You have not posted any jobs yet.", Toast.LENGTH_SHORT).show();
                    }
                },
                e -> {
                    Log.e("EmployerDashboard", "Error fetching jobs: ", e);
                    Toast.makeText(EmployerDashboardActivity.this, "Failed to load jobs.", Toast.LENGTH_SHORT).show();
                }
        );
    }

    private void displayJobs(List<Job> jobs) {
        // Clear any old views from the container before adding new ones
        jobsContainer.removeAllViews();

        if (jobs.isEmpty()) {
            return;
        }

        for (Job job : jobs) {
            // Create a new TextView for each job
            TextView jobTextView = new TextView(this);

            // Customize the TextView's appearance
            jobTextView.setText(job.getTitle() + " - $" + job.getPayRate());
            jobTextView.setTextSize(16f);
            jobTextView.setPadding(0, 8, 0, 8);
            jobTextView.setClickable(true);
            jobTextView.setFocusable(true);

            jobTextView.setOnClickListener(v -> {
                Intent intent = new Intent(EmployerDashboardActivity.this, JobApplicationReviewActivity.class);
                intent.putExtra("JOB_OBJECT", job);
                startActivity(intent);
            });
            jobsContainer.addView(jobTextView);

            View divider = new View(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    1
            );
            params.setMargins(16, 0, 16, 0);
            divider.setLayoutParams(params);
            divider.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
            jobsContainer.addView(divider);
        }
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_settings) {
            startActivity(new Intent(this, SettingActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    @Override
    protected void onStart() {
        super.onStart();

        if (userCRUD.isUserLoggedIn()) {
            fetchPostedJobs();
        } else {
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        }
    }
}
