package com.dalcs.quickcash.ui;

import android.content.Intent;
<<<<<<< HEAD:app/src/main/java/com/dalcs/quickcash/ui/MainActivity.java
import android.content.SharedPreferences;
=======
>>>>>>> feature/logout:app/src/main/java/com/dalcs/quickcash/MainActivity.java
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import com.dalcs.quickcash.R;

public class MainActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

<<<<<<< HEAD:app/src/main/java/com/dalcs/quickcash/ui/MainActivity.java
        if (!isUserLoggedIn()){
            Intent intent = new Intent(MainActivity.this, loginActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.login), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private boolean isUserLoggedIn() {
        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        boolean isLoggedIn = sharedPreferences.getBoolean("isLoggedIn", true);
        return isLoggedIn;
    }
}
=======
        startActivity(new Intent(this, EmployerDashboardActivity.class));
        finish();
    }
}
>>>>>>> feature/logout:app/src/main/java/com/dalcs/quickcash/MainActivity.java
