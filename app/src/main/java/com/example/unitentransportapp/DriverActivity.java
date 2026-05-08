package com.example.unitentransportapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DriverActivity extends AppCompatActivity {
    private FirebaseFirestore db;
    private RideAdapter adapter;
    private List<Ride> passengerRequests;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Initializes the marketplace for drivers to see passengers
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver);

        db = FirebaseFirestore.getInstance();
        passengerRequests = new ArrayList<>();
        adapter = new RideAdapter(passengerRequests);
        
        RecyclerView recyclerView = findViewById(R.id.passengerRequestList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        TextView backBtn = findViewById(R.id.backButton);
        backBtn.setOnClickListener(v -> finish());

        // When a driver taps a passenger, they can submit an offer
        adapter.setOnItemClickListener(this::showOfferDialog);

        loadSearchingPassengers();
    }

    // Fetches all passengers currently searching for a ride
    private void loadSearchingPassengers() {
        db.collection("requests")
                .whereEqualTo("status", "searching")
                .addSnapshotListener((value, error) -> {
                    if (value != null) {
                        passengerRequests.clear();
                        for (DocumentSnapshot doc : value) {
                            Ride ride = doc.toObject(Ride.class);
                            if (ride != null) {
                                ride.setDocumentId(doc.getId());
                                ride.setType("request");
                                passengerRequests.add(ride);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }
                });
    }

    // Displays a popup for the driver to enter their bidding price
    private void showOfferDialog(Ride request) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_driver_offer, null);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(dialogView).create();

        EditText priceInput = dialogView.findViewById(R.id.offerPriceInput);
        EditText vehicleInput = dialogView.findViewById(R.id.offerVehicleInput);
        EditText colorInput = dialogView.findViewById(R.id.offerColorInput);
        EditText plateInput = dialogView.findViewById(R.id.offerPlateInput);
        Button submitBtn = dialogView.findViewById(R.id.btnSubmitOffer);

        submitBtn.setOnClickListener(v -> {
            String price = priceInput.getText().toString().trim();
            String vehicle = vehicleInput.getText().toString().trim();
            String color = colorInput.getText().toString().trim();
            String plate = plateInput.getText().toString().trim();

            if (price.isEmpty() || vehicle.isEmpty() || color.isEmpty() || plate.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user != null) {
                Map<String, Object> offer = new HashMap<>();
                offer.put("requestId", request.getDocumentId());
                offer.put("price", price);
                offer.put("vehicle", vehicle);
                offer.put("color", color);
                offer.put("plate", plate);
                offer.put("user", user.getEmail());
                offer.put("status", "pending");
                offer.put("type", "offer");
                offer.put("origin", request.getOrigin());
                offer.put("destination", request.getDestination());

                db.collection("offers").add(offer).addOnSuccessListener(doc -> {
                    Toast.makeText(this, "Offer sent to passenger!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                });
            }
        });

        dialog.show();
    }
}
