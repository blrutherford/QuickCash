package com.dalcs.quickcash.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.model.JobApplication;

import java.util.List;

// Adapter to show application row on the "My Applications" screen.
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

        // Colors based on different status
        String s = app.getStatus().toUpperCase();

        switch (s) {
            case "APPLIED":
                holder.status.setTextColor(context.getResources().getColor(R.color.status_applied));
                break;

            case "ACCEPTED":
                holder.status.setTextColor(context.getResources().getColor(R.color.status_accepted));
                break;

            case "COMPLETED":
                holder.status.setTextColor(context.getResources().getColor(R.color.status_completed));
                break;

            case "DECLINED":
                holder.status.setTextColor(context.getResources().getColor(R.color.status_declined));
                break;

            default:
                holder.status.setTextColor(context.getResources().getColor(android.R.color.black));
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ApplicationDetailActivity.class);
            intent.putExtra("JOB_TITLE", app.getJobTitle());
            intent.putExtra("EMPLOYER_NAME", app.getEmployerName());
            intent.putExtra("STATUS", app.getStatus());
            intent.putExtra("POSITION", holder.getAdapterPosition());
            ((Activity) context).startActivityForResult(intent, 1001);
        });
    }

    @Override
    public int getItemCount() {
        return applications.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        TextView employer;
        TextView status;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.textJobTitle);
            employer = itemView.findViewById(R.id.textEmployer);
            status = itemView.findViewById(R.id.textStatus);
        }
    }
}
