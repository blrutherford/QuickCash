package com.dalcs.quickcash.firebase;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.dalcs.quickcash.ui.NotificationsActivity;
import com.dalcs.quickcash.util.AccessTokenListener;
import com.dalcs.quickcash.util.Job;
import com.dalcs.quickcash.util.UserLocation;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class JobCRUD {

    private final DatabaseReference databaseReference;
    private NotificationsActivity notifs;
    private UserCRUD userCRUD;

    public JobCRUD() {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        databaseReference = database.getReference("jobs");
        userCRUD = new UserCRUD();
    }

    public JobCRUD(NotificationsActivity activity, DatabaseReference reference, UserCRUD userCRUD){
        this.databaseReference = reference;
        this.notifs = activity;
        this.userCRUD = userCRUD;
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
                .addOnSuccessListener(aVoid -> {
                    checkAndSendNotification(job);
                    postListener.onJobPosted();
                })
                .addOnFailureListener(errorListener::onError);
    }

    public void listenForNewJob(JobsCallback callback){
        databaseReference.addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                Job newJob = snapshot.getValue(Job.class);
                if(newJob != null){
                    checkAndSendNotification(newJob);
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

    public void checkAndSendNotification(Job job) {
        String jobCity = job.getLocation();
        if(jobCity == null) return;

        String uid = FirebaseAuth.getInstance().getUid();
        if(uid == null) return;

        fetchUserCity(uid, userCity -> {
            if(userCity != null && userCity.equalsIgnoreCase(jobCity)){
                sendLocationMatchedNotification();
            }
        });
    }

    public void fetchUserCity(String uid, UserLocation.LocationCallback callback){
        userCRUD.getUserLocation(uid, callback);
    }

     public void sendLocationMatchedNotification(){
        NotificationsActivity helper = notifs;

        helper.getAccessToken(helper, new AccessTokenListener() {
            @Override
            public void onAccessTokenReceived(String token) {
                helper.sendNotification(token);
            }

            @Override
            public void onAccessTokenError(Exception exception) {
                Log.e("Notifications", "Error rettreiving token", exception);
            }
        });
    }
}
