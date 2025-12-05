package com.dalcs.quickcash.firebase;

import androidx.annotation.NonNull;

import com.dalcs.quickcash.model.Job;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.Query;

import java.util.ArrayList;
import java.util.List;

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

        newJobRef.setValue(job)
                .addOnSuccessListener(aVoid -> postListener.onJobPosted())
                .addOnFailureListener(errorListener::onError);
    }

    /**
     * Marks a job as closed in Realtime Database.
     *
     * @param jobId     the id of the job node in "jobs"
     * @param onSuccess called when setValue succeeds
     * @param onError   called when setValue fails
     */
    public void closeJob(@NonNull String jobId,
                         @NonNull OnJobPostListener onSuccess,
                         @NonNull OnErrorListener onError) {
        DatabaseReference jobRef = FirebaseDatabase.getInstance()
                .getReference("jobs")
                .child(jobId)
                .child("closed");

        jobRef.setValue(true)
                .addOnSuccessListener(aVoid -> onSuccess.onJobPosted())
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
                    if (job != null) {
                        String key = snapshot.getKey();
                        job.setJobId(key);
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
                        if (job != null) {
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
}
