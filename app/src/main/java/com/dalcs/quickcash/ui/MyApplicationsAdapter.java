package com.dalcs.quickcash.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.model.JobApplication;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

/**
 * Adapter for displaying employee job applications with status.
 * Supports marking an ACCEPTED application as COMPLETED through a button.
 */
public class MyApplicationsAdapter extends RecyclerView.Adapter<MyApplicationsAdapter.ViewHolder> {

    private final Context context;
    private final List<JobApplication> applications;

    public MyApplicationsAdapter(Context context, List<JobApplication> applications) {
        this.context = context;
        this.applications = applications;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_application, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        JobApplication app = applications.get(position);

        holder.title.setText(app.getJobTitle());
        holder.employer.setText(app.getEmployerName());
        holder.status.setText(app.getStatus());

        String s = app.getStatus() != null ? app.getStatus().toUpperCase() : "";

        // Set status color
        switch (s) {
            case "APPLIED":
                holder.status.setTextColor(context.getColor(R.color.status_applied));
                break;
            case "ACCEPTED":
                holder.status.setTextColor(context.getColor(R.color.status_accepted));
                break;
            case "COMPLETED":
                holder.status.setTextColor(context.getColor(R.color.status_completed));
                break;
            case "DECLINED":
                holder.status.setTextColor(context.getColor(R.color.status_declined));
                break;
            default:
                holder.status.setTextColor(context.getColor(android.R.color.black));
        }

        // Show Complete button only when status == ACCEPTED
        if ("ACCEPTED".equals(s)) {
            holder.completeButton.setVisibility(View.VISIBLE);
        } else {
            holder.completeButton.setVisibility(View.GONE);
        }

        // On click → update status to COMPLETED
        holder.completeButton.setOnClickListener(v ->
                markAsCompleted(app, position)
        );
    }

    @Override
    public int getItemCount() {
        return applications.size();
    }

    /**
     * Updates the application's status in Realtime Database and refreshes UI.
     */
    private void markAsCompleted(JobApplication app, int position) {
        String applicationId = app.getApplicationId();
        if (applicationId == null || applicationId.trim().isEmpty()) {
            Toast.makeText(context, "Unable to update this application.", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseDatabase.getInstance()
                .getReference("jobApplications")
                .child(applicationId)
                .child("status")
                .setValue("COMPLETED")
                .addOnSuccessListener(unused -> {
                    app.setStatus("COMPLETED");
                    notifyItemChanged(position);
                    Toast.makeText(context, "Job marked as completed.", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(context,
                                "Failed to update status.",
                                Toast.LENGTH_SHORT).show()
                );
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        TextView employer;
        TextView status;
        Button completeButton;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.textJobTitle);
            employer = itemView.findViewById(R.id.textEmployer);
            status = itemView.findViewById(R.id.textStatus);
            completeButton = itemView.findViewById(R.id.buttonComplete);
        }
    }
}
