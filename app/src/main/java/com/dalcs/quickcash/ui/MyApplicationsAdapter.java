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
import com.dalcs.quickcash.firebase.ApplicationCRUD;
import com.dalcs.quickcash.model.Application;

import java.util.List;

/**
 * Adapter for displaying employee job applications with status.
 * Supports marking an ACCEPTED application as COMPLETED through a button.
 */
public class MyApplicationsAdapter extends RecyclerView.Adapter<MyApplicationsAdapter.ViewHolder> {

    private final Context context;
    private final List<Application> applications;
    // FIX: Add an instance of ApplicationCRUD
    private final ApplicationCRUD applicationCRUD;

    public MyApplicationsAdapter(Context context, List<Application> applications) {
        this.context = context;
        this.applications = applications;
        // FIX: Initialize ApplicationCRUD
        this.applicationCRUD = new ApplicationCRUD();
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
        Application app = applications.get(position);

        holder.title.setText(app.getJobTitle());
        Application.ApplicationStatus status = app.getStatus();
        holder.status.setText(status.toString());

        switch (status) {
            case PENDING:
                holder.status.setTextColor(context.getColor(R.color.status_applied));
                break;
            case ACCEPTED:
                holder.status.setTextColor(context.getColor(R.color.status_accepted));
                break;
            case DECLINED:
                holder.status.setTextColor(context.getColor(R.color.status_declined));
                break;
            case COMPLETED:
                holder.status.setTextColor(context.getColor(R.color.status_completed));
                break;
            default:
                holder.status.setTextColor(context.getColor(android.R.color.black));
        }

        // Show button only if ACCEPTED
        if (status == Application.ApplicationStatus.ACCEPTED) {
            holder.completeButton.setVisibility(View.VISIBLE);
        } else {
            holder.completeButton.setVisibility(View.GONE);
        }

        holder.completeButton.setOnClickListener(v ->
                markAsCompleted(app, position)
        );
    }

    @Override
    public int getItemCount() {
        return applications.size();
    }

    /**
     * FIX: Updates the application's status using ApplicationCRUD.
     */
    private void markAsCompleted(Application app, int position) {
        String applicationId = app.getApplicationId();
        if (applicationId == null || applicationId.trim().isEmpty()) {
            Toast.makeText(context, "Unable to update this application.", Toast.LENGTH_SHORT).show();
            return;
        }

        // The new status to set.
        Application.ApplicationStatus newStatus = Application.ApplicationStatus.COMPLETED;
        applicationCRUD.updateApplicationStatus(applicationId, newStatus,
                () -> {
                    app.setStatus(newStatus);
                    notifyItemChanged(position);
                    Toast.makeText(context, "Job marked as completed.", Toast.LENGTH_SHORT).show();
                },
                e -> Toast.makeText(context, "Failed to update status: " + e.getMessage(), Toast.LENGTH_SHORT).show()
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
            status = itemView.findViewById(R.id.textStatus);
            completeButton = itemView.findViewById(R.id.buttonComplete);
        }
    }
}
