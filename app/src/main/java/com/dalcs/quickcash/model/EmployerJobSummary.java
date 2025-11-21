package com.dalcs.quickcash.model;

public class EmployerJobSummary {

    private String jobId;
    private String jobTitle;
    private String employerName;
    private int applicationCount;
    private String description;

    public EmployerJobSummary() {
    }

    public EmployerJobSummary(String jobId, String jobTitle, String description) {
        this.jobId = jobId;
        this.jobTitle = jobTitle;
        this.description = description;
    }

    public String getJobId() {
        return jobId;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public String getEmployerName() {
        return employerName;
    }

    public int getApplicationCount() {
        return applicationCount;
    }

    public String getDescription() {
        return description;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public void setEmployerName(String employerName) {
        this.employerName = employerName;
    }

    public void setApplicationCount(int applicationCount) {
        this.applicationCount = applicationCount;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
