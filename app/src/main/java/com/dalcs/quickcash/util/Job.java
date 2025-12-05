package com.dalcs.quickcash.util;

public class Job {
    public String title;
    public String description;
    public String payRate;
    public String location;
    public String category;
    public String employerId;
    private long timestamp;
    private String jobId; // Added field for the job ID

    private boolean complete;

    public boolean isComplete() {
        return complete;
    }

    private boolean paid;
    public Job() {
        // Default constructor required for calls to DataSnapshot.getValue(Job.class)
    }

    public Job(String title, String description, String payRate, String location, String category, String employerId, long timestamp) {
        this.title = title;
        this.description = description;
        this.payRate = payRate;
        this.location = location;
        this.category = category;
        this.employerId = employerId;
        this.timestamp = timestamp;
        this.complete = false;
        this.paid = false;
    }

    // Getter and setter for jobId
    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public String getEmployerId() {
        return employerId;
    }

    public String getLocation() {
        return location;
    }

    public String getPayRate() {
        return payRate;
    }
    public String getTitle(){
        return title;
    }
    public Long getTimestamp(){
        return timestamp;
    }
    public boolean getComplete(){
        return complete;
    }
    public void setTitle(String title){
        this.title = title;
    }
    public void setDescription(String description){
        this.description = description;
    }
    public void setEmployerId(String employerId){
        this.employerId = employerId;
    }
    public void setLocation(String location){
        this.location = location;
    }
    public void setCategory(String category){
        this.category = category;
    }
    public void setPayRate(String payRate){
        this.payRate = payRate;
    }
    public void setTimestamp(long timestamp){
        this.timestamp = timestamp;
    }
    public void setComplete(boolean complete){
        this.complete = complete;
    }

    public boolean isPaid() {
        return paid;
    }

    public void setPaid(boolean paid) {
        this.paid = paid;
    }
}
