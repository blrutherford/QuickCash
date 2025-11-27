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

/**
 * RecyclerView adapter backing the My Applications list for employees.
 *
 * <p>Renders each JobApplication row with job title, employer name
 * and a coloured status text, and forwards row clicks to
 * ApplicationDetailActivity.</p>
 */
public class MyApplicationsAdapter extends RecyclerView.Adapter<MyApplicationsAdapter.ViewHolder> {

    private final Context context;
    private final List<JobApplication> applications;

    public MyApplicationsAdapter(Context context, List<JobApplication> applications) {
        this.context = context;
        this.applications = applications;
    }

    /**
     * Creates a new ViewHolder for an application row.
     *
     * @param parent   parent view group
     * @param viewType unused view type (single row layout)
     * @return a new ViewHolder instance
     */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_application, parent, false);
        return new ViewHolder(view);
    }

    /**
     * Binds a JobApplication at the given position to the supplied holder.
     *
     * @param holder   row ViewHolder
     * @param position adapter position to bind
     */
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

//        holder.itemView.setOnClickListener(v -> {
//            Intent intent = new Intent(context, ApplicationDetailActivity.class);
//            intent.putExtra("JOB_TITLE", app.getJobTitle());
//            intent.putExtra("EMPLOYER_NAME", app.getEmployerName());
//            intent.putExtra("STATUS", app.getStatus());
//            intent.putExtra("POSITION", holder.getAdapterPosition());
//            ((Activity) context).startActivityForResult(intent, 1001);
//        });
    }

    /**
     * @return total number of application items in the adapter
     */
    @Override
    public int getItemCount() {
        return applications.size();
    }

    /**
     * Holds references to the views inside a single application row.
     */
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        TextView employer;
        TextView status;

        /**
         * @param itemView inflated row view for this holder
         */
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.textJobTitle);
            employer = itemView.findViewById(R.id.textEmployer);
            status = itemView.findViewById(R.id.textStatus);
        }
    }
}
