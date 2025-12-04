package com.dalcs.quickcash.ui;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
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
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.firebase.JobCRUD;
import com.dalcs.quickcash.firebase.UserCRUD;
import com.dalcs.quickcash.util.Job;
import com.dalcs.quickcash.util.Messenger;
import com.dalcs.quickcash.util.PayPalCRUD;

import org.w3c.dom.Text;

import java.util.List;


public class EmployerDashboardActivity extends AppCompatActivity {
    private LinearLayout jobsContainer;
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
        boolean shouldShowMessage = getIntent().getBooleanExtra("SHOW_ROLE_SWITCH_TOAST_EMPLOYER", false);
        if (shouldShowMessage){
            Messenger.createSnackBar("Successfully changed to Employer", EmployerDashboardActivity.this);
        }

        jobCRUD = new JobCRUD();
        userCRUD = new UserCRUD();

        jobsContainer = findViewById(R.id.jobsContainer);
        Button oldJobsButton = findViewById(R.id.viewOldJobsButton);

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

    private void fetchPostedJobs() {
        String currentUserId = userCRUD.getUserId();
        if (currentUserId == null || currentUserId.isEmpty()) {
            Messenger.createSnackBar("Error: Could not identify current user.", EmployerDashboardActivity.this);
            return;
        }

        jobCRUD.getJobsByPosterId(currentUserId,
                jobs -> {
                    displayJobs(jobs);
                    if (jobs.isEmpty()) {
                        Messenger.createSnackBar("You have not posted any jobs yet.", EmployerDashboardActivity.this);
                    }
                },
                e -> {
                    Log.e("EmployerDashboard", "Error fetching jobs: ", e);
                    Messenger.createSnackBar("Failed to load jobs.", EmployerDashboardActivity.this);
                }
        );
    }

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
            jobTextView.setText(job.getTitle() + " - $" + job.getPayRate());
            jobTextView.setTextSize(20f);
            jobTextView.setPadding(0, 12, 0, 12); // Add some vertical spacing

            // Add the newly created TextView to our LinearLayout container
            jobsContainer.addView(jobTextView);

            // If the job is marked as complete from the firebase list it with a pay button
            if (job.getComplete()){
                Button paynow = new Button(this);
                paynow.setText("Complete Payment");
                paynow.setOnClickListener(v -> {
                    PayPalCRUD payPalCRUD = new PayPalCRUD(EmployerDashboardActivity.this);
                    if (payPalCRUD.processPayment(job.getPayRate(), "Job complete payment") == 1){
                        job.setPaid(true);
                    }
                });
                jobsContainer.addView(paynow);
            } else {
                TextView status = new TextView(this);
                status.setText("Job in Process");
                status.setTextSize(18f);
                status.setPadding(15, 8, 15, 8);
                status.setBackgroundColor(getResources().getColor(android.R.color.holo_red_light));
                status.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
                LinearLayout.LayoutParams params =
                        new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                        );
                params.setMargins(0, 10, 0, 10);
                status.setLayoutParams(params);
                jobsContainer.addView(status);
            }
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
