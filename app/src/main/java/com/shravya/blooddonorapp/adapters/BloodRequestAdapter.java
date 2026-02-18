package com.shravya.blooddonorapp.adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.ContextCompat;
import android.graphics.drawable.Drawable;
import android.util.Log;

import com.shravya.blooddonorapp.R;
import com.shravya.blooddonorapp.viewmodels.CustomUserData;

import java.util.List;

public class BloodRequestAdapter extends RecyclerView.Adapter<BloodRequestAdapter.RequestHolder> {

    private List<CustomUserData> requestList;
    private Context context;

    public class RequestHolder extends RecyclerView.ViewHolder {
        TextView bloodGroup, hospitalName, location, neededBy, unitsRequired,
                patientDetails, priorityLevel;
        Button btnRespond, btnShare;

        public RequestHolder(@NonNull View itemView) {
            super(itemView);
            bloodGroup = itemView.findViewById(R.id.targetBG);
            hospitalName = itemView.findViewById(R.id.hospitalName);
            location = itemView.findViewById(R.id.reqstLocation);
            neededBy = itemView.findViewById(R.id.neededBy);
            unitsRequired = itemView.findViewById(R.id.unitsRequired);
            patientDetails = itemView.findViewById(R.id.patientDetails);
            priorityLevel = itemView.findViewById(R.id.priorityLevel);
            btnRespond = itemView.findViewById(R.id.btnRespond);
            btnShare = itemView.findViewById(R.id.btnShare);
        }
    }

    public BloodRequestAdapter(List<CustomUserData> requestList, Context context) {
        this.requestList = requestList;
        this.context = context;
    }

    @Override
    public RequestHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View listItem = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.request_list_item, viewGroup, false);
        return new RequestHolder(listItem);
    }

    @Override
    public void onBindViewHolder(RequestHolder holder, int position) {
        CustomUserData request = requestList.get(position);

        // Set blood group
        if (request.getBloodGroup() != null) {
            holder.bloodGroup.setText(request.getBloodGroup());
        }

        // Set hospital name
        if (request.getHospitalName() != null) {
            holder.hospitalName.setText(request.getHospitalName());
        }

        // Set location
        if (request.getLocation() != null) {
            holder.location.setText(request.getLocation());
        }

        // Set needed by date and time
        holder.neededBy.setText(request.getNeededByFormatted());

        // Set units required
        holder.unitsRequired.setText(request.getUnitsRequiredFormatted());

        // Set patient details
        if (request.getPatientDetails() != null) {
            holder.patientDetails.setText(request.getPatientDetails());
        }

        // Set priority level and its background color
        if (request.getPriorityLevel() != null) {
            holder.priorityLevel.setText(request.getPriorityLevel().toUpperCase());
            setPriorityBackground(holder.priorityLevel, request.getPriorityLevel());
        }

        try {
            // Set Share button icon
            Drawable shareIcon = ContextCompat.getDrawable(context, R.drawable.ic_share);
            if (shareIcon != null) {
                shareIcon.setBounds(0, 0, 48, 48); // Set icon size
                holder.btnShare.setCompoundDrawables(shareIcon, null, null, null);
                holder.btnShare.setCompoundDrawablePadding(16);
            }

            // Set Respond button icon
            Drawable respondIcon = ContextCompat.getDrawable(context, R.drawable.ic_heart_hand);
            if (respondIcon != null) {
                respondIcon.setBounds(0, 0, 48, 48); // Set icon size
                holder.btnRespond.setCompoundDrawables(respondIcon, null, null, null);
                holder.btnRespond.setCompoundDrawablePadding(16);
            }
        } catch (Exception e) {
            Log.e("BloodRequestAdapter", "Error setting button icons: " + e.getMessage());
        }

        // Set up Respond button click
        holder.btnRespond.setOnClickListener(v -> {
            // Create intent to open phone dialer or messaging app
            showRespondOptions(request);
        });

        // Set up Share button click
        holder.btnShare.setOnClickListener(v -> {
            shareRequest(request);
        });
    }

    private void setPriorityBackground(TextView priorityView, String priority) {
        switch (priority.toLowerCase()) {
            case "urgent":
                priorityView.setBackgroundResource(R.drawable.priority_urgent_bg);
                priorityView.setTextColor(Color.WHITE);
                break;
            case "high":
                priorityView.setBackgroundResource(R.drawable.priority_high_bg);
                priorityView.setTextColor(Color.WHITE);
                break;
            case "normal":
                priorityView.setBackgroundResource(R.drawable.priority_normal_bg);
                priorityView.setTextColor(Color.WHITE);
                break;
            case "low":
                priorityView.setBackgroundResource(R.drawable.priority_low_bg);
                priorityView.setTextColor(Color.WHITE);
                break;
            default:
                priorityView.setBackgroundResource(R.drawable.priority_normal_bg);
                priorityView.setTextColor(Color.WHITE);
                break;
        }
    }

    // Update the showRespondOptions method in BloodRequestAdapter.java
    private void showRespondOptions(CustomUserData request) {
        if (request.getContactNumber() != null && !request.getContactNumber().isEmpty()) {
            // Create intent to open phone dialer
            Intent callIntent = new Intent(Intent.ACTION_DIAL);
            callIntent.setData(Uri.parse("tel:" + request.getContactNumber()));

            if (callIntent.resolveActivity(context.getPackageManager()) != null) {
                context.startActivity(callIntent);
            } else {
                Toast.makeText(context, "No phone app available", Toast.LENGTH_SHORT).show();
            }
        } else {
            // Fallback message if no contact number
            String message = "Contact information not available for this request.\n\n" +
                    "Hospital: " + request.getHospitalName() + "\n" +
                    "Location: " + request.getLocation() + "\n" +
                    "Blood Group: " + request.getBloodGroup() + "\n\n" +
                    "Please contact the hospital directly.";

            Toast.makeText(context, message, Toast.LENGTH_LONG).show();
        }
    }


    private void shareRequest(CustomUserData request) {
        String shareText = "🆘 URGENT BLOOD DONATION REQUEST 🆘\n\n" +
                "Blood Group: " + request.getBloodGroup() + "\n" +
                "Hospital: " + request.getHospitalName() + "\n" +
                "Location: " + request.getLocation() + "\n" +
                "Needed By: " + request.getNeededByDate() + " " + request.getNeededByTime() + "\n" +
                "Units Required: " + request.getUnitsRequired() + "\n" +
                "Priority: " + request.getPriorityLevel() + "\n";
        if (request.getContactNumber() != null && !request.getContactNumber().isEmpty()) {
            shareText += "Contact: " + request.getContactNumber() + "\n";
        }

        shareText += "\nPatient Details: " + request.getPatientDetails() + "\n\n" +
                "Please share this with potential donors. Every share can save a life! 🙏\n\n" +
                "#BloodDonation #SaveLives #BloodDonor";

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Urgent Blood Donation Request - " + request.getBloodGroup());

        context.startActivity(Intent.createChooser(shareIntent, "Share Blood Request"));
    }

    @Override
    public int getItemCount() {
        return requestList.size();
    }

    // Method to update the list when new data is available
    public void updateRequests(List<CustomUserData> newRequests) {
        this.requestList.clear();
        this.requestList.addAll(newRequests);
        notifyDataSetChanged();
    }

    // Method to add a single request
    public void addRequest(CustomUserData request) {
        this.requestList.add(0, request); // Add to beginning of list
        notifyItemInserted(0);
    }
}