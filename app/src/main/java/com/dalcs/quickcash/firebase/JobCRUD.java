package com.dalcs.quickcash.firebase;

import androidx.annotation.NonNull;

import com.dalcs.quickcash.util.Job;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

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

    public DatabaseReference getJobsRef(){
        return FirebaseDatabase.getInstance().getReference("jobs");
    }

    public interface OnErrorListener {
        void onError(Exception e);
    }

    /**
     * Pushes a new Job object to the Firebase Realtime Database.
     *
     * @param job          The Job object to be posted.
     * @param postListener A listener to be called on successful posting.
     * @param errorListener A listener to be called if an error occurs.
     */
    public void postJob(@NonNull Job job, @NonNull OnJobPostListener postListener, @NonNull OnErrorListener errorListener) {
        // Use push() to create a unique ID for the new job
        DatabaseReference newJobRef = databaseReference.push();

        newJobRef.setValue(job)
                .addOnSuccessListener(aVoid -> postListener.onJobPosted())
                .addOnFailureListener(errorListener::onError);
    }

    public void getJobsByLocation(String location, JobsCallback callback){

    }
}
