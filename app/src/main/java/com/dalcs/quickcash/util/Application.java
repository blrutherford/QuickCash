package com.dalcs.quickcash.util;

import com.google.firebase.database.Exclude;
import java.io.Serializable;

public class Application implements Serializable {


    public enum ApplicationStatus {
        PENDING,
        ACCEPTED,
        DECLINED,
        COMPLETED,
        PAID
    }
    @Exclude
    private String applicationId;

    private String applicantId;
    private String coverLetter;
    private String jobId;
    private String jobTitle;
    private long appliedAt;
    private ApplicationStatus status = ApplicationStatus.PENDING;

    public Application() {
        // Default constructor required for calls to DataSnapshot.getValue(Application.class)
    }

    // --- Getters ---
    @Exclude
    public String getApplicationId() { return applicationId; }
    public String getApplicantId() { return applicantId; }
    public String getCoverLetter() { return coverLetter; }
    public String getJobId() { return jobId; }
    public String getJobTitle() { return jobTitle; }
    public long getAppliedAt() { return appliedAt; }
    public ApplicationStatus getStatus() { return status; }


    // --- Setters ---
    public void setApplicationId(String applicationId) { this.applicationId = applicationId; }
    public void setApplicantId(String applicantId) { this.applicantId = applicantId; }
    public void setCoverLetter(String coverLetter) { this.coverLetter = coverLetter; }
    public void setJobId(String jobId) { this.jobId = jobId; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
    public void setAppliedAt(long appliedAt) { this.appliedAt = appliedAt; }

    public void setStatus(ApplicationStatus status) { this.status = status; }
}

