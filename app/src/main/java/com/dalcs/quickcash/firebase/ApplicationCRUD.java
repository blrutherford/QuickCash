package com.dalcs.quickcash.firebase;

import androidx.annotation.NonNull;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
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

    public void submitApplication(@NonNull String jobTitle,
                                  @NonNull String coverLetter,
                                  @NonNull OnApplicationSubmitListener submitListener,
                                  @NonNull OnErrorListener errorListener) {

        String formattedDate = new SimpleDateFormat(
                "MMM dd, yyyy 'at' h:mm a", Locale.getDefault()
        ).format(new Date());

        Map<String, Object> data = new HashMap<>();
        data.put("coverLetter", coverLetter);
        data.put("jobTitle", jobTitle);
        data.put("appliedAt", formattedDate);

        applicationsRef.push()
                .setValue(data)
                .addOnSuccessListener(unused -> submitListener.onApplicationSubmitted())
                .addOnFailureListener(errorListener::onError);
    }
}
