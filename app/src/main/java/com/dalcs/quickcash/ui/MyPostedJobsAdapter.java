package com.dalcs.quickcash.ui;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.model.EmployerJobSummary;

/**
 * RecyclerView adapter for the employer "My Posted Jobs" list.
 *
 * <p>Shows a card for each job with title and application count,
 * and forwards row clicks to EmployerApplicationsActivity (AT-7).</p>
 */
public class MyPostedJobsAdapter extends RecyclerView.Adapter<MyPostedJobsAdapter.ViewHolder> {

    private final Context context;
    private final java.util.List<EmployerJobSummary> jobs;

    public MyPostedJobsAdapter(Context context,
                               java.util.List<EmployerJobSummary> jobs) {
        this.context = context;
        this.jobs = jobs;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_my_posted_job, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        EmployerJobSummary job = jobs.get(position);

        holder.title.setText(job.getJobTitle());
        holder.employer.setText(job.getEmployerName());

        String countText = job.getApplicationCount() + " application";
        if (job.getApplicationCount() != 1) {
            countText += "s";
        }
        holder.count.setText(countText);

        String jobId = job.getJobId();

        // AT-7: when employer taps a job, open the applications list.
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, EmployerApplicationsActivity.class);
            intent.putExtra("JOB_ID", jobId);
            intent.putExtra("JOB_TITLE", job.getJobTitle());
            intent.putExtra("EMPLOYER_NAME", job.getEmployerName());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return jobs.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView employer;
        final TextView count;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.textJobTitle);
            employer = itemView.findViewById(R.id.textJobEmployer);
            count = itemView.findViewById(R.id.textApplicationCount);
        }
    }
}
