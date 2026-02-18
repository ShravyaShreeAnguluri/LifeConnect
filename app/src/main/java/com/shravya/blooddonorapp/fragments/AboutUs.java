package com.shravya.blooddonorapp.fragments;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import com.shravya.blooddonorapp.R;

public class AboutUs extends Fragment {

    private Button btnFindDonors;
    private Button btnRequestBlood;
    private Button btnGetStarted;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.aboutus, container, false);
        getActivity().setTitle("About BloodPoint");

        initViews(view);
        setupClickListeners();
        Button donateNow = view.findViewById(R.id.btn_request_blood);
        donateNow.setOnClickListener(v -> {
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentcontainer, new DonateFragment())
                    .addToBackStack(null)
                    .commit();
        });
        Button searchDonar = view.findViewById(R.id.btn_find_donors);
        searchDonar.setOnClickListener(v -> {
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentcontainer, new SearchDonorFragment())
                    .addToBackStack(null)
                    .commit();
        });
        Button getStarted = view.findViewById(R.id.btn_get_started);
        getStarted.setOnClickListener(v -> {
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentcontainer, new HomeView())
                    .addToBackStack(null)
                    .commit();
        });

        return view;
    }

    private void initViews(View view) {
        btnFindDonors = view.findViewById(R.id.btn_find_donors);
        btnRequestBlood = view.findViewById(R.id.btn_request_blood);
        btnGetStarted = view.findViewById(R.id.btn_get_started);
    }

    private void setupClickListeners() {
        btnFindDonors.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate to find donors screen
                // Replace with your actual navigation logic
                Toast.makeText(getContext(), "Navigating to Find Donors", Toast.LENGTH_SHORT).show();
                // Example: findNavController().navigate(R.id.action_aboutUs_to_findDonors);
            }
        });

        btnRequestBlood.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate to blood request screen
                // Replace with your actual navigation logic
                Toast.makeText(getContext(), "Navigating to Blood Request", Toast.LENGTH_SHORT).show();
                // Example: findNavController().navigate(R.id.action_aboutUs_to_requestBlood);
            }
        });

        btnGetStarted.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate to registration or main screen
                // Replace with your actual navigation logic
                Toast.makeText(getContext(), "Getting Started!", Toast.LENGTH_SHORT).show();
                // Example: startActivity(new Intent(getContext(), RegistrationActivity.class));
            }
        });
    }
}