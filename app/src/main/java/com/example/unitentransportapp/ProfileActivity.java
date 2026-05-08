package com.example.unitentransportapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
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

public class ProfileActivity extends AppCompatActivity {
    private TextView userEmailText;
    private RideAdapter adapter;
    private List<Ride> rideList;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Initializes the profile activity, including logout and user history
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Sets up bottom navigation for the profile screen
        NavigationHelper.setupBottomNavigation(this, R.id.nav_profile);

        userEmailText = findViewById(R.id.userEmailText);
        TextView lastLoginText = findViewById(R.id.lastLoginText);
        Button logoutBtn = findViewById(R.id.logoutButton);
        TextView backBtn = findViewById(R.id.backButton);
        RecyclerView recyclerView = findViewById(R.id.historyRecyclerView);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        SharedPreferences prefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);

        // Returns to the previous screen
        backBtn.setOnClickListener(v -> finish());

        // Signs out the user and redirects to LoginActivity
        logoutBtn.setOnClickListener(v -> {
            auth.signOut();
            Toast.makeText(this, "Signed out successfully", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(ProfileActivity.this, LoginActivity.class));
            finishAffinity();
        });

        FirebaseUser user = auth.getCurrentUser();
        if (user != null && user.getEmail() != null) {
            userEmailText.setText(getString(R.string.logged_in_as, user.getEmail()));
            
            String lastLogin = prefs.getString("lastLogin", "N/A");
            lastLoginText.setText(getString(R.string.last_login_label, lastLogin));

            rideList = new ArrayList<>();
            adapter = new RideAdapter(rideList);
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            recyclerView.setAdapter(adapter);

            // Opens a confirmation dialog when the user attempts to delete a ride history entry
            adapter.setOnDeleteClickListener(ride -> {
                new AlertDialog.Builder(this)
                        .setTitle("Delete Entry")
                        .setMessage("Are you sure you want to delete this ride?")
                        .setPositiveButton("Delete", (dialog, which) -> deleteRide(ride))
                        .setNegativeButton("Cancel", null)
                        .show();
            });

            // Opens the detail view when a ride is clicked
            adapter.setOnItemClickListener(ride -> {
                Intent intent = new Intent(this, RideDetailActivity.class);
                intent.putExtra("docId", ride.getDocumentId());
                intent.putExtra("origin", ride.getOrigin());
                intent.putExtra("destination", ride.getDestination());
                intent.putExtra("user", ride.getUser());
                intent.putExtra("status", ride.getStatus());
                startActivity(intent);
            });

            loadUserHistory(user.getEmail());
        }
    }

    // Loads the ride requests and offers specific to the logged-in user
    private void loadUserHistory(String email) {
        rideList.clear();
        db.collection("requests").whereEqualTo("user", email).get().addOnSuccessListener(query -> {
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

        db.collection("offers").whereEqualTo("user", email).get().addOnSuccessListener(query -> {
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

    // Deletes a specific ride record from the Firestore collection
    private void deleteRide(Ride ride) {
        String collection = "request".equals(ride.getType()) ? "requests" : "offers";
        db.collection(collection).document(ride.getDocumentId()).delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Deleted successfully", Toast.LENGTH_SHORT).show();
                    rideList.remove(ride);
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error deleting", Toast.LENGTH_SHORT).show());
    }
}
