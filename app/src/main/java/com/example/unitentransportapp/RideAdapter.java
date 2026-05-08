package com.example.unitentransportapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class RideAdapter extends RecyclerView.Adapter<RideAdapter.RideViewHolder> {
    private final List<Ride> rideList;
    private OnDeleteClickListener deleteClickListener;
    private OnItemClickListener itemClickListener;

    public interface OnDeleteClickListener {
        void onDeleteClick(Ride ride);
    }

    public interface OnItemClickListener {
        void onItemClick(Ride ride);
    }

    public RideAdapter(List<Ride> rideList) {
        this.rideList = rideList;
    }

    public void setOnDeleteClickListener(OnDeleteClickListener listener) {
        this.deleteClickListener = listener;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.itemClickListener = listener;
    }

    @NonNull
    @Override
    public RideViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ride, parent, false);
        return new RideViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RideViewHolder holder, int position) {
        Ride ride = rideList.get(position);
        
        // Displays Origin and Destination in Grab style
        String route = (ride.getOrigin() != null ? ride.getOrigin() : "Unknown") + " → " + 
                       (ride.getDestination() != null ? ride.getDestination() : "Unknown");
        holder.rideRoute.setText(route);

        // Logic to show different details for Offers vs Requests
        if ("request".equals(ride.getType())) {
            holder.rideDetails.setText(holder.itemView.getContext().getString(R.string.display_request_details, 
                    ride.getPassengers(), ride.getUser()));
        } else {
            String vehicle = ride.getVehicle() != null ? ride.getVehicle() : "";
            String color = ride.getColor() != null ? ride.getColor() : "";
            String plate = ride.getPlate() != null ? ride.getPlate() : "";
            holder.rideDetails.setText(holder.itemView.getContext().getString(R.string.display_offer_details, 
                    ride.getPrice(), vehicle, color, plate));
        }

        String status = ride.getStatus() != null ? ride.getStatus() : holder.itemView.getContext().getString(R.string.status_pending);
        holder.rideStatus.setText(holder.itemView.getContext().getString(R.string.display_status, status));

        // Handles clicks (for Driver Marketplace or Passenger selection)
        holder.itemView.setOnClickListener(v -> {
            if (itemClickListener != null) itemClickListener.onItemClick(ride);
        });

        // Handles long clicks for deletion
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
        return rideList.size();
    }

    public static class RideViewHolder extends RecyclerView.ViewHolder {
        TextView rideRoute, rideDetails, rideStatus;
        RideViewHolder(View itemView) {
            super(itemView);
            rideRoute = itemView.findViewById(R.id.rideRoute);
            rideDetails = itemView.findViewById(R.id.rideDetails);
            rideStatus = itemView.findViewById(R.id.rideStatus);
        }
    }
}
