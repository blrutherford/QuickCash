package com.dalcs.quickcash.firebase;

import com.dalcs.quickcash.util.Job;

import java.util.List;

public interface JobsCallback {

    void onJobsLoaded(List<Job> jobs);
    void onError(String error);
    void onJobAdded(Job job);
    void onMatched(Job job);
}
