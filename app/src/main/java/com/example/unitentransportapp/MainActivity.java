package com.example.unitentransportapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Initializes the activity and sets the layout
        super.onCreate(savedInstanceState);

        // Redirects to LoginActivity if the user is not authenticated
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        // Configures the bottom navigation bar for the home screen
        NavigationHelper.setupBottomNavigation(this, R.id.nav_home);

        Button passengerBtn = findViewById(R.id.passengerButton);
        Button driverBtn = findViewById(R.id.driverButton);
        TextView backBtn = findViewById(R.id.backButton);

        // Closes the application
        backBtn.setOnClickListener(v -> finish());

        // Navigates to PassengerActivity when the passenger button is clicked
        passengerBtn.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, PassengerActivity.class)));
        // Navigates to DriverActivity when the driver button is clicked
        driverBtn.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, DriverActivity.class)));
    }
}
