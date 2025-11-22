package com.dalcs.quickcash.model;

/**
 * Lightweight summary model for a job posting shown in the
 * "My Posted Jobs" list for employers.
 *
 * <p>Contains the job id, title, optional employer name and description,
 * and an application count used in MyPostedJobsAdapter.</p>
 */
public class EmployerJobSummary {

    private String jobId;
    private String jobTitle;
    private String employerName;
    private int applicationCount;
    private String description;

    /**
     * Empty constructor required so Firebase can deserialize this class.
     */
    public EmployerJobSummary() {
    }

    /**
     * Creates a job summary for display in My Posted Jobs.
     *
     * @param jobId       unique key of the job in Realtime Database
     * @param jobTitle    title of the job
     * @param description short description or details of the job
     */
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
