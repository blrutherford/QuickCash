package com.dalcs.quickcash.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.dalcs.quickcash.R;

// For now showing one application and let user tap "Mark as Completed" on ACCEPTED case.
public class ApplicationDetailActivity extends AppCompatActivity {

    private String status;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_application_detail);

        TextView titleView = findViewById(R.id.textDetailJobTitle);
        TextView employerView = findViewById(R.id.textDetailEmployer);
        TextView statusView = findViewById(R.id.textDetailStatus);
        Button markCompletedButton = findViewById(R.id.buttonMarkCompleted);

        // Data passed from MyApplicationsAdapter
        String jobTitle = getIntent().getStringExtra("JOB_TITLE");
        String employerName = getIntent().getStringExtra("EMPLOYER_NAME");
        status = getIntent().getStringExtra("STATUS");

        titleView.setText(jobTitle);
        employerView.setText(employerName);
        statusView.setText(status);

        // AT-2 + AT-3:
        // Only ACCEPTED applications can press the button.
        boolean canComplete = "ACCEPTED".equalsIgnoreCase(status);
        markCompletedButton.setEnabled(canComplete);

        markCompletedButton.setOnClickListener(v -> {
            // For AT-2 make it clickable for ACCEPTED.
            // Will do the real status change in AT-4.
            Toast.makeText(this,
                    "Mark as Completed clicked (logic comes in AT-4).",
                    Toast.LENGTH_SHORT).show();
        });
    }
}
