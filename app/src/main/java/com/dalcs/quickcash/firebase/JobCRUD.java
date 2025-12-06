package com.dalcs.quickcash.firebase;

import androidx.annotation.NonNull;

import com.dalcs.quickcash.util.Job;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.Query;

import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Map;
import java.util.HashMap;



public class JobCRUD {

    private final DatabaseReference databaseReference;

    public JobCRUD() {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        databaseReference = database.getReference("jobs");
    }

    // Listener interfaces to communicate back to the Activity
    public interface OnJobPostListener {
        void onJobPosted();
    }

    public interface OnErrorListener {
        void onError(Exception e);
    }

    public interface OnJobsLoadedListener {
        void onJobsLoaded(List<Job> jobs);
    }

    public interface OnJobDeletedListener {
        void onJobDeleted();
    }

    public interface OnJobUpdatedListener {
        void onJobUpdated();
    }


    /**
     * Listener for when jobs are read
     */
    public interface OnJobsReadListener {
        void onJobsLoaded(List<Job> jobs);
        void onNoJobsFound();
    }

    /**
     * Listener for when categories are read
     */
    public interface OnCategoriesReadListener {
        void onCategoriesLoaded(HashSet<String> uniqueCategories);
    }

    /**
     * Pushes a new Job object to the Firebase Realtime Database.
     *
     * @param job           The Job object to be posted.
     * @param postListener  A listener to be called on successful posting.
     * @param errorListener A listener to be called if an error occurs.
     */
    public void postJob(@NonNull Job job,
                        @NonNull OnJobPostListener postListener,
                        @NonNull OnErrorListener errorListener) {

        // Use push() to create a unique ID for the new job
        DatabaseReference newJobRef = databaseReference.push();
        String jobId = newJobRef.getKey();

        job.setJobId(jobId);

        newJobRef.setValue(job)
                .addOnSuccessListener(aVoid -> postListener.onJobPosted())
                .addOnFailureListener(errorListener::onError);
    }

    /**
     * Marks a job as complete in the Realtime Database.
     *
     * @param jobId     the id of the job node in "jobs"
     * @param onSuccess called when setValue succeeds
     * @param onError   called when setValue fails
     */
    public void closeJob(@NonNull String jobId,
                         @NonNull OnJobUpdatedListener onSuccess,
                         @NonNull OnErrorListener onError) {
        DatabaseReference jobRef = databaseReference.child(jobId);

        Map<String, Object> updates = new HashMap<>();
        updates.put("complete", true);

        jobRef.updateChildren(updates)
                .addOnSuccessListener(aVoid -> onSuccess.onJobUpdated())
                .addOnFailureListener(onError::onError);
    }


    public void getJobsByPosterId(String employerId, @NonNull OnJobsLoadedListener loadedListener, @NonNull OnErrorListener errorListener) {
        Query query = databaseReference.orderByChild("employerId").equalTo(employerId);

        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                List<Job> jobs = new ArrayList<>();
                // Loop through all the results of the query
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Job job = snapshot.getValue(Job.class);
                    if (job != null && !job.getComplete()) {
                        job.setJobId(snapshot.getKey());
                        jobs.add(job);
                    }
                }
                // Pass the complete list to the listener
                loadedListener.onJobsLoaded(jobs);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Pass the error to the listener
                errorListener.onError(databaseError.toException());
            }
        });
    }
    /**
     * Retrieves all jobs from the Firebase database, capturing the unique key for each.
     *
     * @param loadedListener A listener to be called on successful data retrieval.
     * @param errorListener  A listener to be called if an error occurs.
     */
    public void getAllJobs(@NonNull OnJobsLoadedListener loadedListener, @NonNull OnErrorListener errorListener) {
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                List<Job> jobs = new ArrayList<>();
                if (dataSnapshot.exists()) {
                    // Loop through all the results of the query
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        Job job = snapshot.getValue(Job.class);
                        if (job != null && !job.getComplete()) {
                            String key = snapshot.getKey();
                            job.setJobId(key);
                            jobs.add(job);
                        }
                    }
                }
                loadedListener.onJobsLoaded(jobs);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                errorListener.onError(databaseError.toException());
            }
        });
    }

    public void deleteJob(String jobId, @NonNull OnJobDeletedListener deletedListener, @NonNull OnErrorListener errorListener) {
        databaseReference.child(jobId).removeValue()
                .addOnSuccessListener(aVoid -> deletedListener.onJobDeleted())
                .addOnFailureListener(errorListener::onError);
    }

    public void updateJob(@NonNull Job job, @NonNull OnJobUpdatedListener updatedListener, @NonNull OnErrorListener errorListener) {
        if (job.getJobId() == null || job.getJobId().isEmpty()) {
            errorListener.onError(new IllegalArgumentException("Job ID is required to update a job."));
            return;
        }

        databaseReference.child(job.getJobId()).setValue(job)
                .addOnSuccessListener(aVoid -> updatedListener.onJobUpdated())
                .addOnFailureListener(errorListener::onError);
    }

    public interface OnPaidJobsLoadedListener {
        void onPaidJobsLoaded(List<Job> paidJobs);
    }

    public void getPaidJobsByEmployerID(@NonNull String employerID,
                                        @NonNull OnPaidJobsLoadedListener loadedListener,
                                        @NonNull OnErrorListener errorListener) {
        Query query = databaseReference.orderByChild("employerId").equalTo(employerID);

        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                List<Job> paidJobs = new ArrayList<>();

                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Job job = snapshot.getValue(Job.class);
                    if (job != null) {
                        job.setJobId(snapshot.getKey());

                        if (job.isPaid()) {
                            paidJobs.add(job);
                        }
                    }
                }
                loadedListener.onPaidJobsLoaded(paidJobs);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                errorListener.onError(databaseError.toException());
            }
        });
    }
}
