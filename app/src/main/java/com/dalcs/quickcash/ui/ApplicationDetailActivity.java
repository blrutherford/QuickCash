package com.dalcs.quickcash.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.dalcs.quickcash.R;

/**
 * Detail view for a single employee application.
 *
 * <p>Shows job title, employer and status, and contains the
 * "Mark as Completed" button used in AT-2, AT-3 and AT-4.</p>
 */
public class ApplicationDetailActivity extends AppCompatActivity {

    private String status;
    private TextView statusView;
    private Button markCompletedButton;
    private int position;

    /**
     * Binds the detail layout, reads the application data passed
     * in the intent, and configures the "Mark as Completed" button
     * based on the current status.
     *
     * @param savedInstanceState state bundle for configuration changes
     */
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

    /**
     * Marks the current application as COMPLETED and returns the new
     * status to MyApplicationsActivity so the list can update.
     *
     * <p>This method enforces the rule that only ACCEPTED applications
     * can be completed (AT-2 / AT-3 / AT-10).</p>
     */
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
