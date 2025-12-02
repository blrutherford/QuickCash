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

// Adapter showing individual applications for a single job (employer view).
// AT-8 / AT-9.
public class EmployerApplicationsAdapter extends RecyclerView.Adapter<EmployerApplicationsAdapter.ViewHolder> {

    private final Context context;
    private final List<JobApplication> applications;
    // List of Realtime Database IDs so employers can update status on press.
    private final List<String> docIds;

    public EmployerApplicationsAdapter(Context context,
                                       List<JobApplication> applications,
                                       List<String> docIds) {
        this.context = context;
        this.applications = applications;
        this.docIds = docIds;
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

        // If storing an applicant name in JobApplication, show it here.
        // For now just showing job title as a placeholder "identifier".
        holder.applicantName.setText(app.getJobTitle());
        holder.statusView.setText(app.getStatus());

        String docId = docIds.get(position);

        // When employer taps "Accept", move status to ACCEPTED.
        holder.acceptButton.setOnClickListener(v ->
                updateStatus(docId, "ACCEPTED"));

        // When employer taps "Reject", move status to DECLINED.
        holder.rejectButton.setOnClickListener(v ->
                updateStatus(docId, "DECLINED"));
    }

    @Override
    public int getItemCount() {
        return applications.size();
    }

    /**
     * Updates the status field for a given application in Realtime Database.
     * The docId here is the node key under /jobApplications.
     */
    private void updateStatus(String docId, String newStatus) {
        FirebaseDatabase.getInstance()
                .getReference("jobApplications")
                .child(docId)
                .child("status")
                .setValue(newStatus)
                .addOnSuccessListener(unused ->
                        Toast.makeText(context,
                                "Status updated to " + newStatus,
                                Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(context,
                                "Failed to update status",
                                Toast.LENGTH_SHORT).show());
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
