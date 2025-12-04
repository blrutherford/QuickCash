package com.dalcs.quickcash.firebase;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.dalcs.quickcash.util.Job;
import com.dalcs.quickcash.util.UserLocation;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class JobCRUD {

    private final DatabaseReference databaseReference;
    public UserCRUD userCRUD;

    public JobCRUD() {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        databaseReference = database.getReference("jobs");
        userCRUD = new UserCRUD();
    }

    /**
     * Secondary constructor used for Testing notifications
     * @param userCRUD user Firebase logic
     * @param dbRef Firebase database reference
     */
    public JobCRUD(UserCRUD userCRUD, DatabaseReference dbRef){
        this.userCRUD = userCRUD;
        this.databaseReference = dbRef;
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

    /**
     * Listens for a new job to be added to firebase
     * @param callback Interface reference for JobsCallback
     */
    public void listenForNewJob(JobsCallback callback){
        databaseReference.addChildEventListener(new ChildEventListener() {
            /**
             * An override for a Firebase method
             * when a new job is added check if its location matches the users location
             * @param snapshot An immutable snapshot of the data at the new child location
             * @param previousChildName The key name of sibling location ordered before the new child. This
             *     will be null for the first child node of a location.
             */
            @Override
            public void onChildAdded(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                Job newJob = snapshot.getValue(Job.class);
                if(newJob != null){
                    //check if locations match
                    checkJobMatch(newJob, callback);
                }
            }

            @Override
            public void onChildChanged(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                //not needed for this task
            }

            @Override
            public void onChildRemoved(@NonNull DataSnapshot snapshot) {
                //not needed for this task
            }

            @Override
            public void onChildMoved(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                //not needed for this task
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("JobCrud", "Error listening for jobs", error.toException());
            }
        });

    }

    /**
     * Checks if  the location of job matches users location
     * @param job Job to determine location of
     * @param callback JobsCallback interface reference
     */
    public void checkJobMatch(Job job, JobsCallback callback) {
        //get job location
        String jobCity = job.getLocation();
        if(jobCity == null) return;

        //get active user
        String uid = FirebaseAuth.getInstance().getUid();
        if(uid == null) return;

        //get users location
        fetchUserCity(uid, userCity -> {
            if(userCity != null && userCity.equalsIgnoreCase(jobCity)){
                callback.onMatched(job);
            }
        });
    }

    /**
     * gets the location of the current user
     * @param uid user id
     * @param callback JobsCallback interface reference
     */
    public void fetchUserCity(String uid, UserLocation.LocationCallback callback){
        userCRUD.getUserLocation(uid, callback);
    }
}
