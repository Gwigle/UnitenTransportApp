package com.example.unitentransportapp;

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
        // Initializes the activity for viewing all available ride requests and offers
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listings);

        // Sets up bottom navigation for the listings screen
        NavigationHelper.setupBottomNavigation(this, R.id.nav_listings);

        RecyclerView recyclerView = findViewById(R.id.rideRecyclerView);
        rideList = new ArrayList<>();
        adapter = new RideAdapter(rideList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Fetches ride requests from Firestore and populates the list
        db.collection("requests").get().addOnSuccessListener(query -> {
            for (DocumentSnapshot doc : query) {
                Ride ride = doc.toObject(Ride.class);
                if (ride != null) {
                    ride.setDocumentId(doc.getId());
                    ride.setType("request");
                    rideList.add(ride);
                }
            }
            adapter.notifyDataSetChanged();
        });

        // Fetches ride offers from Firestore and populates the list
        db.collection("offers").get().addOnSuccessListener(query -> {
            for (DocumentSnapshot doc : query) {
                Ride ride = doc.toObject(Ride.class);
                if (ride != null) {
                    ride.setDocumentId(doc.getId());
                    ride.setType("offer");
                    rideList.add(ride);
                }
            }
            adapter.notifyDataSetChanged();
        });
    }
}
