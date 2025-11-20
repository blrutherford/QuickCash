package com.dalcs.quickcash.model;

public class EmployerJobSummary {

    private String jobTitle;
    private String employerName;
    private int applicationCount;

    public EmployerJobSummary(String jobTitle, String employerName, int applicationCount) {
        this.jobTitle = jobTitle;
        this.employerName = employerName;
        this.applicationCount = applicationCount;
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
}
