package com.dalcs.quickcash.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.model.JobApplication;

import java.util.List;

// Adapter showing individual applications for a single job (employer view).
// AT-8 / AT-9.
public class EmployerApplicationsAdapter extends RecyclerView.Adapter<EmployerApplicationsAdapter.ViewHolder> {

    private final Context context;
    private final List<JobApplication> applications;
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

        holder.applicantName.setText(app.getJobTitle());
        holder.statusView.setText(app.getStatus());
    }

    @Override
    public int getItemCount() {
        return applications.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView applicantName;
        TextView statusView;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            applicantName = itemView.findViewById(R.id.textApplicantName);
            statusView = itemView.findViewById(R.id.textApplicationStatus);
        }
    }
}
