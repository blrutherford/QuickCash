package com.dalcs.quickcash.ui;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.SearchView;

import com.dalcs.quickcash.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import android.view.View;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import com.dalcs.quickcash.util.Job;

/**
 *
 */
public class JobSearch extends AppCompatActivity{

    private SearchView search_job;
    private RecyclerView search_list;
    private Spinner category_filter;
    private Button back;

    private ArrayList<String> categorylist;
    private DatabaseReference CategoryReference;
    private DatabaseReference JobReference;

    private ArrayAdapter<String> categoryAdapter;

    private JobSearchAdapter Jobadapter;
    private List<Job> jobsFilteredByCategory = new ArrayList<>();
    List <Job> joblist = new ArrayList<>();

    /**
     *
     * @param savedInstanceState If the activity is being re-initialized after
     *     previously being shut down then this Bundle contains the data it most
     *     recently supplied in {@link #onSaveInstanceState}.  <b><i>Note: Otherwise it is null.</i></b>
     *
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_jobsearch);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //initialisations
        initViews(); //done
        initRecyclerView(); //done
        initCategorySpinner(); //done

        //getting data from firebase
        loadCategoriesFromFirebase();
        loadJobsFromFirebase();

        //adding listeners
        setSearchListener(); //done
        setBackButtonListener(); //done
    }

    private void initViews() {
        // connect element.
        search_job = findViewById(R.id.search_job);
        search_job.setIconifiedByDefault(false);
        search_job.setIconified(false);
        search_job.clearFocus();
        search_list = findViewById(R.id.search_list);
        category_filter = findViewById(R.id.category_filter);
        back = findViewById(R.id.back);
        //make a list, initial value is Category
        categorylist = new ArrayList<>();
        categorylist.add("Category");

        //references
        CategoryReference = FirebaseDatabase.getInstance().getReference("jobs");
        JobReference = FirebaseDatabase.getInstance().getReference("jobs");
    }

    private void initRecyclerView() {
        search_list.setLayoutManager(new LinearLayoutManager(this));
        // make recyclerview to linearlayout.
        Jobadapter = new JobSearchAdapter();
        search_list.setAdapter(Jobadapter);
    }

    private void initCategorySpinner() {
        categoryAdapter = new ArrayAdapter<>(JobSearch.this, android.R.layout.simple_spinner_item, categorylist);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        category_filter.setAdapter(categoryAdapter);
        category_filter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            //it is filter, like spinner is service, it only has service jobs
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                //call this method instead
                filterByCategory(parent.getItemAtPosition(position).toString());
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                jobsFilteredByCategory.clear();
                Search("");
                Toast.makeText(JobSearch.this, "No jobs found.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setBackButtonListener() {
        back.setOnClickListener(v -> finish());
    }

    private void setSearchListener() {
        search_job.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String x) {
                if (x != null) {
                    x = x.trim().toLowerCase();
                } else {
                    x = "";
                }
                //Search without considering case and ignoring spaces
                Search(x);

                if(Jobadapter.getItemCount() == 0 && x.length() > 0){
                    Toast.makeText(JobSearch.this, "No Jobs Found for" + "'" + x + "'" ,Toast.LENGTH_SHORT).show();
                }
                return true;
            }
            //if no keyword in jobs when the user searching, they will be a toast message.

            @Override
            public boolean onQueryTextChange(String x) {
                return false;
            }
            // if user no press enter, it cannot search.
        });
    }

    private void loadCategoriesFromFirebase() {
        Log.d("JobSearch", "Loading categories from Firebase");

        // go to firebase got "jobs" information
        // if firebase is fail, then use toast to make a message.
        CategoryReference.get().addOnSuccessListener(snapshot -> {
            HashSet<String> hash_id = new HashSet<>();
            // jobs have same category, hashset can keep only one category.
            if (snapshot.exists()) {
                //if firebase has data
                java.util.Iterator<DataSnapshot> iterator = snapshot.getChildren().iterator();
                //like for loop, it can read next job
                while (iterator.hasNext()) {
                    //has next job
                    DataSnapshot jobs = iterator.next();
                    //get next job info
                    String category = jobs.child("category").getValue(String.class);
                    // take content of job branch "category"
                    if (category != null && !category.isEmpty()) {
                        hash_id.add(category);
                    }
                    //if not empty and null, return it.

                }
            }
            //find the jobs branch, get the content of the category. and use if to exclude null and empty content.
            categorylist.clear();
            categorylist.add("Category");
            categorylist.addAll(hash_id);
            categoryAdapter.notifyDataSetChanged();
            category_filter.setSelection(0);
            //use the clear() to clear previous load. add("Category") is give a initial value. addALL(hash_id)
            //is add content for hash_id. notifyDataSetChanged() is reflash. setSElection(0) is if user no to
            //choose the category, the default value is Category.
        }).addOnFailureListener(e -> Toast.makeText(this, "Fail: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void loadJobsFromFirebase() {
        //find the firebase jobs branch
        JobReference.get().addOnSuccessListener(snapshot -> {
            if (snapshot.exists()) {
                joblist.clear();
                //same like CategoryReference

                if (snapshot.exists()) {
                    for (DataSnapshot jobname : snapshot.getChildren()) {
                        Job j = jobname.getValue(Job.class);
                        if (j != null) {
                            joblist.add(j);
                        }
                    }
                }
                //same like CategoryReference
                Jobadapter.update(joblist);
                //update joblist

                jobsFilteredByCategory.clear();
                jobsFilteredByCategory.addAll(joblist);

            } else {
                Toast.makeText(this, "No jobs found.", Toast.LENGTH_SHORT).show();
                //if no jobs in firebase, return this message.
            }
        }).addOnFailureListener(e -> Toast.makeText(this, "Fail: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        //return fail message.
    }

    private void filterByCategory(String selectedCategory) {
        // Debugging log
        Log.d("JobSearch", "Filtering by category: " + selectedCategory);

        //override the onitemselected, it to change the category_adapter from jobsearch.the <?> is can everything like String, int...
        String select = (selectedCategory != null) ? selectedCategory.trim().toLowerCase() : "";

        jobsFilteredByCategory.clear();

        if ("Category".equalsIgnoreCase(select)) {
            // get category branch content.
            jobsFilteredByCategory.addAll(joblist);
        }
        else {
            for (Job job : joblist) {
                if (job != null && job.category != null) {
                    String h = job.category.trim().toLowerCase();
                    if (h.equals(select)) {
                        jobsFilteredByCategory.add(job);
                    }
                }
            }
        }
        Search("");

    }
    private void Search(String x){
        String keyword;
        if(x != null){
            keyword = x.trim().toLowerCase();
        }else {
            keyword = "";
        }

        // keyword = no space, no case-sensitivity input

        if(keyword.length() ==0){
            Jobadapter.update(jobsFilteredByCategory);
            return;
        }
        // no keyword, all jobs be show

        List <Job> filter = new ArrayList<>();

        int i = 0;
        int n = jobsFilteredByCategory.size();
        while (i < n) {
            Job j = jobsFilteredByCategory.get(i);
            // get evey jobs

            if(j != null){
                String title = "";
                String employerId = "";
                String category = "";
                String location = "";


                if(title != null){
                    title = j.title.trim().toLowerCase();
                }
                if(employerId != null){
                    employerId = j.employerId.trim().toLowerCase();
                }
                if(category != null){
                    category = j.category.trim().toLowerCase();
                }
                if (j.location != null) {
                    location = j.location.trim().toLowerCase();
                }
                //no space and case-sensitivity

                if(title.contains(keyword) || employerId.contains(keyword) || category.contains(keyword) || location.contains(keyword)){
                    filter.add(j);
                }
                //if jobs have keyword, it will be in the filter.
            }
            i++;
        }
        Jobadapter.update(filter);
        //show all jobs that be filtering
    }

    // make a adapter for recyclerview. it need to receive firebase information.
    @androidx.annotation.VisibleForTesting
    void injectTestData(java.util.List<Job> items){
        joblist.clear();
        jobsFilteredByCategory.clear();
        if (items != null) {
            joblist.addAll(items);
            jobsFilteredByCategory.addAll(items);
        }
        Jobadapter.update(jobsFilteredByCategory);
    }

}


/*
References
https://firebase.google.com/docs/database/android/read-and-write?utm_source=chatgpt.com&hl=zh-cn
https://developer.android.com/develop/ui/views/layout/recyclerview?utm_source=chatgpt.com&hl=zh-tw
https://developer.android.com/develop/ui/views/components/spinner?utm_source=chatgpt.com&hl=zh-tw
https://developer.android.com/reference/android/widget/SearchView?utm_source=chatgpt.com
https://developer.android.com/reference/android/content/Intent
 */
