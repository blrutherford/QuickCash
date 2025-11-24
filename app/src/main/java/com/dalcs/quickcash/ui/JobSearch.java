package com.dalcs.quickcash.ui;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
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
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class JobSearch extends AppCompatActivity{

    private SearchView search_job;
    private RecyclerView search_list;
    private Spinner category_filter;
    private ArrayList<String> categorylist;
    private DatabaseReference CategoryReference;
    private DatabaseReference JobReference;

    private JobSearchAdapter Jobadapter;
    private String employer;
    private String category_name;

    private List<job> list = new ArrayList<>();

    private Button back;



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

        search_job = findViewById(R.id.search_job);
        search_job.setIconifiedByDefault(false);
        search_job.setIconified(false);
        search_job.clearFocus();
        search_list = findViewById(R.id.search_list);
        category_filter = findViewById(R.id.category_filter);
        back = findViewById(R.id.back);
        // connect element.

        categorylist = new ArrayList<>();
        categorylist.add("Category");
        //make a list, initial value is Category

        search_list.setLayoutManager(new LinearLayoutManager(this));
        // make recyclerview to linearlayout.
        Jobadapter = new JobSearchAdapter();
        search_list.setAdapter(Jobadapter);
        //use adepter

        back.setOnClickListener(v ->{
            finish();
        });

        ArrayAdapter<String> Category_adapter = new ArrayAdapter<>(JobSearch.this, android.R.layout.simple_spinner_item, categorylist);
        Category_adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        category_filter.setAdapter(Category_adapter);
        // make a adapter, use the content of list to make a pull down spinner
            CategoryReference = FirebaseDatabase.getInstance().getReference("jobs");
            // go to firebase got "jobs" information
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
                        if (category != null) {
                            if (!category.isEmpty()) {
                                hash_id.add(category);
                            }
                            //if not empty and null, return it.
                        }
                    }
                }
                //find the jobs branch, get the content of the category. and use if to exclude null and empty content.
                categorylist.clear();
                categorylist.add("Category");
                categorylist.addAll(hash_id);
                Category_adapter.notifyDataSetChanged();
                category_filter.setSelection(0);
                //use the clear() to clear previous load. add("Category") is give a initial value. addALL(hash_id)
                //is add content for hash_id. notifyDataSetChanged() is reflash. setSElection(0) is if user no to
                //choose the category, the default value is Category.
            }).addOnFailureListener(e -> Toast.makeText(this, "Fail: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            // if firebase is fail, then use toast to make a message.

            JobReference = FirebaseDatabase.getInstance().getReference("jobs");
            //find the firebase jobs branch
            JobReference.get().addOnSuccessListener(snapshot -> {
                if (snapshot.exists()) {
                    joblist.clear();
                    //same like CategoryReference

                    if (snapshot.exists()) {
                        java.util.Iterator<DataSnapshot> iterator = snapshot.getChildren().iterator();
                        while (iterator.hasNext()) {
                            DataSnapshot jobname = iterator.next();
                            JobSearch.job j = jobname.getValue(JobSearch.job.class);
                            joblist.add(j);
                        }
                    }
                    //same like CategoryReference
                    Jobadapter.update(joblist);
                    //update joblist

                    list.clear();
                    int x = 0;
                    int y = joblist.size();

                    while (x < y) {
                        list.add(joblist.get(x));
                        x++;
                    }

                    category_filter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
                        //it is filter, like spinner is service, it only has service jobs
                        @Override
                        public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                            //override the onitemselected, it to change the category_adapter from jobsearch.the <?> is can everything like String, int...
                            String select = String.valueOf(parent.getItemAtPosition(position));
                            // this job for postiton will be select
                            if (select != null) {
                                select = select.trim();
                            } else {
                                select = "";
                            }
                            //if select is null they will be null. if not it will be delete space.

                            if ("Category".equalsIgnoreCase(select)) {
                                // get category branch content.
                                list.clear();
                                int x = 0;
                                int y = joblist.size();

                                while (x < y) {
                                    list.add(joblist.get(x));
                                    x++;
                                }
                                //all joblist copy in list
                            } else {
                                if (select != null) {
                                    select = select.trim().toLowerCase();
                                } else {
                                    select = "";
                                }
                                list.clear();

                                int x = 0;
                                int y = joblist.size();
                                while (x < y) {
                                    job g = joblist.get(x);

                                    if (g != null && g.category != null) {
                                        String h = g.category.trim().toLowerCase();
                                        if (h.equals(select)) {
                                            list.add(g);
                                        }
                                    }
                                    //same like before,and it is copy the category
                                    x++;
                                }
                            }
                            Search("");
                        }

                        @Override
                        public void onNothingSelected(android.widget.AdapterView<?> parent) {
                            list.clear();
                            Search("");
                            Toast.makeText(JobSearch.this, "No jobs found.", Toast.LENGTH_SHORT).show();
                        }
                    });

                } else {
                    Toast.makeText(this, "No jobs found.", Toast.LENGTH_SHORT).show();
                    //if no jobs in firebase, return this message.
                }
            }).addOnFailureListener(e -> Toast.makeText(this, "Fail: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            //return fail message.

        //UI test

        //that is category spinner, get the jobs category branch, and add in category spinner.
        //if choose category in spinner, it show the category jobs.like choose service in spinner, it can find all service jobs
        //if no choose category, u can choose category, it show all the jobs
        //if spinner has one category, but no this job or job detail, it show the toast message.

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


    List <job> joblist = new ArrayList<>();


    private void Search(String x){
        String keyword;
        if(x != null){
            keyword = x.trim().toLowerCase();
        }else {
            keyword = "";
        }

        // keyword = no space, no case-sensitivity input

        if(keyword.length() ==0){
            Jobadapter.update(list);
            return;
        }
        // no keyword, all jobs be show

        List <job> filter = new ArrayList<>();

        int i = 0;
        int n = list.size();
        while (i < n) {
            job j = list.get(i);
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


    class JobSearchAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
        // every information of employment make a table.
        private final List<JobSearch.job> data = new ArrayList<>();
        //get the jobsearch.job information to this list

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent,int viewType) {
            // make table
            View a = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
            //make a like text table to recyclerview, it has tow row.
            return new RecyclerView.ViewHolder(a) {};
            // return tables to recyclerview.
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder,int position){
            // take recyclerview data to before tables, like job1 info insert table1
            JobSearch.job b = data.get(position);
            //take firebase job(position) information
            TextView title = holder.itemView.findViewById(android.R.id.text1);
            //take text1 content to title.
            if (b != null && b.title != null){
                title.setText(b.title);
            } else{
                title.setText("(NO TITLE)");
            }
            //if title no information, it show no title

            TextView detail = holder.itemView.findViewById(android.R.id.text2);
            //take text2 content to employer and category
            if(b != null && b.employerId != null){
                String e = b.employerId.trim().toLowerCase();
                if(! e.isEmpty()){
                    employer =e;
                }else{
                    employer = "UNKNOW EMPLOYER!";
                }
            }else{
                employer = "UNKNOW EMPLOYER!";
            }
            //if job, employer for job is null and the content is not space. so employer = content of job's employerId branch
            //else is unknow employer

            if(b != null && b.category != null){
                String f = b.category.trim().toLowerCase();
                if(! f.isEmpty()){
                    category_name =f;
                }else{
                    category_name = "UNKNOW CATEGORY!";
                }
            }else{
                category_name = "UNKNOW CATEGORY!";
            }
            // same for employer
            detail.setText("Employer: "+ employer + "           Category: " + category_name);

            holder.itemView.setOnClickListener(new View.OnClickListener(){
                //click the item in recyclerview
                @Override
                public void onClick(View v){
                    Context context = holder.itemView.getContext();
                    //it like a key
                    Intent intent = new Intent(context, JobDetail.class);
                    //it can be go to next page

                    intent.putExtra("title", b.title);
                    intent.putExtra("category", b.category);
                    intent.putExtra("employerId", b.employerId);
                    intent.putExtra("location", b.location);
                    intent.putExtra("payRate", b.payRate);
                    intent.putExtra("description", b.description);
                    intent.putExtra("timestamp", b.timestamp);
                    // it get some information in firebase

                    context.startActivity(intent);
                    //go to next page
                }
            });

        }




        @Override
        public int getItemCount() {
            return data.size();
        }
        //how many jobs.

        void update(List<JobSearch.job>items){
            //update data
            data.clear();
            // clear data, easy to load and in case of mistake like repeated data
            if (items != null) {
                data.addAll(items);
                //add data
                notifyDataSetChanged();
                //reflash
            }
        }

    }
    // make a adapter for recyclerview. it need to receive firebase information.


    public static class job{
        public String category, description, employerId, location, payRate,title;
        public long timestamp;

        public job(){};
        //give the firebase to use.

        public job (String category, String description, String employerId, String location, String payRate,String title,Long timestamp){
            this.category = category;
            this.description = description;
            this.employerId = employerId;
            this.location = location;
            this.payRate = payRate;
            this.title = title;
            this.timestamp = timestamp;
        }
        // them is use in Jobadapter, the adapter to use.

        public String getCategory(){return category;}
        public String getDescription(){return description;}
        public String getEmployerId(){return employerId;}
        public String getLocation(){return location;}
        public String getPayRate(){return payRate;}
        public String getTitle(){return title;}

        public Long getTimestamp(){return timestamp;}
        public void setTitle(String title){this.title = title;}
        public void setDescription(String description){this.description = description;}
        public void setEmployerId(String employerId){this.employerId = employerId;}
        public void setLocation(String location){this.location = location;}
        public void setCategory(String category){this.category = category;}
        public void setPayRate(String payRate){this.payRate = payRate;}
        public void setTimestamp(long timestamp){this.timestamp = timestamp;}
    }
    @androidx.annotation.VisibleForTesting
    void injectTestData(java.util.List<JobSearch.job> items){
        joblist.clear();
        list.clear();
        if (items != null) {
            joblist.addAll(items);
            list.addAll(items);
        }
        Jobadapter.update(list);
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


