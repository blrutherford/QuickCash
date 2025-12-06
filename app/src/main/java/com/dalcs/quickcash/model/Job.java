package com.dalcs.quickcash.model;
import java.io.Serializable;

import com.google.firebase.database.Exclude;

public class Job implements Serializable {
    @Exclude
    private String jobId;
    public String title;
    public String description;
    public String payRate;
    public String location;
    public String category;
    public String employerId;
    public long timestamp;
    private boolean complete;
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
    public String getCategory(){return category;}
    public String getDescription(){return description;}
    public String getEmployerId(){return employerId;}
    public String getLocation(){return location;}
    public String getPayRate(){return payRate;}
    public String getTitle(){return title;}
    public Long getTimestamp(){return timestamp;}
    public boolean getComplete(){return complete;}
    public String getJobId(){return jobId;}

    @Exclude
    public void setTitle(String title){this.title = title;}
    public void setDescription(String description){this.description = description;}
    public void setEmployerId(String employerId){this.employerId = employerId;}
    public void setLocation(String location){this.location = location;}
    public void setCategory(String category){this.category = category;}
    public void setPayRate(String payRate){this.payRate = payRate;}
    public void setTimestamp(long timestamp){this.timestamp = timestamp;}
    public void setJobId(String jobId){this.jobId = jobId;}
    public void setComplete(boolean complete){this.complete = complete;}

    public boolean isPaid() {return paid;}
    public void setPaid(boolean paid) {this.paid = paid;}
}

