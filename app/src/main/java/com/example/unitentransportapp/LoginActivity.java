package com.example.unitentransportapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class LoginActivity extends AppCompatActivity {
    private FirebaseAuth auth;
    private EditText emailInput, passwordInput;
    private int failedAttempts = 0;
    private static final int MAX_ATTEMPTS = 6;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Initializes the activity and UI components
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        auth = FirebaseAuth.getInstance();
        prefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        Button loginBtn = findViewById(R.id.loginBtn);
        TextView goToRegister = findViewById(R.id.goToRegisterText);
        TextView forgotPassword = findViewById(R.id.forgotPasswordText);

        // Sends a password reset email to the user
        forgotPassword.setOnClickListener(v -> {
            String email = emailInput.getText().toString().trim();
            if (email.isEmpty()) {
                Toast.makeText(this, getString(R.string.error_invalid_email), Toast.LENGTH_SHORT).show();
            } else {
                auth.sendPasswordResetEmail(email).addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, getString(R.string.reset_email_sent), Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        // Navigates to RegisterActivity
        goToRegister.setOnClickListener(v -> startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));

        // Handles user login with Firebase Authentication and security lockout logic
        loginBtn.setOnClickListener(v -> {
            if (failedAttempts >= MAX_ATTEMPTS) {
                Toast.makeText(this, getString(R.string.error_locked_out), Toast.LENGTH_LONG).show();
                return;
            }

            String email = emailInput.getText().toString().trim();
            String password = passwordInput.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, getString(R.string.error_fill_fields), Toast.LENGTH_SHORT).show();
                return;
            }

            auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            failedAttempts = 0;
                            saveLoginSession();
                            Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(LoginActivity.this, MainActivity.class));
                            finish();
                        } else {
                            failedAttempts++;
                            int remaining = MAX_ATTEMPTS - failedAttempts;
                            String message = "Login failed. " + remaining + " attempts left.";
                            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }

    // Saves the current timestamp as the last login time
    private void saveLoginSession() {
        String currentTime = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(new Date());
        prefs.edit().putString("lastLogin", currentTime).apply();
    }
}
