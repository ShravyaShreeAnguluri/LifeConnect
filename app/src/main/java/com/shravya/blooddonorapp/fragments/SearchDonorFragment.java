package com.shravya.blooddonorapp.fragments;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.shravya.blooddonorapp.R;
import com.shravya.blooddonorapp.adapters.SearchDonorAdapter;
import com.shravya.blooddonorapp.viewmodels.DonorDataNew;

import java.util.ArrayList;
import java.util.List;

public class SearchDonorFragment extends Fragment implements SearchDonorAdapter.OnDonorClickListener {

    private static final String TAG = "SearchDonorFragment";

    private View view;

    FirebaseAuth mAuth;
    FirebaseUser fuser;
    FirebaseDatabase fdb;
    DatabaseReference db_ref;

    Spinner bloodgroup, division;
    Button btnsearch;
    ProgressDialog pd;
    List<DonorDataNew> donorItem;
    private TextView headingAvailableDonors;
    private RecyclerView recyclerView;

    private SearchDonorAdapter sdadapter;

    public SearchDonorFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        view = inflater.inflate(R.layout.search_donor_fragment, container, false);

        initializeViews();
        setupFirebase();
        setupRecyclerView();
        setupSearchButton();

        if (getActivity() != null) {
            getActivity().setTitle("Find Blood Donor");
        }

        return view;
    }

    private void initializeViews() {
        pd = new ProgressDialog(getActivity());
        pd.setMessage("Loading...");
        pd.setCancelable(true);
        pd.setCanceledOnTouchOutside(false);

        bloodgroup = view.findViewById(R.id.btngetBloodGroup);
        division = view.findViewById(R.id.btngetDivison);
        btnsearch = view.findViewById(R.id.btnSearch);
        recyclerView = view.findViewById(R.id.showDonorList);
        headingAvailableDonors = view.findViewById(R.id.headingAvailableDonors);
        donorItem = new ArrayList<>();
    }

    private void setupFirebase() {
        mAuth = FirebaseAuth.getInstance();
        fuser = mAuth.getCurrentUser();
        fdb = FirebaseDatabase.getInstance();
        db_ref = fdb.getReference("donors");
    }

    private void setupRecyclerView() {
        sdadapter = new SearchDonorAdapter(donorItem, getContext());
        sdadapter.setOnDonorClickListener(this);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setItemAnimator(new DefaultItemAnimator());
        recyclerView.setAdapter(sdadapter);
    }

    private void setupSearchButton() {
        btnsearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                searchDonors();
            }
        });
    }

    private void searchDonors() {
        if (bloodgroup.getSelectedItem() == null || division.getSelectedItem() == null) {
            Toast.makeText(getActivity(), "Please select blood group and division", Toast.LENGTH_SHORT).show();
            return;
        }

        pd.show();
        donorItem.clear();

        String selectedBloodGroup = bloodgroup.getSelectedItem().toString();
        String selectedDivision = division.getSelectedItem().toString();

        // Search all donors and filter by blood group and division
        db_ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                try {
                    if (dataSnapshot.exists()) {
                        boolean foundDonors = false;

                        for (DataSnapshot donorSnapshot : dataSnapshot.getChildren()) {
                            DonorDataNew donorData = donorSnapshot.getValue(DonorDataNew.class);

                            if (donorData != null) {
                                // Filter by blood group and location
                                boolean bloodGroupMatch = selectedBloodGroup.equals("All") ||
                                        (donorData.getBloodGroup() != null &&
                                                donorData.getBloodGroup().equalsIgnoreCase(selectedBloodGroup));

                                boolean locationMatch = selectedDivision.equals("All") ||
                                        (donorData.getAddress() != null &&
                                                donorData.getAddress().toLowerCase().contains(selectedDivision.toLowerCase()));

                                if (bloodGroupMatch && locationMatch && donorData.isEligible()) {
                                    donorItem.add(donorData);
                                    foundDonors = true;
                                }
                            }
                        }

                        if (foundDonors) {
                            headingAvailableDonors.setVisibility(View.VISIBLE); // Show heading
                            sdadapter.notifyDataSetChanged();
                            Toast.makeText(getActivity(), "Found " + donorItem.size() + " donors",
                                    Toast.LENGTH_SHORT).show();
                        } else {
                            headingAvailableDonors.setVisibility(View.GONE); // Hide heading
                            Toast.makeText(getActivity(), "No eligible donors found for the selected criteria",
                                    Toast.LENGTH_LONG).show();
                        }
                    } else {
                        headingAvailableDonors.setVisibility(View.GONE); // Hide heading
                        Toast.makeText(getActivity(), "No donors found in database",
                                Toast.LENGTH_LONG).show();
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error processing donor data: ", e);
                    headingAvailableDonors.setVisibility(View.GONE); // Hide heading on error
                    Toast.makeText(getActivity(), "Error loading donors: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                } finally {
                    pd.dismiss();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e(TAG, "Database error: " + databaseError.getMessage());
                Toast.makeText(getActivity(), "Database error: " + databaseError.getMessage(),
                        Toast.LENGTH_SHORT).show();
                pd.dismiss();
            }
        });
    }

    // Implement SearchDonorAdapter.OnDonorClickListener methods
    @Override
    public void onDonorClick(DonorDataNew donor) {
        // Handle general donor click
        Toast.makeText(getContext(), "Donor: " + donor.getName(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onCallClick(DonorDataNew donor) {
        // Handle call button click
        if (donor.getContact() != null && !donor.getContact().isEmpty()) {
            try {
                Intent callIntent = new Intent(Intent.ACTION_CALL);
                callIntent.setData(Uri.parse("tel:" + donor.getContact()));
                startActivity(callIntent);
            } catch (SecurityException e) {
                // If permission not granted, show dial intent instead
                Intent dialIntent = new Intent(Intent.ACTION_DIAL);
                dialIntent.setData(Uri.parse("tel:" + donor.getContact()));
                startActivity(dialIntent);
            } catch (Exception e) {
                Toast.makeText(getContext(), "Unable to make call", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(getContext(), "Contact number not available", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onMessageClick(DonorDataNew donor) {
        // Handle message button click
        if (donor.getContact() != null && !donor.getContact().isEmpty()) {
            try {
                Intent smsIntent = new Intent(Intent.ACTION_SENDTO);
                smsIntent.setData(Uri.parse("smsto:" + donor.getContact()));
                smsIntent.putExtra("sms_body", "Hello " + donor.getName() +
                        ", I need " + donor.getBloodGroup() +
                        " blood. Can you help?");
                startActivity(smsIntent);
            } catch (Exception e) {
                Toast.makeText(getContext(), "Unable to send message", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(getContext(), "Contact number not available", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (pd != null && pd.isShowing()) {
            pd.dismiss();
        }
    }
}