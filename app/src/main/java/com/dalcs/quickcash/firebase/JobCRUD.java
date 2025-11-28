package com.dalcs.quickcash.firebase;

import androidx.annotation.NonNull;

import com.dalcs.quickcash.util.Job;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class JobCRUD {

    private final DatabaseReference databaseReference;
    private final DatabaseReference applicationsRef;

    public JobCRUD() {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        databaseReference = database.getReference("jobs");
        applicationsRef = database.getReference("jobApplications");
    }

    // Listener interfaces to communicate back to the Activity
    public interface OnJobPostListener {
        void onJobPosted();
    }

    public interface OnErrorListener {
        void onError(Exception e);
    }

    public interface OnApplicationSubmitListener {
        void onApplicationSubmitted();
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

        DatabaseReference newJobRef = databaseReference.push();

        newJobRef.setValue(job)
                .addOnSuccessListener(aVoid -> postListener.onJobPosted())
                .addOnFailureListener(errorListener::onError);
    }

    public void submitApplication(@NonNull String jobTitle,
                                  @NonNull String coverLetter,
                                  @NonNull OnApplicationSubmitListener submitListener,
                                  @NonNull OnErrorListener errorListener) {

        String formattedDate = new SimpleDateFormat(
                "MMM dd, yyyy 'at' h:mm a",
                Locale.getDefault()
        ).format(new Date());

        Map<String, Object> data = new HashMap<>();
        data.put("coverLetter", coverLetter);
        data.put("jobTitle", jobTitle);
        data.put("appliedAt", formattedDate);

        applicationsRef.push()
                .setValue(data)
                .addOnSuccessListener(aVoid -> submitListener.onApplicationSubmitted())
                .addOnFailureListener(errorListener::onError);
    }
}
