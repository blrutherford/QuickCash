package com.dalcs.quickcash.firebase;

import androidx.annotation.NonNull;

import com.dalcs.quickcash.model.Application;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ApplicationCRUD {

    private final DatabaseReference applicationsRef;

    public ApplicationCRUD() {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        applicationsRef = database.getReference("jobApplications");
    }

    public interface OnApplicationSubmitListener {
        void onApplicationSubmitted();
    }

    public interface OnErrorListener {
        void onError(Exception e);
    }

    public interface OnApplicationsLoadedListener {
        void onApplicationsLoaded(List<Application> applications);
    }

    public interface OnStatusUpdateListener {
        void onStatusUpdated();
    }



    public void submitApplication(@NonNull String jobId,
                                  @NonNull String jobTitle,
                                  @NonNull String coverLetter,
                                  @NonNull OnApplicationSubmitListener submitListener,
                                  @NonNull OnErrorListener errorListener) {

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            errorListener.onError(new Exception("User is not authenticated."));
            return;
        }
        String applicantId = currentUser.getUid();
        DatabaseReference newApplicationRef = applicationsRef.push();

        Map<String, Object> applicationData = new HashMap<>();
        applicationData.put("applicantId", applicantId);
        applicationData.put("coverLetter", coverLetter);
        applicationData.put("jobTitle", jobTitle);
        applicationData.put("jobId", jobId);
        applicationData.put("appliedAt", System.currentTimeMillis());
        applicationData.put("status", Application.ApplicationStatus.PENDING);


        newApplicationRef.setValue(applicationData)
                .addOnSuccessListener(unused -> submitListener.onApplicationSubmitted())
                .addOnFailureListener(errorListener::onError);
    }

    /**
     * Retrieves all applications from the database that match a specific job ID.
     *
     * @param jobId The ID of the job to find applications for.
     * @param loadedListener A listener to be called on successful retrieval.
     * @param errorListener A listener to be called if an error occurs.
     */
    public void getApplicationsByJobId(@NonNull String jobId,
                                       @NonNull OnApplicationsLoadedListener loadedListener,
                                       @NonNull OnErrorListener errorListener) {

        Query query = applicationsRef.orderByChild("jobId").equalTo(jobId);

        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                List<Application> applications = new ArrayList<>();
                if (dataSnapshot.exists()) {
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        Application application = snapshot.getValue(Application.class);

                        if (application != null && application.getStatus() != Application.ApplicationStatus.DECLINED) {
                            application.setApplicationId(snapshot.getKey());
                            applications.add(application);
                        }
                    }
                }
                loadedListener.onApplicationsLoaded(applications);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                errorListener.onError(databaseError.toException());
            }
        });
    }

    /**
     * Updates the status of a specific application in the database.
     * @param applicationId The unique ID of the application to update.
     * @param newStatus The new status (ACCEPTED or DECLINED).
     * @param updateListener A listener to be called on successful update.
     * @param errorListener A listener to be called if an error occurs.
     */
    public void updateApplicationStatus(@NonNull String applicationId,
                                        @NonNull Application.ApplicationStatus newStatus,
                                        @NonNull OnStatusUpdateListener updateListener,
                                        @NonNull OnErrorListener errorListener) {
        if (applicationId == null || applicationId.isEmpty()) {
            errorListener.onError(new Exception("Application ID is invalid."));
            return;
        }

        applicationsRef.child(applicationId).child("status").setValue(newStatus)
                .addOnSuccessListener(aVoid -> updateListener.onStatusUpdated())
                .addOnFailureListener(errorListener::onError);
    }
}

