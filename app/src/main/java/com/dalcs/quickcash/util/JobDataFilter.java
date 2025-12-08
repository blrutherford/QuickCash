package com.dalcs.quickcash.util;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Utility class for filtering and searching lists of Job objects based on various criteria.
 */
public class JobDataFilter {

    /**
     * Filters list of jobs based on an exact match within the specified database field.
     * @param jobs The list of Jobs to be filtered.
     * @param field The database field for filtering.
     * @param value The value to search for within the specified field.
     * @return A new list containing only the Jobs that match the criteria.
     */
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

    /**
     * Extracts, returns list of distinct job categories from the provided list
     * @param jobs The list of Jobs to extract categories from.
     * @return A list of unique categories
     */
    public static List<String> getUniqueCategories(List<Job> jobs) {
        Set<String> uniqueCategories = new HashSet<>();

        if (jobs == null) return new ArrayList<>();

        for (Job job : jobs) {
            if (job != null && job.getCategory() != null) {
                String category = job.getCategory().trim();
                if (!category.isEmpty()) {
                    uniqueCategories.add(category);
                }
            }
        }

        return new ArrayList<>(uniqueCategories);
    }

    /**
     * Filters jobs based on an exact match of the provided category name.
     * @param jobs The list of Jobs to be filtered.
     * @param selectedCategory (case-insensitive) category to filter by
     * @return A subset of objects that match the category.
     */
    public static List<Job> filterJobsByCategory(List<Job> jobs, String selectedCategory) {
        List<Job> filtered = new ArrayList<>();
        if (jobs == null || selectedCategory == null || selectedCategory.equalsIgnoreCase("Category")) {
            filtered.addAll(jobs);
            return filtered;
        }
        String categoryLower = selectedCategory.trim().toLowerCase();
        for (Job job : jobs) {
            if (job != null && job.category != null && job.category.trim().toLowerCase().equals(categoryLower)) {
                filtered.add(job);
            }
        }
        return filtered;
    }

    /**
     * Filters jobs that match the keyword in the title, employer ID, or category.
     * @param jobs The list of Jobs to search through.
     * @param keyword The keyword  used for the search (partial, case-insensitive matching).
     * @return The subset of jobs containing the keyword in one of its fields.
     */
    public static List<Job> searchJobsByKeyword(List<Job> jobs, String keyword) {
        List<Job> filtered = new ArrayList<>();
        if (jobs == null || keyword == null || keyword.trim().isEmpty()) {
            filtered.addAll(jobs);
            return filtered;
        }
        String key = keyword.trim().toLowerCase();
        for (Job job : jobs) {
            if (job != null) {
                String title = job.title != null ? job.title.trim().toLowerCase() : "";
                String employerId = job.employerId != null ? job.employerId.trim().toLowerCase() : "";
                String category = job.category != null ? job.category.trim().toLowerCase() : "";
                if (title.contains(key) || employerId.contains(key) || category.contains(key)) {
                    filtered.add(job);
                }
            }
        }
        return filtered;
    }
}
