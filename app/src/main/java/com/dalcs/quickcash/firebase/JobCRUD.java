package com.dalcs.quickcash.firebase;

import androidx.annotation.NonNull;

import com.dalcs.quickcash.util.Job;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
     * Helper that marks /jobs/{jobId}/closed = true
     * and removes all jobApplications whose ids are in appIds by
     * applying a multi-path update.
     *
     * The heavy lifting (finding the appIds) is intentionally done
     * by the caller (Activity).
     */
    public void CloseJob(@NonNull String jobId,
                                 @NonNull List<String> appIds,
                                 @NonNull OnJobPostListener onSuccess,
                                 @NonNull OnErrorListener onError) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference();

        Map<String, Object> updates = new HashMap<>();
        // mark the job closed
        updates.put("/jobs/" + jobId + "/closed", true);

        // remove the matching applications
        for (String appId : appIds) {
            if (appId != null && !appId.trim().isEmpty()) {
                updates.put("/jobApplications/" + appId, null);
            }
        }

        root.updateChildren(updates)
                .addOnSuccessListener(aVoid -> onSuccess.onJobPosted())
                .addOnFailureListener(onError::onError);
    }
}
