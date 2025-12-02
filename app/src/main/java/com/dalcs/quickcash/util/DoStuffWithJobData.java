package com.dalcs.quickcash.util;

import java.util.ArrayList;
import java.util.List;

public class DoStuffWithJobData {

    public static List<Job> getJobsByMatching(List<Job> jobs, String field, String value) {
        List<Job> result = new ArrayList<>();
        if (jobs == null || value == null || field == null) return result;

        String searchValue = value.trim().toLowerCase();

        for (Job job : jobs) {
            if (job == null) continue;

            switch (field.toLowerCase()) {
                case "location":
                    if (job.getLocation() != null &&
                            job.getLocation().trim().toLowerCase().contains(searchValue)) {
                        result.add(job);
                        System.out.println("Checking job location: '" + job.getLocation() + "'");
                    }
                    break;
                case "category":
                    if (job.getCategory() != null && job.getCategory().trim().toLowerCase().equals(searchValue)) {
                        result.add(job);
                    }
                    break;
                case "employerid":
                    if (job.getEmployerId() != null && job.getEmployerId().trim().toLowerCase().equals(searchValue)) {
                        result.add(job);
                    }
                    break;
            }
        }
        return result;
    }
}
