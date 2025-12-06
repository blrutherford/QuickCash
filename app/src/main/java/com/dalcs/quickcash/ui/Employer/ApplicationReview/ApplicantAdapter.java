package com.dalcs.quickcash.ui.Employer.ApplicationReview;

import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.dalcs.quickcash.R;
import com.dalcs.quickcash.model.Application;
import com.dalcs.quickcash.model.User;
import java.util.List;
import java.util.Map;


/**
 * RecyclerView adapter for displaying a list of job applicants.
 * Each item shows applicant information and allows employers to accept or decline applications.
 * Supports expandable/collapsible details view for each applicant.
 */
public class ApplicantAdapter extends RecyclerView.Adapter<ApplicantAdapter.ApplicantViewHolder> {

    // List of job applications to display
    private final List<Application> applications;
    // Map of user IDs to User objects for quick lookup of applicant details
    private final Map<String, User> userMap;
    // Listener for handling applicant action events (accept/decline)
    private final OnApplicantActionListener actionListener;

    /**
     * Interface for handling applicant action events.
     * Implemented by the activity to handle status updates when employers accept or decline applications.
     */
    public interface OnApplicantActionListener {
        /**
         * Called when an employer updates the status of an application.
         *
         * @param application The application being updated
         * @param newStatus The new status to apply (ACCEPTED, DECLINED, etc.)
         */
        void onStatusUpdate(Application application, Application.ApplicationStatus newStatus);
        void onPayEmployee(Application application);
    }

    /**
     * Constructor for ApplicantAdapter.
     *
     * @param applications List of Application objects to display
     * @param userMap Map of user IDs to User objects for applicant details
     * @param listener Listener for handling applicant action events
     */
    public ApplicantAdapter(List<Application> applications, Map<String, User> userMap, OnApplicantActionListener listener) {
        this.applications = applications;
        this.userMap = userMap;
        this.actionListener = listener;
    }

    /**
     * Creates a new ViewHolder when needed.
     *
     * @param parent The ViewGroup into which the new View will be added
     * @param viewType The view type of the new View
     * @return A new ApplicantViewHolder that holds a View
     */
    @NonNull
    @Override
    public ApplicantViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_applicant, parent, false);
        return new ApplicantViewHolder(view);
    }

    /**
     * Binds the data to the ViewHolder at the specified position.
     *
     * @param holder The ViewHolder to bind data to
     * @param position The position of the item in the list
     */
    @Override
    public void onBindViewHolder(@NonNull ApplicantViewHolder holder, int position) {
        Application application = applications.get(position);
        // Look up the user details for this applicant
        User user = userMap.get(application.getApplicantId());

        // Only bind if user data is available
        if (user != null) {
            holder.bind(application, user, actionListener);
        }
    }

    /**
     * Returns the total number of items in the data set.
     *
     * @return The number of applications
     */
    @Override
    public int getItemCount() {
        return applications.size();
    }


    /**
     * ViewHolder class that holds references to the views for each applicant item.
     * Manages the expandable/collapsible details view and action buttons.
     */
    static class ApplicantViewHolder extends RecyclerView.ViewHolder {
        // Layout containers for organizing the UI
        LinearLayout headerLayout, detailsLayout, buttonLayout;
        // Text views for displaying applicant information
        TextView applicantName, acceptedStatus, applicantDetails;
        // Action buttons for accepting or declining applications
        Button acceptButton, declineButton, payButton;
        // Arrow icon that rotates when expanding/collapsing details
        ImageView arrowIcon; // Add reference for the arrow icon

        /**
         * Constructor that initializes all view references from the layout.
         *
         * @param itemView The root view of the item layout
         */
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
            arrowIcon = itemView.findViewById(R.id.arrowIcon);
            payButton = itemView.findViewById(R.id.payButton);
        }

        /**
         * Binds the application and user data to the views.
         * Configures the UI based on the application status and sets up click listeners.
         *
         * @param application The Application object containing application details
         * @param user The User object containing applicant information
         * @param listener The listener for handling action events
         */
        public void bind(Application application, User user, OnApplicantActionListener listener) {
            applicantName.setText(user.getFirstName() + " " + user.getLastName());
            String detailsText = "Email: " + user.getEmail() + "\n\n" +
                    "Cover Letter:\n" + application.getCoverLetter();
            applicantDetails.setText(detailsText);

            // Initially hide status and buttons, will be shown based on application status
            acceptedStatus.setVisibility(View.GONE);
            buttonLayout.setVisibility(View.GONE);

            acceptedStatus.setTypeface(null, Typeface.ITALIC);
            acceptedStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.status_accepted));

            // Configure UI based on application status
            switch (application.getStatus()) {
                case PENDING:
                    buttonLayout.setVisibility(View.VISIBLE);
                    break;
                case ACCEPTED:
                    acceptedStatus.setText("Accepted");
                    acceptedStatus.setVisibility(View.VISIBLE);
                    break;
                case COMPLETED:
                    acceptedStatus.setText("Completed");
                    acceptedStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), android.R.color.black));
                    acceptedStatus.setTypeface(null, Typeface.BOLD);
                    acceptedStatus.setVisibility(View.VISIBLE);
                    payButton.setVisibility(View.VISIBLE);
                    break;
                case DECLINED:
                    break;
            }


            // Set up accept button click listener
            acceptButton.setOnClickListener(v -> listener.onStatusUpdate(application, Application.ApplicationStatus.ACCEPTED));

            // Set up decline button click listener
            declineButton.setOnClickListener(v -> listener.onStatusUpdate(application, Application.ApplicationStatus.DECLINED));

            // Set up pay button click listener
            payButton.setOnClickListener(v -> listener.onPayEmployee(application));

            // Set up expandable/collapsible details view
            headerLayout.setOnClickListener(v -> {
                boolean isVisible = detailsLayout.getVisibility() == View.VISIBLE;
                detailsLayout.setVisibility(isVisible ? View.GONE : View.VISIBLE);
                arrowIcon.animate().rotation(isVisible ? 0 : 180).start();
            });
        }
    }
}
