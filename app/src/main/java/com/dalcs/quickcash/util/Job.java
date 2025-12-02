package com.dalcs.quickcash.util;

public class Job {
    public String title;
    public String description;
    public String payRate;
    public String location;
    public String category;
    public String employerId;
    public long timestamp;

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
    }

    public Object getJobID() {
        return null;
    }
}

