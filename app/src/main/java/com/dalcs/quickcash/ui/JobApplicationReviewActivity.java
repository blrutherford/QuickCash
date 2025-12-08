package com.dalcs.quickcash.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.dalcs.quickcash.R;
import com.dalcs.quickcash.firebase.ApplicationCRUD;
import com.dalcs.quickcash.firebase.UserCRUD;
import com.dalcs.quickcash.util.Messenger;
import com.dalcs.quickcash.util.PayPalCRUD;
import com.dalcs.quickcash.firebase.JobCRUD;
import com.dalcs.quickcash.util.Application;
import com.dalcs.quickcash.util.Job;
import com.dalcs.quickcash.util.User;
import com.google.android.material.snackbar.BaseTransientBottomBar;
import com.google.android.material.snackbar.Snackbar;
import com.paypal.android.sdk.payments.PaymentActivity;
import com.paypal.android.sdk.payments.PaymentConfirmation;

import org.json.JSONException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Activity that allows employers to review applications for a specific job posting.
 * Displays job details and a list of applicants with their information.
 * Employers can accept or decline applications from this screen.
 */
public class JobApplicationReviewActivity extends AppCompatActivity {

    // UI components for displaying job information
    private TextView jobTitleTextView, jobPayRateTextView, jobTypeTextView, jobDescriptionTextView, noApplicantsTextView;
    // RecyclerView for displaying the list of applicants
    private RecyclerView applicantsRecyclerView;
    // CRUD operations for managing applications
    private ApplicationCRUD applicationCRUD;
    // CRUD operations for managing user data
    private UserCRUD userCRUD;
    private JobCRUD jobCRUD;
    // PayPal payment processor
    private PayPalCRUD paymentProcessor;
    // Job object containing job details
    private Job job;
    // Adapter for the RecyclerView displaying applicants
    private ApplicantAdapter applicantAdapter;
    // Root layout for displaying Snackbar messages
    private View rootLayout;
    private Button closeJobButton;
    private Application applicationBeingPaid;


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

        paymentProcessor = new PayPalCRUD(this);
        applicationCRUD = new ApplicationCRUD();
        userCRUD = new UserCRUD();
        jobCRUD = new JobCRUD();


        rootLayout = findViewById(R.id.root_layout);
        jobTitleTextView = findViewById(R.id.jobDetailsTitle);
        jobPayRateTextView = findViewById(R.id.jobDetailsPayRate);
        jobTypeTextView = findViewById(R.id.jobDetailsType);
        jobDescriptionTextView = findViewById(R.id.jobDetailsDescription);
        applicantsRecyclerView = findViewById(R.id.applicantsRecyclerView);
        noApplicantsTextView = findViewById(R.id.noApplicantsTextView);
        closeJobButton = findViewById(R.id.closeJobButton);

        applicantsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Retrieve the job object from the intent
        job = (Job) getIntent().getSerializableExtra("JOB_OBJECT");
        if (job != null) {
            populateJobDetails(job);
            fetchAndDisplayApplicants(job.getJobId());
        } else {
            Snackbar.make(rootLayout, "Error: Job details not found.", BaseTransientBottomBar.LENGTH_LONG).show();
            finish();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 123) { // PAYPAL_REQUEST_CODE
            if (resultCode == AppCompatActivity.RESULT_OK) {
                PaymentConfirmation confirm = data.getParcelableExtra(PaymentActivity.EXTRA_RESULT_CONFIRMATION);
                if (confirm != null && applicationBeingPaid != null) {
                    try {
                        Log.i("Payment", "Payment successful: " + confirm.toJSONObject().toString(4));
                        Snackbar.make(rootLayout, "Payment Successful. Updating status...", BaseTransientBottomBar.LENGTH_LONG).show();

                        // Update the application status to PAID in Firebase
                        applicationCRUD.updateApplicationStatus(applicationBeingPaid.getApplicationId(), Application.ApplicationStatus.PAID,
                                () -> {
                                    // After application status is updated, refresh the list to update the UI
                                    fetchAndDisplayApplicants(job.getJobId());
                                },
                                error -> {
                                    Snackbar.make(rootLayout, "Payment successful, but failed to update application status.", BaseTransientBottomBar.LENGTH_LONG).show();
                                }
                        );

                    } catch (JSONException e) {
                        Log.e("Payment", "Error parsing payment confirmation", e);
                    }
                }
            } else if (resultCode == AppCompatActivity.RESULT_CANCELED) {
                Snackbar.make(rootLayout, "Payment Canceled.", BaseTransientBottomBar.LENGTH_SHORT).show();
            } else if (resultCode == PaymentActivity.RESULT_EXTRAS_INVALID) { // FIX: Use correct constant
                Snackbar.make(rootLayout, "Invalid payment details.", BaseTransientBottomBar.LENGTH_LONG).show();
            }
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
                    setupCloseJobButton(applications);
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
                    Snackbar.make(rootLayout, "Failed to load applicants: " + error.getMessage(), BaseTransientBottomBar.LENGTH_LONG).show();
                    applicantsRecyclerView.setVisibility(View.GONE);
                    noApplicantsTextView.setVisibility(View.VISIBLE);
                    setupCloseJobButton(null);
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
        // Create the listener here as an anonymous inner class
        ApplicantAdapter.OnApplicantActionListener listener = new ApplicantAdapter.OnApplicantActionListener() {
            @Override
            public void onStatusUpdate(Application app, Application.ApplicationStatus newStatus) {
                applicationCRUD.updateApplicationStatus(app.getApplicationId(), newStatus,
                        () -> { // OnSuccess
                            // Show success message and refresh the applicant list
                            Snackbar.make(rootLayout, "Application " + newStatus.toString().toLowerCase(), BaseTransientBottomBar.LENGTH_SHORT).show();
                            fetchAndDisplayApplicants(job.getJobId());
                        },
                        error -> { // OnError
                            // Show error message if update fails
                            Snackbar.make(rootLayout, "Failed to update status: " + error.getMessage(), BaseTransientBottomBar.LENGTH_LONG).show();
                        }
                );
            }

            @Override
            public void onPayEmployee(Application application) {
                if (job != null) {
                    String amount = job.getPayRate();
                    String description = "Payment for job: " + job.getTitle();
                    String employeeEmail = Objects.requireNonNull(userMap.get(application.getApplicantId())).getEmail();

                    int result = paymentProcessor.processPayment(amount, description, employeeEmail);

                    if(result == 0){
                        Messenger.createSnackBar("Could not initiate payment. Invalid amount.", rootLayout);
                    } else {
                        application.setStatus(Application.ApplicationStatus.COMPLETED);
                        job.setPaid(true);
                        closeJob();
                        Messenger.createSnackBar("Payment Complete", rootLayout);
                    }
                } else {
                    Snackbar.make(rootLayout, "Error: Cannot process payment without job details.", BaseTransientBottomBar.LENGTH_LONG).show();
                }
            }
        };

        applicantAdapter = new ApplicantAdapter(applications, userMap, listener);
        applicantsRecyclerView.setAdapter(applicantAdapter);
        applicantsRecyclerView.setVisibility(View.VISIBLE);
        noApplicantsTextView.setVisibility(View.GONE);
    }
    /**
     * Sets up the logic for the "Close Job" button. The button is only visible if there are no
     * employees who have completed the work but have not yet been paid.
     *
     * @param applications The list of current applications for this job. Can be null or empty.
     */
    private void setupCloseJobButton(@Nullable List<Application> applications) {
        // If the job is already permanently closed from the database, hide the button.
        if (job.getComplete()) {
            closeJobButton.setVisibility(View.GONE);
            return;
        }

        // Check if there are any unpaid employees who have completed the work.
        boolean hasUnpaidCompletedWork = false;
        if (applications != null) {
            for (Application app : applications) {
                // If an application is COMPLETED, it means the work is done but not yet paid.
                if (app.getStatus() == Application.ApplicationStatus.COMPLETED) {
                    hasUnpaidCompletedWork = true;
                    break;
                }
            }
        }

        // If there is unpaid work, hide the button. Otherwise, show it.
        if (hasUnpaidCompletedWork) {
            closeJobButton.setVisibility(View.GONE);
        } else {
            closeJobButton.setVisibility(View.VISIBLE);
            closeJobButton.setText("Close Job");
            closeJobButton.setOnClickListener(v -> {
               Snackbar.make(rootLayout, "Closing job...", BaseTransientBottomBar.LENGTH_LONG).show();

                closeJob();
            });
        }
    }

    //Pass two separate listeners to the closeJob method
    private void closeJob(){
        jobCRUD.closeJob(job.getJobId(),
                () -> { // OnSuccess Listener
                    Snackbar.make(rootLayout, "Job has been closed.", Snackbar.LENGTH_LONG).show();
                    closeJobButton.setVisibility(View.GONE); // Hide after successful closing
                    job.setComplete(true); // Update local object
                },
                error -> { // OnError Listener
                    Snackbar.make(rootLayout, "Error: " + error.getMessage(), Snackbar.LENGTH_LONG).show();
                }
        );
    }
}
