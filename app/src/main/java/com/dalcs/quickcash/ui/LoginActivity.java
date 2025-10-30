
package com.dalcs.quickcash.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.firebase.UserCRUD;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    UserCRUD userCRUD = new UserCRUD();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        this.handlePage();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.login), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public void handlePage(){
        Button loginBtn = findViewById(R.id.loginBtn);
        loginBtn.setOnClickListener(v -> {
            String email  = ((EditText) findViewById(R.id.etEmail)).getText().toString();
            String password = ((EditText) findViewById(R.id.etPassword)).getText().toString();

            if (email.isEmpty() || password.isEmpty()){
                    createSnackBar("Please Enter Credentials");
                return;
            }


            loginBtn.setEnabled(false);

            userCRUD.loginWithEmailAndPassword(email, password, (message, success) ->{
                if (success) {
                    setLongTermLogin();
                    new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                            startActivity(intent);
                            finish();
                        }
                    }, 5000);
                    createSnackBar("Successfully Logged In");


                } else {
                    createSnackBar(message);
                    loginBtn.setEnabled(true);
                }
            });
        });

        Button registerBtn = findViewById(R.id.registerBtn);
        registerBtn.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegistrationActivity.class);
            startActivity(intent);
        });

    }

    private void setLongTermLogin(){
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        String Uid = userCRUD.getUserId();
        editor.putString("Uid", Uid);
        editor.putBoolean("isLoggedIn", true);
        editor.apply();
    }

    public void createSnackBar(String string){
        Snackbar.make(findViewById(R.id.login), string, Snackbar.LENGTH_LONG).show();
    }

}