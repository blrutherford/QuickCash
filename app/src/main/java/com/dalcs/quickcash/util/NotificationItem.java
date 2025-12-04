package com.dalcs.quickcash.util;

public class NotificationItem {

    private String title;
    private String body;
    private int jobId;
    private String jobLocation;

    public NotificationItem(String title, String body, String jobLocation){
        this.title = title;
        this.body = body;
        this.jobLocation = jobLocation;
    }

    public String getBody() {
        return body;
    }

    public String getTitle() {
        return title;
    }

    public String getJobLocation() {
        return jobLocation;
    }
}
