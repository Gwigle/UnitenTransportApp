package com.example.unitentransportapp;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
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
import java.util.List;
import java.util.Objects;

public class RideDetailActivity extends AppCompatActivity {
    private FirebaseFirestore db;
    private RideAdapter adapter;
    private List<Ride> offersList;
    private String requestId, userEmail;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Initializes the activity to manage the full Grab lifecycle
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ride_detail);

        db = FirebaseFirestore.getInstance();
        requestId = getIntent().getStringExtra("docId");
        String status = getIntent().getStringExtra("status");
        userEmail = getIntent().getStringExtra("user"); // Creator of the request

        TextView backBtn = findViewById(R.id.backButton);
        TextView detailInfo = findViewById(R.id.detailInfo);
        View passengerSection = findViewById(R.id.passengerViewSection);
        View driverSection = findViewById(R.id.driverActionSection);
        Button completeBtn = findViewById(R.id.btnCompleteTrip);
        RecyclerView recyclerView = findViewById(R.id.driverOfferList);

        backBtn.setOnClickListener(v -> finish());

        // Basic info display
        String origin = getIntent().getStringExtra("origin");
        String dest = getIntent().getStringExtra("destination");
        detailInfo.setText(getString(R.string.display_route_format, origin, dest));

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        String currentEmail = (currentUser != null) ? currentUser.getEmail() : null;

        if (currentEmail == null) {
            Toast.makeText(this, "Session expired", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // FLOW LOGIC: Show different UI based on who is viewing and what state the ride is in
        if ("booked".equals(status)) {
            // Check if current user is the driver who was accepted
            checkIfAcceptedDriver(currentEmail, driverSection);
            
            // If current user is the passenger, show who is driving them
            if (Objects.equals(currentEmail, userEmail)) {
                loadAcceptedDriverInfo(detailInfo);
            }
        } else if ("completed".equals(status)) {
            detailInfo.append(getString(R.string.display_trip_completed));
            findViewById(R.id.noOffersText).setVisibility(View.GONE);
        } else if ("searching".equals(status) && Objects.equals(currentEmail, userEmail)) {
            // I am the passenger and I'm looking at my open request
            passengerSection.setVisibility(View.VISIBLE);
            setupBiddingList(recyclerView);
        }

        // Action for the driver to finish the ride
        completeBtn.setOnClickListener(v -> completeRide());
    }

    private void loadAcceptedDriverInfo(TextView detailInfo) {
        db.collection("offers")
                .whereEqualTo("requestId", requestId)
                .whereEqualTo("status", "accepted")
                .get()
                .addOnSuccessListener(query -> {
                    if (!query.isEmpty()) {
                        DocumentSnapshot doc = query.getDocuments().get(0);
                        String driver = doc.getString("user");
                        String price = doc.getString("price");
                        String vehicle = doc.getString("vehicle");
                        String color = doc.getString("color");
                        String plate = doc.getString("plate");
                        
                        detailInfo.append(getString(R.string.display_driver_full_info, 
                                driver, price, vehicle, color, plate));
                    }
                });
    }

    private void setupBiddingList(RecyclerView recyclerView) {
        offersList = new ArrayList<>();
        adapter = new RideAdapter(offersList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        adapter.setOnItemClickListener(offer -> new AlertDialog.Builder(this)
                .setTitle("Confirm Booking")
                .setMessage(getString(R.string.display_confirm_booking, offer.getPrice()))
                .setPositiveButton("Yes, Book Now!", (dialog, which) -> bookDriver(offer))
                .setNegativeButton("Cancel", null)
                .show());
        loadOffers();
    }

    private void loadOffers() {
        db.collection("offers").whereEqualTo("requestId", requestId)
                .addSnapshotListener((value, error) -> {
                    if (value != null) {
                        offersList.clear();
                        for (DocumentSnapshot doc : value) {
                            Ride offer = doc.toObject(Ride.class);
                            if (offer != null) {
                                offer.setDocumentId(doc.getId());
                                offersList.add(offer);
                            }
                        }
                        adapter.notifyDataSetChanged();
                        findViewById(R.id.noOffersText).setVisibility(offersList.isEmpty() ? View.VISIBLE : View.GONE);
                    }
                });
    }

    private void bookDriver(Ride acceptedOffer) {
        // 1. Mark request as booked
        db.collection("requests").document(requestId).update("status", "booked");
        
        // 2. Mark this specific offer as accepted
        db.collection("offers").document(acceptedOffer.getDocumentId()).update("status", "accepted")
                .addOnSuccessListener(aVoid -> {
                    cleanupRejectedOffers(acceptedOffer.getDocumentId());
                    Toast.makeText(this, "Driver Booked! Please wait at arrival location.", Toast.LENGTH_LONG).show();
                    finish();
                });
    }

    private void cleanupRejectedOffers(String acceptedOfferId) {
        // Deletes all other driver bids that were not chosen
        db.collection("offers").whereEqualTo("requestId", requestId).get().addOnSuccessListener(query -> {
            for (DocumentSnapshot doc : query) {
                if (!Objects.equals(doc.getId(), acceptedOfferId)) {
                    db.collection("offers").document(doc.getId()).delete();
                }
            }
        });
    }

    private void checkIfAcceptedDriver(String currentEmail, View driverSection) {
        db.collection("offers").whereEqualTo("requestId", requestId)
                .whereEqualTo("status", "accepted")
                .whereEqualTo("user", currentEmail)
                .get().addOnSuccessListener(query -> {
                    if (!query.isEmpty()) {
                        driverSection.setVisibility(View.VISIBLE);
                    }
                });
    }

    private void completeRide() {
        // Marks the ride as completed in both collections
        db.collection("requests").document(requestId).update("status", "completed");
        db.collection("offers").whereEqualTo("requestId", requestId).get().addOnSuccessListener(query -> {
            for (DocumentSnapshot doc : query) {
                db.collection("offers").document(doc.getId()).update("status", "completed");
            }
            Toast.makeText(this, "Ride finished! Ready for new requests.", Toast.LENGTH_LONG).show();
            finish();
        });
    }
}
