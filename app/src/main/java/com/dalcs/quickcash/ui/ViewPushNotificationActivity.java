package com.dalcs.quickcash.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.util.Job;
import com.google.android.material.button.MaterialButton;

/**
 * UI for the notification
 */
public class ViewPushNotificationActivity extends AppCompatActivity {
    //initialize variables
    private TextView titleTV;
    private TextView bodyTV;
    private TextView jobLocationTV;
    private Job job;

    /**
     * set up the UI
     * @param savedInstanceState If the activity is being re-initialized after
     *     previously being shut down then this Bundle contains the data it most
     *     recently supplied in {@link #onSaveInstanceState}.  <b><i>Note: Otherwise it is null.</i></b>
     *
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_push_notification);
        init();
        setData();

        MaterialButton viewJob = findViewById(R.id.viewJobButton);

        //get fields for job details page
        viewJob.setOnClickListener(v -> {
            Intent intent = new Intent(this, JobDetail.class);
            Bundle extras = getIntent().getExtras();
            intent.putExtra("title", extras.getString("title"));
            intent.putExtra("category", extras.getString("category"));
            intent.putExtra("employerId", extras.getString("employerId"));
            intent.putExtra("location", extras.getString("jobLocation"));
            intent.putExtra("payRate", extras.getString("payRate"));
            intent.putExtra("description", extras.getString("description"));
            intent.putExtra("timestamp", extras.getString("timestamp"));
            startActivity(intent);
        });
    }

    /**
     * set the fields in the notification
     */
    private void init() {
        //binding the views with the variables
        titleTV = findViewById(R.id.titleTV);
        bodyTV = findViewById(R.id.bodyTV);
        jobLocationTV = findViewById(R.id.jobLocationTV);
    }

    /**
     * get the fields for the notification and set them
     */
    private void setData() {
        //whatever data is received in the push notification, the variables are being set to that
        final Bundle extras = getIntent().getExtras();
        final String title = extras.getString("title");
        final String body = extras.getString("body");
        final String jobLocation = extras.getString("jobLocation");

        titleTV.setText(title);
        bodyTV.setText(body);
        jobLocationTV.setText(jobLocation);
    }
}