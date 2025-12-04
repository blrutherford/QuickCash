package com.dalcs.quickcash.ui.Application;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.dalcs.quickcash.R;
import com.dalcs.quickcash.util.Application;
import com.dalcs.quickcash.util.User;
import java.util.List;
import java.util.Map;


public class ApplicantAdapter extends RecyclerView.Adapter<ApplicantAdapter.ApplicantViewHolder> {

    private final List<Application> applications;
    private final Map<String, User> userMap;
    private final OnApplicantActionListener actionListener;


    public interface OnApplicantActionListener {
        void onStatusUpdate(Application application, Application.ApplicationStatus newStatus);
    }

    public ApplicantAdapter(List<Application> applications, Map<String, User> userMap, OnApplicantActionListener listener) {
        this.applications = applications;
        this.userMap = userMap;
        this.actionListener = listener;
    }

    @NonNull
    @Override
    public ApplicantViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_applicant, parent, false);
        return new ApplicantViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ApplicantViewHolder holder, int position) {
        Application application = applications.get(position);
        User user = userMap.get(application.getApplicantId());

        if (user != null) {
            holder.bind(application, user, actionListener);
        }
    }

    @Override
    public int getItemCount() {
        return applications.size();
    }


    static class ApplicantViewHolder extends RecyclerView.ViewHolder {
        LinearLayout headerLayout, detailsLayout, buttonLayout;
        TextView applicantName, acceptedStatus, applicantDetails;
        Button acceptButton, declineButton;
        ImageView arrowIcon; // Add reference for the arrow icon

        public ApplicantViewHolder(@NonNull View itemView) {
            super(itemView);
            headerLayout = itemView.findViewById(R.id.headerLayout);
            detailsLayout = itemView.findViewById(R.id.detailsLayout);
            buttonLayout = itemView.findViewById(R.id.buttonLayout);
            applicantName = itemView.findViewById(R.id.applicantName);
            acceptedStatus = itemView.findViewById(R.id.acceptedStatus);
            applicantDetails = itemView.findViewById(R.id.applicantDetails);
            acceptButton = itemView.findViewById(R.id.acceptButton);
            declineButton = itemView.findViewById(R.id.declineButton);
            arrowIcon = itemView.findViewById(R.id.arrowIcon); // Find the arrow icon
        }

        public void bind(Application application, User user, OnApplicantActionListener listener) {
            applicantName.setText(user.getFirstName() + " " + user.getLastName());
            String detailsText = "Email: " + user.getEmail() + "\n\n" +
                    "Cover Letter:\n" + application.getCoverLetter();
            applicantDetails.setText(detailsText);

            if (application.getStatus() == Application.ApplicationStatus.ACCEPTED) {
                acceptedStatus.setVisibility(View.VISIBLE);
                buttonLayout.setVisibility(View.GONE);
                arrowIcon.setVisibility(View.VISIBLE); // Hide arrow if accepted, nothing to expand
            } else if (application.getStatus() == Application.ApplicationStatus.PENDING) {
                acceptedStatus.setVisibility(View.GONE);
                buttonLayout.setVisibility(View.VISIBLE);
                arrowIcon.setVisibility(View.VISIBLE); // Show arrow for pending
            }

            acceptButton.setOnClickListener(v -> {
                listener.onStatusUpdate(application, Application.ApplicationStatus.ACCEPTED);
            });

            declineButton.setOnClickListener(v -> {
                listener.onStatusUpdate(application, Application.ApplicationStatus.DECLINED);
            });

            headerLayout.setOnClickListener(v -> {
                boolean isVisible = detailsLayout.getVisibility() == View.VISIBLE;
                detailsLayout.setVisibility(isVisible ? View.GONE : View.VISIBLE);
                // Animate the arrow rotation
                arrowIcon.animate().rotation(isVisible ? 0 : 180).start();
            });
        }
    }
}
