package com.dalcs.quickcash.firebase;

import com.dalcs.quickcash.util.Job;

import java.util.List;

public interface JobsCallback {
    void onMatched(Job job);
}
