package com.example.unitentransportapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class PassengerActivity extends AppCompatActivity {
    private EditText originInput, destinationInput, passengerCountInput;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Initializes the activity for passengers to request a ride
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_passenger);

        originInput = findViewById(R.id.originInput);
        destinationInput = findViewById(R.id.destinationInput);
        passengerCountInput = findViewById(R.id.passengerCountInput);
        Button submitBtn = findViewById(R.id.submitRequestButton);
        TextView backBtn = findViewById(R.id.backButton);
        db = FirebaseFirestore.getInstance();

        // Returns to the previous screen
        backBtn.setOnClickListener(v -> finish());

        // Validates input and saves the passenger's ride request to Firestore with "searching" status
        submitBtn.setOnClickListener(v -> {
            String origin = originInput.getText().toString().trim();
            String destination = destinationInput.getText().toString().trim();
            String count = passengerCountInput.getText().toString().trim();

            if (origin.isEmpty() || destination.isEmpty() || count.isEmpty()) {
                Toast.makeText(this, getString(R.string.error_fill_fields), Toast.LENGTH_SHORT).show();
                return;
            }

            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user != null && user.getEmail() != null) {
                Toast.makeText(this, "Finding drivers...", Toast.LENGTH_SHORT).show();
                
                Map<String, Object> request = new HashMap<>();
                request.put("origin", origin);
                request.put("destination", destination);
                request.put("passengers", count);
                request.put("user", user.getEmail());
                request.put("type", "request");
                request.put("status", "searching"); // Grab-style status

                db.collection("requests").add(request)
                        .addOnSuccessListener(docRef -> {
                            Toast.makeText(this, "Request posted! Please wait for driver offers.", Toast.LENGTH_LONG).show();
                            finish();
                        })
                        .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
            } else {
                Toast.makeText(this, "Session expired", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
