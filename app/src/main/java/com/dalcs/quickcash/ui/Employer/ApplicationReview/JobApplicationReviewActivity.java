package com.dalcs.quickcash.ui.Employer.ApplicationReview;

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
import com.dalcs.quickcash.model.Application;
import com.dalcs.quickcash.model.Job;
import com.dalcs.quickcash.model.User;
import com.google.android.material.snackbar.Snackbar;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Activity that allows employers to review applications for a specific job posting.
 * Displays job details and a list of applicants with their information.
 * Employers can accept or decline applications from this screen.
 */
public class JobApplicationReviewActivity extends AppCompatActivity implements ApplicantAdapter.OnApplicantActionListener {

    // UI components for displaying job information
    private TextView jobTitleTextView, jobPayRateTextView, jobTypeTextView, jobDescriptionTextView, noApplicantsTextView;
    // RecyclerView for displaying the list of applicants
    private RecyclerView applicantsRecyclerView;
    // CRUD operations for managing applications
    private ApplicationCRUD applicationCRUD;
    // CRUD operations for managing user data
    private UserCRUD userCRUD;
    // The job being reviewed
    private Job job;
    // Adapter for the RecyclerView displaying applicants
    private ApplicantAdapter applicantAdapter;
    // Root layout for displaying Snackbar messages
    private View rootLayout;

    /**
     * Initializes the activity and sets up the UI components.
     * Retrieves the job object from the intent and populates job details.
     * Fetches and displays all applications for this job.
     *
     * @param savedInstanceState If the activity is being re-initialized after previously being shut down,
     *                           this Bundle contains the data it most recently supplied.
     */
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

        // Retrieve the job object from the intent
        job = (Job) getIntent().getSerializableExtra("JOB_OBJECT");
        if (job != null) {
            populateJobDetails(job);
            fetchAndDisplayApplicants(job.getJobId());
        } else {
            Snackbar.make(rootLayout, "Error: Job details not found.", Snackbar.LENGTH_LONG).show();
            finish();
        }
    }

    /**
     * Populates the job detail text views with information from the Job object.
     *
     * @param job The Job object containing the job information to display
     */
    private void populateJobDetails(Job job) {
        jobTitleTextView.setText(job.getTitle());
        jobPayRateTextView.setText(String.format("$%s / hour", job.getPayRate()));
        jobTypeTextView.setText(job.getCategory());
        jobDescriptionTextView.setText(job.getDescription());
    }

    /**
     * Fetches all applications for the specified job ID from the database.
     * If applications are found, fetches user details for each applicant.
     * Shows appropriate UI based on whether applications exist.
     *
     * @param jobId The ID of the job to fetch applications for
     */
    private void fetchAndDisplayApplicants(String jobId) {
        applicationCRUD.getApplicationsByJobId(jobId,
                applications -> {
                    // Success callback: check if any applications exist
                    if (applications.isEmpty()) {
                        applicantsRecyclerView.setVisibility(View.GONE);
                        noApplicantsTextView.setVisibility(View.VISIBLE);
                        return;
                    }
                    // We have applications, now fetch the user details for each one
                    fetchUsersForApplications(applications);
                },
                error -> {
                    // Error callback: show error message and hide RecyclerView
                    Snackbar.make(rootLayout, "Failed to load applicants: " + error.getMessage(), Snackbar.LENGTH_LONG).show();
                    applicantsRecyclerView.setVisibility(View.GONE);
                    noApplicantsTextView.setVisibility(View.VISIBLE);
                }
        );
    }

    /**
     * Fetches user details for all applicants in parallel.
     * Uses an AtomicInteger counter to track when all async operations complete.
     * Once all user data is fetched, sets up the RecyclerView adapter.
     *
     * @param applications List of Application objects to fetch user data for
     */
    private void fetchUsersForApplications(List<Application> applications) {
        // Map to store user data keyed by applicant ID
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

    /**
     * Sets up the RecyclerView with the ApplicantAdapter.
     * Makes the RecyclerView visible and hides the "no applicants" message.
     *
     * @param applications List of Application objects to display
     * @param userMap Map of user IDs to User objects for applicant details
     */
    private void setupRecyclerView(List<Application> applications, Map<String, User> userMap) {
        applicantAdapter = new ApplicantAdapter(applications, userMap, this);
        applicantsRecyclerView.setAdapter(applicantAdapter);
        applicantsRecyclerView.setVisibility(View.VISIBLE);
        noApplicantsTextView.setVisibility(View.GONE);
    }

    /**
     * Handles status updates when an employer accepts or declines an application.
     * Updates the application status in the database and refreshes the applicant list.
     * This method is called by the ApplicantAdapter when action buttons are clicked.
     *
     * @param app The Application object being updated
     * @param newStatus The new status to apply (ACCEPTED, DECLINED, etc.)
     */
    @Override
    public void onStatusUpdate(Application app, Application.ApplicationStatus newStatus) {
        applicationCRUD.updateApplicationStatus(app.getApplicationId(), newStatus,
                () -> { // OnSuccess
                    // Show success message and refresh the applicant list
                    Snackbar.make(rootLayout, "Application " + newStatus.toString().toLowerCase(), Snackbar.LENGTH_SHORT).show();
                    fetchAndDisplayApplicants(job.getJobId());
                },
                error -> { // OnError
                    // Show error message if update fails
                    Snackbar.make(rootLayout, "Failed to update status: " + error.getMessage(), Snackbar.LENGTH_LONG).show();
                }
        );
    }
}
