package com.shravya.blooddonorapp.adapters;

import android.content.Context;
import android.content.Intent;
import android.location.Location;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.shravya.blooddonorapp.R;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class HospitalAdapter extends RecyclerView.Adapter<HospitalAdapter.HospitalViewHolder> {

    private List<HashMap<String, String>> hospitalList;
    private Context context;
    private Location userLocation;

    public HospitalAdapter(Context context, List<HashMap<String, String>> hospitalList, Location userLocation) {
        this.context = context;
        this.hospitalList = hospitalList;
        this.userLocation = userLocation;
    }

    @NonNull
    @Override
    public HospitalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_hospital, parent, false);
        return new HospitalViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HospitalViewHolder holder, int position) {
        HashMap<String, String> hospital = hospitalList.get(position);

        // Set hospital name
        String name = hospital.get("place_name");
        if (name != null && !name.equals("-NA-")) {
            holder.tvHospitalName.setText(name);
        } else {
            holder.tvHospitalName.setText("Hospital");
        }

        // Set hospital address
        String address = hospital.get("vicinity");
        if (address != null && !address.equals("-NA-")) {
            holder.tvHospitalAddress.setText(address);
        } else {
            holder.tvHospitalAddress.setText("Address not available");
        }

        // Set rating if available
        String rating = hospital.get("rating");
        if (rating != null && !rating.equals("0") && !rating.equals("-NA-")) {
            try {
                double ratingValue = Double.parseDouble(rating);
                holder.tvRating.setText(String.format(Locale.getDefault(), "%.1f", ratingValue));
                holder.ratingContainer.setVisibility(View.VISIBLE);
            } catch (NumberFormatException e) {
                holder.ratingContainer.setVisibility(View.GONE);
            }
        } else {
            holder.ratingContainer.setVisibility(View.GONE);
        }

        // Calculate and set distance
        String latStr = hospital.get("lat");
        String lngStr = hospital.get("lng");
        if (latStr != null && lngStr != null && !latStr.isEmpty() && !lngStr.isEmpty() && userLocation != null) {
            try {
                double lat = Double.parseDouble(latStr);
                double lng = Double.parseDouble(lngStr);

                Location hospitalLocation = new Location("hospital");
                hospitalLocation.setLatitude(lat);
                hospitalLocation.setLongitude(lng);

                float distance = userLocation.distanceTo(hospitalLocation);
                String distanceText;
                if (distance < 1000) {
                    distanceText = String.format(Locale.getDefault(), "%.0f m away", distance);
                } else {
                    distanceText = String.format(Locale.getDefault(), "%.1f km away", distance / 1000);
                }
                holder.tvDistance.setText(distanceText);
            } catch (NumberFormatException e) {
                holder.tvDistance.setText("Distance unknown");
            }
        } else {
            holder.tvDistance.setText("Distance unknown");
        }

        // Set up navigation button click
        holder.btnNavigate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigateToHospital(hospital);
            }
        });

        // Set up call button (if phone number available - you might want to add this to API)
        holder.btnCall.setVisibility(View.GONE); // Hide for now since we don't have phone numbers

        // Set up item click for more details
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showHospitalDetails(hospital);
            }
        });
    }

    @Override
    public int getItemCount() {
        return hospitalList != null ? hospitalList.size() : 0;
    }

    private void navigateToHospital(HashMap<String, String> hospital) {
        String latStr = hospital.get("lat");
        String lngStr = hospital.get("lng");
        String name = hospital.get("place_name");

        if (latStr != null && lngStr != null && !latStr.isEmpty() && !lngStr.isEmpty()) {
            try {
                double lat = Double.parseDouble(latStr);
                double lng = Double.parseDouble(lngStr);

                // Create Google Maps navigation intent
                String uri = String.format(Locale.getDefault(),
                        "google.navigation:q=%f,%f&mode=d", lat, lng);
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
                intent.setPackage("com.google.android.apps.maps");

                if (intent.resolveActivity(context.getPackageManager()) != null) {
                    context.startActivity(intent);
                } else {
                    // Fallback to browser-based maps
                    String browserUri = String.format(Locale.getDefault(),
                            "https://www.google.com/maps/dir/?api=1&destination=%f,%f", lat, lng);
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(browserUri));
                    context.startActivity(browserIntent);
                }
            } catch (NumberFormatException e) {
                Toast.makeText(context, "Unable to navigate to this location", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(context, "Location not available", Toast.LENGTH_SHORT).show();
        }
    }

    private void showHospitalDetails(HashMap<String, String> hospital) {
        String name = hospital.get("place_name");
        String address = hospital.get("vicinity");
        String rating = hospital.get("rating");

        StringBuilder details = new StringBuilder();
        if (name != null && !name.equals("-NA-")) {
            details.append("Name: ").append(name).append("\n\n");
        }
        if (address != null && !address.equals("-NA-")) {
            details.append("Address: ").append(address).append("\n\n");
        }
        if (rating != null && !rating.equals("0") && !rating.equals("-NA-")) {
            details.append("Rating: ").append(rating).append(" ★");
        }

        // You can show this in a dialog or new activity
        Toast.makeText(context, details.toString(), Toast.LENGTH_LONG).show();
    }

    public void updateHospitalList(List<HashMap<String, String>> newHospitalList, Location newUserLocation) {
        this.hospitalList = newHospitalList;
        this.userLocation = newUserLocation;
        notifyDataSetChanged();
    }

    public static class HospitalViewHolder extends RecyclerView.ViewHolder {
        TextView tvHospitalName, tvHospitalAddress, tvRating, tvDistance;
        LinearLayout ratingContainer;
        ImageButton btnCall, btnNavigate;

        public HospitalViewHolder(@NonNull View itemView) {
            super(itemView);
            tvHospitalName = itemView.findViewById(R.id.tvHospitalName);
            tvHospitalAddress = itemView.findViewById(R.id.tvHospitalAddress);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvDistance = itemView.findViewById(R.id.tvDistance);
            ratingContainer = itemView.findViewById(R.id.ratingContainer);
            btnCall = itemView.findViewById(R.id.btnCall);
            btnNavigate = itemView.findViewById(R.id.btnNavigate);
        }
    }
}