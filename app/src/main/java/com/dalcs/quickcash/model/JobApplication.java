package com.dalcs.quickcash.model;

public class JobApplication {
    private String jobTitle;
    private String employerName;
    private String status;

    // 🔥 Firestore requires this
    public JobApplication() {}

    public JobApplication(String jobTitle, String employerName, String status) {
        this.jobTitle = jobTitle;
        this.employerName = employerName;
        this.status = status;
    }

    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

    public String getEmployerName() { return employerName; }
    public void setEmployerName(String employerName) { this.employerName = employerName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
