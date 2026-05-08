package com.example.unitentransportapp;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

public class ListingsActivity extends AppCompatActivity {
    private RideAdapter adapter;
    private List<Ride> rideList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Displays all active ride requests in a Grab-style marketplace
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listings);

        NavigationHelper.setupBottomNavigation(this, R.id.nav_listings);

        findViewById(R.id.backButton).setOnClickListener(v -> finish());

        rideList = new ArrayList<>();
        adapter = new RideAdapter(rideList);
        
        RecyclerView recyclerView = findViewById(R.id.rideRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // When a ride is clicked, it opens the detail view (offers for passengers, info for drivers)
        adapter.setOnItemClickListener(ride -> {
            Intent intent = new Intent(this, RideDetailActivity.class);
            intent.putExtra("docId", ride.getDocumentId());
            intent.putExtra("origin", ride.getOrigin());
            intent.putExtra("destination", ride.getDestination());
            intent.putExtra("user", ride.getUser());
            intent.putExtra("status", ride.getStatus());
            startActivity(intent);
        });

        loadAllSearchingRides();
    }

    // Fetches all rides that are currently "searching" for drivers
    private void loadAllSearchingRides() {
        FirebaseFirestore.getInstance().collection("requests")
                .whereEqualTo("status", "searching")
                .addSnapshotListener((value, error) -> {
                    if (value != null) {
                        rideList.clear();
                        for (DocumentSnapshot doc : value) {
                            Ride ride = doc.toObject(Ride.class);
                            if (ride != null) {
                                ride.setDocumentId(doc.getId());
                                ride.setType("request");
                                rideList.add(ride);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }
                });
    }
}
