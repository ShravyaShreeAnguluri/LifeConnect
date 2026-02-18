package com.shravya.blooddonorapp.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.shravya.blooddonorapp.R;
import com.shravya.blooddonorapp.viewmodels.DonorDataNew;
import java.util.List;

public class SearchDonorAdapter extends RecyclerView.Adapter<SearchDonorAdapter.PostHolder> {
    private List<DonorDataNew> donorList;
    private Context context;
    private OnDonorClickListener onDonorClickListener;

    public interface OnDonorClickListener {
        void onDonorClick(DonorDataNew donor);
        void onCallClick(DonorDataNew donor);
        void onMessageClick(DonorDataNew donor);
    }

    public SearchDonorAdapter(List<DonorDataNew> donorList, Context context) {
        this.donorList = donorList;
        this.context = context;
    }

    public void setOnDonorClickListener(OnDonorClickListener listener) {
        this.onDonorClickListener = listener;
    }

    public static class PostHolder extends RecyclerView.ViewHolder {
        TextView donorName, donorAddress, donorContact, lastdonate, bloodType, availability;
        Button btnCallNow, btnMessage;

        public PostHolder(@NonNull View itemView) {
            super(itemView);
            donorName = itemView.findViewById(R.id.donorName);
            donorContact = itemView.findViewById(R.id.donorContact);
            donorAddress = itemView.findViewById(R.id.donorAddress);
            lastdonate = itemView.findViewById(R.id.lastdonate);
            bloodType = itemView.findViewById(R.id.bloodType);
            availability = itemView.findViewById(R.id.availability);
            btnCallNow = itemView.findViewById(R.id.btnCallNow);
            btnMessage = itemView.findViewById(R.id.btnMessage);
        }
    }

    @Override
    @NonNull
    public PostHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.search_donor_item, parent, false);
        return new PostHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PostHolder holder, int position) {
        DonorDataNew donor = donorList.get(position);

        if (donor != null) {
            // Set donor information with null checks
            if (holder.donorName != null) {
                holder.donorName.setText(donor.getName() != null ? donor.getName() : "N/A");
            }

            if (holder.donorContact != null) {
                holder.donorContact.setText(donor.getContact() != null ? donor.getContact() : "N/A");
            }

            if (holder.donorAddress != null) {
                holder.donorAddress.setText(donor.getAddress() != null ? donor.getAddress() : "N/A");
            }

            if (holder.bloodType != null) {
                holder.bloodType.setText(donor.getBloodGroup() != null ? donor.getBloodGroup() : "N/A");
            }

            if (holder.lastdonate != null) {
                String lastDonationText = "Last donated: " +
                        (donor.getLastDonate() != null ? donor.getLastDonate() : "Never");
                holder.lastdonate.setText(lastDonationText);
            }

            if (holder.availability != null) {
                // Set availability status based on eligibility
                if (donor.isEligible()) {
                    holder.availability.setText("Available for donation");
                    holder.availability.setTextColor(Color.parseColor("#4CAF50"));
                } else {
                    holder.availability.setText("Not available");
                    holder.availability.setTextColor(Color.parseColor("#F44336"));
                }
            }

            // Button click listeners with null checks
            if (holder.btnCallNow != null) {
                holder.btnCallNow.setOnClickListener(v -> {
                    if (onDonorClickListener != null) {
                        onDonorClickListener.onCallClick(donor);
                    }
                });
            }

            if (holder.btnMessage != null) {
                holder.btnMessage.setOnClickListener(v -> {
                    if (onDonorClickListener != null) {
                        onDonorClickListener.onMessageClick(donor);
                    }
                });
            }

            // Item click listener
            holder.itemView.setOnClickListener(v -> {
                if (onDonorClickListener != null) {
                    onDonorClickListener.onDonorClick(donor);
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return donorList != null ? donorList.size() : 0;
    }

    // Method to update the list
    public void updateDonorList(List<DonorDataNew> newList) {
        this.donorList = newList;
        notifyDataSetChanged();
    }

    // Method to filter by blood group
    public void filterByBloodGroup(String bloodGroup) {
        // Implementation for filtering (you can add this based on your needs)
    }
}