package com.dalcs.quickcash.ui;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.util.Job;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class JobSearchAdapter extends RecyclerView.Adapter<JobSearchAdapter.JobViewHolder> {

    private final List<Job> data = new ArrayList<>();

    public static class JobViewHolder extends RecyclerView.ViewHolder {
        TextView text1;
        TextView text2;

        public JobViewHolder(@NonNull View itemView) {
            super(itemView);
            text1 = itemView.findViewById(android.R.id.text1);
            text2 = itemView.findViewById(android.R.id.text2);
        }
    }

    @NonNull
    @Override
    public JobViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
        return new JobViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull JobViewHolder holder, int position) {
        Job job = data.get(position);
        if (job == null) return;

        holder.text1.setText(job.getTitle() != null ? job.getTitle() : "(No Title)");
        String employer = (job.getEmployerId() != null && !job.getEmployerId().isEmpty()) ? job.getEmployerId() : "Unknown Employer";
        String category = (job.getCategory() != null && !job.getCategory().isEmpty()) ? job.getCategory() : "Unknown Category";
        String detailText = "Employer: " + employer + "    Category: " + category;
        holder.text2.setText(detailText);

        holder.itemView.setOnClickListener(v -> {
            Context context = holder.itemView.getContext();
            Intent intent = new Intent(context, JobDetail.class);

            intent.putExtra("JOB_OBJECT", job);

            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    void update(List<Job> items) {
        data.clear();
        if (items != null) {
            data.addAll(items);
        }
        notifyDataSetChanged();
    }
}
