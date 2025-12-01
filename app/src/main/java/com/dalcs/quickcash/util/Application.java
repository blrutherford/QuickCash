package com.dalcs.quickcash.util;

import com.google.firebase.database.Exclude;
import java.io.Serializable;

public class Application implements Serializable {

    @Exclude
    private String applicationId;

    private String applicantId;
    private String coverLetter;
    private String jobId;
    private String jobTitle;
    private long appliedAt;

    public Application() {

    }

    // --- Getters ---
    @Exclude
    public String getApplicationId() { return applicationId; }
    public String getApplicantId() { return applicantId; }
    public String getCoverLetter() { return coverLetter; }
    public String getJobId() { return jobId; }
    public String getJobTitle() { return jobTitle; }
    public long getAppliedAt() { return appliedAt; }


    // --- Setters ---
    public void setApplicationId(String applicationId) { this.applicationId = applicationId; }
    public void setApplicantId(String applicantId) { this.applicantId = applicantId; }
    public void setCoverLetter(String coverLetter) { this.coverLetter = coverLetter; }
    public void setJobId(String jobId) { this.jobId = jobId; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
    public void setAppliedAt(long appliedAt) { this.appliedAt = appliedAt; }
}

