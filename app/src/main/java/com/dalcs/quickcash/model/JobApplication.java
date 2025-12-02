package com.dalcs.quickcash.model;
/**
 * Simple data model representing a job application from an employee
 * to a specific job posting.
 *
 * <p>Used on both the employee side (My Applications) and the employer
 * side (Employer Applications) to show the current application status.</p>
 */
public class JobApplication {
    private String jobTitle;
    private String employerName;
    private String status;

    // NEW: Realtime Database id for this application (node key under /jobApplications).
    private String applicationId;

    /**
     * Empty constructor required for Firebase deserialization.
     */
    public JobApplication() {}

    /**
     * Convenience constructor used in the app when building a JobApplication
     * object from Realtime Database / Firestore data.
     *
     * @param jobTitle      title of the job the employee applied to
     * @param employerName  employer who owns the job
     * @param status        current status (APPLIED, ACCEPTED, COMPLETED)
     */
    public JobApplication(String jobTitle, String employerName, String status) {
        this.jobTitle = jobTitle;
        this.employerName = employerName;
        this.status = status;
    }

    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

    public String getEmployerName() { return employerName; }
    public void setEmployerName(String employerName) { this.employerName = employerName; }

    /**
     * @return the current status (APPLIED, ACCEPTED, COMPLETED, etc.)
     */
    public String getStatus() { return status; }

    /**
     * Updates the current status of the application.
     * @param status new status value
     */
    public void setStatus(String status) { this.status = status; }

    // NEW: keep track of the Realtime DB key for this application,
    // so that employer can update/delete the correct node.
    public String getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(String applicationId) {
        this.applicationId = applicationId;
    }
}
