package com.dalcs.quickcash;

import org.junit.Test;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class JobSearchTest {
    static final class Job {
        String title, employerId, category;


        Job(String title, String employerId, String category) {
            this.title = title;
            this.employerId = employerId;
            this.category = category;
        }
    }

    public static class JobFilter {
        private static String string(String string){
            if (string == null){
                return "";
            } return string.trim().toLowerCase();
        }

        static List<Job> filter(List<Job> all, String category, String keyword) {
            String c = string(category);
            String k = string(keyword);

            List<Job> result = new ArrayList<>();

            for (int i = 0; i <all.size(); i++) {
                Job j = all.get(i);

                if (!c.isEmpty() && !"category".equals(c)) {
                    String jobCat = string(j.category);

                    if (!jobCat.equals(c)) {
                        continue;
                    }
                }

                if (!k.isEmpty()) {
                    String t = string(j.title);
                    String e = string(j.employerId);
                    String c2 = string(j.category);

                    boolean b = t.contains(k) || e.contains(k) || c2.contains(k);
                    if (!b) continue;
                }

                result.add(j);
            }

            return result;
        }
    }

    private List<Job> seed() {
        return Arrays.asList(
                new Job("Barista", "ABC2", "Service"),
                new Job("Data Analyst", "User1234", "IT"),
                new Job("  barista  ", "abc2", "service")
        );
    }


    @Test
    public void KeywordSearch() {
        List<Job> result = JobFilter.filter(seed(), "Category", "  barisTA ");
        assertEquals(2, result.size());
    }

    @Test
    public void FilterCategory() {
        List<Job> service = JobFilter.filter(seed(), "Service", "");
        assertEquals(2, service.size());
        List<Job> it = JobFilter.filter(seed(), "it", "");
        assertEquals(1, it.size());
    }

    @Test
    public void FilterCategorySearch() {
        List<Job> result = JobFilter.filter(seed(), "Service", "abc");
        assertEquals(2, result.size());
    }

    @Test
    public void NoFilterCategorySearch() {
        List<Job> result = JobFilter.filter(seed(), "Category", "abc");
        assertEquals(2, result.size());
    }

    @Test
    public void FilterCategory_NoJobKeywordSearch() {
        List<Job> result = JobFilter.filter(seed(), "IT", "barista");
        assertTrue(result.isEmpty());
    }

    @Test
    public void NoKeyword() {
        List<Job> all = JobFilter.filter(seed(), "Category", "");
        assertEquals(3, all.size());
    }

}
