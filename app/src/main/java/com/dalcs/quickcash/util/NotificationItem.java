package com.dalcs.quickcash.util;

public class NotificationItem {

    private String title;
    private String body;
    private String jobId;
    private String jobLocation;

    public NotificationItem(String title, String body, String jobId, String jobLocation){
        this.title = title;
        this.body = body;
        this.jobId = jobId;
        this.jobLocation = jobLocation;
    }

    public String getBody() {
        return body;
    }

    public String getTitle() {
        return title;
    }

    public String getJobId() {
        return jobId;
    }

    public String getJobLocation() {
        return jobLocation;
    }
}
