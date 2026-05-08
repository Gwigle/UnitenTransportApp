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

public class DriverActivity extends AppCompatActivity {
    private EditText carPlateInput, carDetailsInput, priceInput;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Initializes the activity for drivers to post ride offers
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver);

        carPlateInput = findViewById(R.id.carPlateInput);
        carDetailsInput = findViewById(R.id.carDetailsInput);
        priceInput = findViewById(R.id.priceInput);
        Button submitBtn = findViewById(R.id.submitOfferButton);
        TextView backBtn = findViewById(R.id.backButton);
        db = FirebaseFirestore.getInstance();

        // Returns to the previous screen
        backBtn.setOnClickListener(v -> finish());

        // Validates input and saves the driver's ride offer to Firestore
        submitBtn.setOnClickListener(v -> {
            Toast.makeText(this, "Submitting...", Toast.LENGTH_SHORT).show();
            String plate = carPlateInput.getText().toString().trim();
            String details = carDetailsInput.getText().toString().trim();
            String price = priceInput.getText().toString().trim();

            // Check for empty fields
            if (plate.isEmpty() || details.isEmpty() || price.isEmpty()) {
                Toast.makeText(this, getString(R.string.error_fill_fields), Toast.LENGTH_SHORT).show();
                return;
            }

            // Validate that price is a number
            try {
                Double.parseDouble(price);
            } catch (NumberFormatException e) {
                Toast.makeText(this, getString(R.string.error_invalid_number), Toast.LENGTH_SHORT).show();
                return;
            }

            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user != null && user.getEmail() != null) {
                Map<String, Object> offer = new HashMap<>();
                offer.put("plate", plate);
                offer.put("details", details);
                offer.put("price", price);
                offer.put("user", user.getEmail());
                offer.put("type", "offer");

                // Save to Firebase Firestore
                db.collection("offers").add(offer)
                        .addOnSuccessListener(docRef -> {
                            Toast.makeText(this, "Offer saved successfully!", Toast.LENGTH_SHORT).show();
                            finish(); // Close activity after success
                        })
                        .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
            } else {
                Toast.makeText(this, "User session expired. Please login again.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
