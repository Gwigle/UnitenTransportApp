package com.example.unitentransportapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class RideAdapter extends RecyclerView.Adapter<RideAdapter.RideViewHolder> {
    private final List<Ride> rideList;
    private OnDeleteClickListener deleteClickListener;

    // Interface used for handling long-click delete actions in the history list
    public interface OnDeleteClickListener {
        void onDeleteClick(Ride ride);
    }

    // Constructor that takes the list of rides to display
    public RideAdapter(List<Ride> rideList) {
        this.rideList = rideList;
    }

    // Attaches a listener for delete events
    public void setOnDeleteClickListener(OnDeleteClickListener listener) {
        this.deleteClickListener = listener;
    }

    @NonNull
    @Override
    public RideViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflates the standard Android list item layout
        View view = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_2, parent, false);
        return new RideViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RideViewHolder holder, int position) {
        // Binds ride data (destination or car plate) to the list item text views
        Ride ride = rideList.get(position);
        
        if ("request".equals(ride.getType())) {
            holder.text1.setText(holder.itemView.getContext().getString(R.string.display_request_destination, ride.getDestination()));
            holder.text2.setText(holder.itemView.getContext().getString(R.string.display_passengers, ride.getPassengers()));
        } else {
            holder.text1.setText(holder.itemView.getContext().getString(R.string.display_offer_driver, ride.getPlate()));
            holder.text2.setText(holder.itemView.getContext().getString(R.string.display_car_price, ride.getDetails(), ride.getPrice()));
        }

        // Handles short click to "Accept" a ride
        holder.itemView.setOnClickListener(v -> {
            String msg = "request".equals(ride.getType()) ? "Interested in this request!" : "Interested in this offer!";
            Toast.makeText(holder.itemView.getContext(), msg, Toast.LENGTH_SHORT).show();
        });

        // Sets up long-click listener to trigger the delete confirmation dialog
        holder.itemView.setOnLongClickListener(v -> {
            if (deleteClickListener != null) {
                deleteClickListener.onDeleteClick(ride);
                return true;
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        // Returns the total number of items in the list
        return rideList.size();
    }

    // Static ViewHolder class to hold references to the list item views
    public static class RideViewHolder extends RecyclerView.ViewHolder {
        TextView text1, text2;
        RideViewHolder(View itemView) {
            super(itemView);
            text1 = itemView.findViewById(android.R.id.text1);
            text2 = itemView.findViewById(android.R.id.text2);
        }
    }
}
