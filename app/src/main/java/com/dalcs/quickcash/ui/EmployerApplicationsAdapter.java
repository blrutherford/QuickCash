package com.dalcs.quickcash.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.dalcs.quickcash.R;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.List;

// An adapter to show applications for a job on employer view.
// Each row is clickable to request a status change (AT-8).
public class EmployerApplicationsAdapter
        extends RecyclerView.Adapter<EmployerApplicationsAdapter.ViewHolder> {

    public interface OnStatusChangeRequested {
        void onStatusChange(DocumentSnapshot doc);
    }

    private final List<DocumentSnapshot> applications;
    private final OnStatusChangeRequested callback;

    public EmployerApplicationsAdapter(List<DocumentSnapshot> applications,
                                       OnStatusChangeRequested callback) {
        this.applications = applications;
        this.callback = callback;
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
        DocumentSnapshot doc = applications.get(position);

        String status = doc.getString("status");
        if (status == null) {
            status = "APPLIED";
        }

        // Label as "Application 1", "Application 2", ...
        String label = "Application " + (position + 1);

        holder.labelView.setText(label);
        holder.statusView.setText(status);

        holder.itemView.setOnClickListener(v -> {
            if (callback != null) {
                callback.onStatusChange(doc);
            }
        });
    }

    @Override
    public int getItemCount() {
        return applications.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView labelView;
        TextView statusView;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            labelView = itemView.findViewById(R.id.textApplicationLabel);
            statusView = itemView.findViewById(R.id.textApplicationStatus);
        }
    }
}
