package com.dalcs.quickcash.ui.Employer;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.service.autofill.Validators;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import android.widget.LinearLayout;
import android.widget.TextView;


import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.firebase.JobCRUD;
import com.dalcs.quickcash.firebase.UserCRUD;
import com.dalcs.quickcash.util.Messenger;
import com.dalcs.quickcash.util.PayPalCRUD;
import com.dalcs.quickcash.ui.Employer.ApplicationReview.JobApplicationReviewActivity;
import com.dalcs.quickcash.model.Job;
import com.dalcs.quickcash.ui.Employer.PostJob.JobPostingActivity;
import com.dalcs.quickcash.ui.LoginActivity;
import com.dalcs.quickcash.ui.SettingActivity;

import java.util.List;


/**
 * Activity that displays the employer's dashboard.
 * Shows a list of all jobs posted by the current employer.
 * Allows employers to post new jobs and review applications for their posted jobs.
 */
public class EmployerDashboardActivity extends AppCompatActivity {
    // Container for dynamically displaying job list items
    private LinearLayout jobsContainer;
    // CRUD operations for job management
    private JobCRUD jobCRUD;
    // CRUD operations for user management
    private UserCRUD userCRUD;

    /**
     * Initializes the activity, sets up the UI, and configures click listeners.
     * Enables edge-to-edge display and handles window insets for proper layout.
     *
     * @param savedInstanceState If the activity is being re-initialized after previously being shut down,
     *                           this Bundle contains the data it most recently supplied.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_employer_dashboard2);

        // Configure window insets to handle system bars properly
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.employer), (v, insets) -> {
            Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(sb.left, sb.top, sb.right, sb.bottom);
            return insets;
        });

        // Set up the toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        boolean shouldShowMessage = getIntent().getBooleanExtra("SHOW_ROLE_SWITCH_TOAST_EMPLOYER", false);
        if (shouldShowMessage){
            Messenger.createSnackBar("Successfully changed to Employer", EmployerDashboardActivity.this);
        }

        // Initialize CRUD operations
        jobCRUD = new JobCRUD();
        userCRUD = new UserCRUD();

        // Get reference to the container that will hold the job list
        jobsContainer = findViewById(R.id.jobsContainer);
        Button oldJobsButton = findViewById(R.id.viewOldJobsButton);

        // Set up click listener for the "Post Job" button
        setupOldJobsButton(oldJobsButton);
        Button goToPostJobButton = findViewById(R.id.goToPostJobButton);
        goToPostJobButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(EmployerDashboardActivity.this, JobPostingActivity.class);
                startActivity(intent);
            }
        });
    }

    /**
     * Fetches all jobs posted by the current employer from the database.
     * Displays the jobs in the UI or shows an appropriate message if no jobs are found.
     */
    private void fetchPostedJobs() {
        // Get the current user's ID
        String currentUserId = userCRUD.getUserId();
        if (currentUserId == null || currentUserId.isEmpty()) {
            Messenger.createSnackBar("Error: Could not identify current user.", EmployerDashboardActivity.this);
            return;
        }

        // Fetch jobs posted by the current user
        jobCRUD.getJobsByPosterId(currentUserId,
                jobs -> {
                    // Success callback: display the jobs
                    displayJobs(jobs);
                    if (jobs.isEmpty()) {
                        Messenger.createSnackBar("You have not posted any jobs yet.", EmployerDashboardActivity.this);
                    }
                },
                e -> {
                    // Error callback: log the error and show a toast message
                    Log.e("EmployerDashboard", "Error fetching jobs: ", e);
                    Messenger.createSnackBar("Failed to load jobs.", EmployerDashboardActivity.this);
                }
        );
    }

    /**
     * Dynamically creates and displays job list items in the jobs container.
     * Each job is displayed as a clickable TextView showing the title and pay rate.
     * Clicking on a job navigates to the JobApplicationReviewActivity.
     *
     * @param jobs List of Job objects to display
     */
    @SuppressLint("SetTextI18n")
    private void displayJobs(List<Job> jobs) {
        // Clear any old views from the container before adding new ones
        jobsContainer.removeAllViews();
        if (jobs.isEmpty()){
            TextView status = getTextView();
            jobsContainer.addView(status);
        }
        for (Job job : jobs) {
            // Create a new TextView for each job
            TextView jobTextView = new TextView(this);

            // Customize the TextView's appearance
            String title = job.getTitle() + " - $" + job.getPayRate();
            jobTextView.setText(title);
            jobTextView.setTextSize(20f);
            jobTextView.setPadding(0, 12, 0, 12);
            jobTextView.setClickable(true);
            jobTextView.setFocusable(true);

            // Set up click listener to navigate to job application review screen
            jobTextView.setOnClickListener(v -> {
                Intent intent = new Intent(EmployerDashboardActivity.this, JobApplicationReviewActivity.class);
                intent.putExtra("JOB_OBJECT", job);
                startActivity(intent);
            });
            jobsContainer.addView(jobTextView);
            // Add a divider for visual separation
            View divider = new View(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    1 // height of 1 pixel
            );
            params.setMargins(0, 8, 0, 8);
            divider.setLayoutParams(params);
            divider.setBackgroundColor(ContextCompat.getColor(this, android.R.color.darker_gray));
            jobsContainer.addView(divider);
        }
    }
    private void setupOldJobsButton(Button btn){
        btn.setOnClickListener(v -> {
            String employerID = userCRUD.getUserId();
            jobCRUD.getPaidJobsByEmployerID(employerID, paidJobs -> {
                if (paidJobs.isEmpty()){
//                  // let user know they are don't have any paid and completed jobs
                    new AlertDialog.Builder(this)
                            .setTitle("No jobs completed")
                            .setMessage("Post and complete payment some jobs for them to appear in the completed list")
                            .setPositiveButton("OK", null)
                            .show();
                } else {
                    showPaidJobs(paidJobs);
                }
            }, e -> {
                Messenger.createSnackBar("Could not get complete jobs", EmployerDashboardActivity.this);
            });
        });
    }


    private void showPaidJobs(List<Job> jobs){
        String[] jobTitles = new String[jobs.size()];
        for (int i = 0; i < jobs.size(); i++) {
            jobTitles[i] = jobs.get(i).getTitle() + "~ $" + jobs.get(i).getPayRate();
        }
        new AlertDialog.Builder(this)
                .setTitle("Completed Jobs")
                .setItems(jobTitles, (dialog, index) ->{
                    Job job = jobs.get(index);
                    showJobDetailsDialog(job);
                })
                .setNegativeButton("Back", null)
                .show();
    }
    private void showJobDetailsDialog(Job job) {
        StringBuilder details = new StringBuilder();
        details.append("Title: ").append(job.getTitle()).append("\n\n");
        details.append("Salary: $").append(job.getPayRate()).append("\n\n");
        details.append("Description: ").append(job.getDescription()).append("\n\n");
        details.append("Location: ").append(job.getLocation()).append("\n\n");
        details.append("Category: ").append(job.getCategory()).append("\n\n");
        details.append("Status: ").append(job.isPaid() ? "Paid" : "Ongoing").append("\n");

        new AlertDialog.Builder(this)
                .setTitle("Job Details")
                .setMessage(details.toString())
                .setPositiveButton("OK", null)
                .show();
    }

    @SuppressLint("SetTextI18n")
    @NonNull
    private TextView getTextView() {
        TextView status = new TextView(this);
        status.setText("No Current Job Postings.");
        status.setTextSize(18f);
        status.setPadding(15, 8, 15, 8);
        status.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
        params.setMargins(0, 10, 0, 10);
        status.setLayoutParams(params);
        return status;
    }


    /**
     * Inflates the options menu for the activity.
     *
     * @param menu The options menu in which items are placed
     * @return true to display the menu, false otherwise
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        return true;
    }

    /**
     * Handles menu item selection.
     * Currently handles the settings menu item.
     *
     * @param item The menu item that was selected
     * @return true if the item was handled, false otherwise
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_settings) {
            startActivity(new Intent(this, SettingActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Called when the activity becomes visible to the user.
     * Checks if the user is logged in and fetches posted jobs if authenticated.
     * Redirects to login if the user is not authenticated.
     */
    @Override
    protected void onStart() {
        super.onStart();

        // Verify user authentication before loading jobs
        if (userCRUD.isUserLoggedIn()) {
            fetchPostedJobs();
        } else {
            // Redirect to login if user is not authenticated
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        }
    }
}
