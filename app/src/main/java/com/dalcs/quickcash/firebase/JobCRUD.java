package com.dalcs.quickcash.firebase;

import androidx.annotation.NonNull;

import com.dalcs.quickcash.util.Job;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.Query;

import java.util.ArrayList;
import java.util.List;

import java.util.ArrayList;
import java.util.HashSet;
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

        newJobRef.setValue(job)
                .addOnSuccessListener(aVoid -> postListener.onJobPosted())
                .addOnFailureListener(errorListener::onError);
    }

    public void getAllJobs(@NonNull OnJobsReadListener readListener, @NonNull OnErrorListener errorListener) {
        //find the firebase jobs branch
        //return cause of failure
        databaseReference.get().addOnSuccessListener(
                snapshot -> {

                    if (snapshot.exists() && snapshot.getChildrenCount() > 0) {

                        //get jobs
                        List<Job> jobsFetched = new ArrayList<>();
                        for (DataSnapshot jobname : snapshot.getChildren()) {
                            Job j = jobname.getValue(Job.class);
                            if (j != null) {
                                jobsFetched.add(j);
                            }
                        }

                        //return jobs
                        readListener.onJobsLoaded(jobsFetched);
                    } else {
                        readListener.onNoJobsFound();
                    }

                }).addOnFailureListener(errorListener::onError);
    }

    /**
     * Get unique categories by going through jobs
     *
     * @param readListener
     */
    public void getUniqueJobCategories(@NonNull OnCategoriesReadListener readListener, @NonNull OnErrorListener errorListener) {
        //store categories
        HashSet<String> hash_id = new HashSet<>();

        //return cause of failure
        databaseReference.get().addOnSuccessListener(
                snapshot -> {

                    //checking jobs database exists
                    if (snapshot.exists()) {

                        //iterate through every job
                        for (DataSnapshot jobSnapshot : snapshot.getChildren()) {

                            String category = jobSnapshot.child("category").getValue(String.class);
                            // take content of job branch "category"
                            if (category != null && !category.isEmpty()) {
                                hash_id.add(category);
                            }
                            //if not empty and null, return it.
                        }

                        //return jobs
                        readListener.onCategoriesLoaded(hash_id);
                    }

                }).addOnFailureListener(errorListener::onError);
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
