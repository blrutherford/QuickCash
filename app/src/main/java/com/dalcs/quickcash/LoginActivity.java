package com.dalcs.quickcash;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        Button btnDemo = findViewById(R.id.btnDemo);
        if (btnDemo != null) {
            btnDemo.setOnClickListener(v -> {
                Intent i = new Intent(this, EmployerDashboardActivity.class);
                i.putExtra("demo", true); // bypass auth guard once
                startActivity(i);
            });
        }
    }
}
