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
 * Adapter showing individual applications for a single job (employer view).
 * Supports advancing status: APPLIED → ACCEPTED → COMPLETED and rejecting.
 */
public class EmployerApplicationsAdapter extends RecyclerView.Adapter<EmployerApplicationsAdapter.ViewHolder> {

    private final Context context;
    private final List<JobApplication> applications;
    private final List<String> applicationIds;

    public EmployerApplicationsAdapter(Context context,
                                       List<JobApplication> applications,
                                       List<String> applicationIds) {
        this.context = context;
        this.applications = applications;
        this.applicationIds = applicationIds;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_employer_application, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        JobApplication app = applications.get(position);

        holder.applicantName.setText(app.getJobTitle()); // placeholder: using job title as identifier
        holder.statusView.setText(app.getStatus());

        String status = app.getStatus() != null ? app.getStatus().toUpperCase() : "";

        // Hide Accept/Reject when the application is already COMPLETED.
        if ("COMPLETED".equals(status)) {
            holder.acceptButton.setVisibility(View.GONE);
            holder.rejectButton.setVisibility(View.GONE);
        } else {
            holder.acceptButton.setVisibility(View.VISIBLE);
            holder.rejectButton.setVisibility(View.VISIBLE);
        }

        String appId = applicationIds.get(position);

        holder.acceptButton.setOnClickListener(v ->
                updateStatus(appId, "ACCEPTED", position)
        );

        holder.rejectButton.setOnClickListener(v ->
                updateStatus(appId, "DECLINED", position)
        );
    }

    @Override
    public int getItemCount() {
        return applications.size();
    }

    /**
     * Updates the status field of this application in Realtime Database.
     */
    private void updateStatus(String applicationId, String newStatus, int position) {
        if (applicationId == null || applicationId.trim().isEmpty()) {
            Toast.makeText(context, "Unable to update this application.", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseDatabase.getInstance()
                .getReference("jobApplications")
                .child(applicationId)
                .child("status")
                .setValue(newStatus)
                .addOnSuccessListener(unused -> {
                    applications.get(position).setStatus(newStatus);
                    notifyItemChanged(position);
                    Toast.makeText(context,
                            "Status updated to " + newStatus,
                            Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(context,
                                "Failed to update status.",
                                Toast.LENGTH_SHORT).show()
                );
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView applicantName;
        TextView statusView;
        Button acceptButton;
        Button rejectButton;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            applicantName = itemView.findViewById(R.id.textApplicantName);
            statusView = itemView.findViewById(R.id.textApplicationStatus);
            acceptButton = itemView.findViewById(R.id.buttonAccept);
            rejectButton = itemView.findViewById(R.id.buttonReject);
        }
    }
}
