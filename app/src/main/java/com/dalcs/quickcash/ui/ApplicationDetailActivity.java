package com.dalcs.quickcash.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.dalcs.quickcash.R;

// Simple detail screen for one application.
// Showing status and let user mark ACCEPTED jobs as COMPLETED.
public class ApplicationDetailActivity extends AppCompatActivity {

    private String status;
    private TextView statusView;
    private Button markCompletedButton;
    private int position;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_application_detail);

        TextView titleView = findViewById(R.id.textDetailJobTitle);
        TextView employerView = findViewById(R.id.textDetailEmployer);
        // Initialize fields, not local variables
        statusView = findViewById(R.id.textDetailStatus);
        markCompletedButton = findViewById(R.id.buttonMarkCompleted);

        // Data passed from MyApplicationsAdapter
        String jobTitle = getIntent().getStringExtra("JOB_TITLE");
        String employerName = getIntent().getStringExtra("EMPLOYER_NAME");
        status = getIntent().getStringExtra("STATUS");
        position = getIntent().getIntExtra("POSITION", -1);

        titleView.setText(jobTitle);
        employerView.setText(employerName);
        statusView.setText(status);

        // AT-2 + AT-3:
        // Only ACCEPTED applications can press the button.
        boolean canComplete = "ACCEPTED".equalsIgnoreCase(status);
        markCompletedButton.setEnabled(canComplete);

        // AT-4: when user taps, mark as completed and send back result
        markCompletedButton.setOnClickListener(v -> markAsCompleted());
    }

    private void markAsCompleted() {
        // Update local status in this screen
        status = "COMPLETED";
        statusView.setText(status);
        markCompletedButton.setEnabled(false);

        Toast.makeText(this, "Marked as completed.", Toast.LENGTH_SHORT).show();

        // Send result back to MyApplicationsActivity so the list can update
        Intent data = new Intent();
        data.putExtra("POSITION", position);
        data.putExtra("NEW_STATUS", status);
        setResult(RESULT_OK, data);
        finish();
    }
}
