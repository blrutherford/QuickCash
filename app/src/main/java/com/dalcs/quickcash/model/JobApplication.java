package com.dalcs.quickcash.model;

// Data holder for application row on the screen.
public class JobApplication {

    private String jobTitle;
    private String employerName;
    private String status; // Keep status as a string for firebase

    public JobApplication(String jobTitle, String employerName, String status) {
        this.jobTitle = jobTitle;
        this.employerName = employerName;
        this.status = status;
    }

    public String getJobTitle() { return jobTitle; }
    public String getEmployerName() { return employerName; }
    public String getStatus() { return status; }

    public void setStatus(String status) {
        this.status = status;
    }
}
