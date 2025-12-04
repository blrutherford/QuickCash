package com.dalcs.quickcash.ui.Application;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.dalcs.quickcash.R;
import com.dalcs.quickcash.firebase.ApplicationCRUD;
import com.dalcs.quickcash.firebase.UserCRUD;
import com.dalcs.quickcash.util.Application;
import com.dalcs.quickcash.util.Job;
import com.dalcs.quickcash.util.User;
import com.google.android.material.snackbar.Snackbar;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class JobApplicationReviewActivity extends AppCompatActivity implements ApplicantAdapter.OnApplicantActionListener {

    private TextView jobTitleTextView, jobPayRateTextView, jobTypeTextView, jobDescriptionTextView, noApplicantsTextView;
    private RecyclerView applicantsRecyclerView;
    private ApplicationCRUD applicationCRUD;
    private UserCRUD userCRUD;
    private Job job;
    private ApplicantAdapter applicantAdapter;
    private View rootLayout;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_job_application_review);

        applicationCRUD = new ApplicationCRUD();
        userCRUD = new UserCRUD();

        rootLayout = findViewById(R.id.root_layout);
        jobTitleTextView = findViewById(R.id.jobDetailsTitle);
        jobPayRateTextView = findViewById(R.id.jobDetailsPayRate);
        jobTypeTextView = findViewById(R.id.jobDetailsType);
        jobDescriptionTextView = findViewById(R.id.jobDetailsDescription);
        applicantsRecyclerView = findViewById(R.id.applicantsRecyclerView);
        noApplicantsTextView = findViewById(R.id.noApplicantsTextView);

        applicantsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        job = (Job) getIntent().getSerializableExtra("JOB_OBJECT");
        if (job != null) {
            populateJobDetails(job);
            fetchAndDisplayApplicants(job.getJobId());
        } else {
            Snackbar.make(rootLayout, "Error: Job details not found.", Snackbar.LENGTH_LONG).show();
            finish();
        }
    }

    private void populateJobDetails(Job job) {
        jobTitleTextView.setText(job.getTitle());
        jobPayRateTextView.setText(String.format("$%s / hour", job.getPayRate()));
        jobTypeTextView.setText(job.getCategory());
        jobDescriptionTextView.setText(job.getDescription());
    }

    private void fetchAndDisplayApplicants(String jobId) {
        applicationCRUD.getApplicationsByJobId(jobId,
                applications -> {
                    if (applications.isEmpty()) {
                        applicantsRecyclerView.setVisibility(View.GONE);
                        noApplicantsTextView.setVisibility(View.VISIBLE);
                        return;
                    }
                    // We have applications, now fetch the user details for each one
                    fetchUsersForApplications(applications);
                },
                error -> {
                    Snackbar.make(rootLayout, "Failed to load applicants: " + error.getMessage(), Snackbar.LENGTH_LONG).show();
                    applicantsRecyclerView.setVisibility(View.GONE);
                    noApplicantsTextView.setVisibility(View.VISIBLE);
                }
        );
    }

    private void fetchUsersForApplications(List<Application> applications) {
        Map<String, User> userMap = new HashMap<>();
        AtomicInteger counter = new AtomicInteger(applications.size());

        for (Application app : applications) {
            userCRUD.getUserById(app.getApplicantId(), new UserCRUD.OnUserLoadedListener() {
                @Override
                public void onUserLoaded(User user) {
                    if (user != null) {
                        userMap.put(app.getApplicantId(), user);
                    }
                    // When all user fetches are complete, setup the adapter
                    if (counter.decrementAndGet() == 0) {
                        setupRecyclerView(applications, userMap);
                    }
                }

                @Override
                public void onError(Exception e) {
                    if (counter.decrementAndGet() == 0) {
                        setupRecyclerView(applications, userMap);
                    }
                }
            });
        }
    }

    private void setupRecyclerView(List<Application> applications, Map<String, User> userMap) {
        applicantAdapter = new ApplicantAdapter(applications, userMap, this);
        applicantsRecyclerView.setAdapter(applicantAdapter);
        applicantsRecyclerView.setVisibility(View.VISIBLE);
        noApplicantsTextView.setVisibility(View.GONE);
    }

    @Override
    public void onStatusUpdate(Application app, Application.ApplicationStatus newStatus) {
        applicationCRUD.updateApplicationStatus(app.getApplicationId(), newStatus,
                () -> { // OnSuccess
                    Snackbar.make(rootLayout, "Application " + newStatus.toString().toLowerCase(), Snackbar.LENGTH_SHORT).show();
                    // Refresh the entire list to reflect the change
                    fetchAndDisplayApplicants(job.getJobId());
                },
                error -> { // OnError

                    Snackbar.make(rootLayout, "Failed to update status: " + error.getMessage(), Snackbar.LENGTH_LONG).show();
                }
        );
    }
}
