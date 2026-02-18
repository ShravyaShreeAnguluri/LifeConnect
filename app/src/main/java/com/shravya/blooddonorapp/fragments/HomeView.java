package com.shravya.blooddonorapp.fragments;

import android.app.ProgressDialog;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import com.shravya.blooddonorapp.R;
import com.shravya.blooddonorapp.adapters.BloodRequestAdapter;
import com.shravya.blooddonorapp.viewmodels.CustomUserData;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HomeView extends Fragment {

    private View view;
    private RecyclerView recentPosts;
    private DatabaseReference donor_ref;
    FirebaseAuth mAuth;
    private BloodRequestAdapter restAdapter;
    private List<CustomUserData> postLists;
    private ProgressDialog pd;

    public HomeView() {

    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.home_view_fragment, container, false);
        ImageView liveDot = root.findViewById(R.id.liveDot);
        if (liveDot != null) {
            Animation blink = AnimationUtils.loadAnimation(getContext(), R.anim.blink);
            liveDot.startAnimation(blink);
        }

        recentPosts = (RecyclerView) root.findViewById(R.id.recyleposts);
        recentPosts.setLayoutManager(new LinearLayoutManager(getContext()));

        donor_ref = FirebaseDatabase.getInstance().getReference();
        postLists = new ArrayList<>();

        pd = new ProgressDialog(getActivity());
        pd.setMessage("Loading...");
        pd.setCancelable(true);
        pd.setCanceledOnTouchOutside(false);

        mAuth = FirebaseAuth.getInstance();
        getActivity().setTitle("Blood Point");

        // Updated: Pass context to adapter for new functionality
        restAdapter = new BloodRequestAdapter(postLists, getContext());
        RecyclerView.LayoutManager pmLayout = new LinearLayoutManager(getContext());
        recentPosts.setLayoutManager(pmLayout);
        recentPosts.setItemAnimator(new DefaultItemAnimator());
        recentPosts.addItemDecoration(new DividerItemDecoration(getActivity(), LinearLayoutManager.VERTICAL));
        recentPosts.setAdapter(restAdapter);

        AddPosts();

        Button donateNow = root.findViewById(R.id.btnDonateNowButton);
        donateNow.setOnClickListener(v -> {
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentcontainer, new DonateFragment())
                    .addToBackStack(null)
                    .commit();
        });
        Button searchDonar = root.findViewById(R.id.btnFindDonors);
        searchDonar.setOnClickListener(v -> {
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentcontainer, new SearchDonorFragment())
                    .addToBackStack(null)
                    .commit();
        });
        Button findHospital = root.findViewById(R.id.btnFindHospitals);
        findHospital.setOnClickListener(v -> {
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentcontainer, new NearByHospitalActivity())
                    .addToBackStack(null)
                    .commit();
        });

        return root;
    }

    private void AddPosts() {
        // Updated: Changed from "posts" to "blood_requests" to match new database structure
        Query allposts = donor_ref.child("blood_requests");
        pd.show();

        allposts.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                postLists.clear(); // Clear existing data before adding new

                if (dataSnapshot.exists()) {
                    for (DataSnapshot singlepost : dataSnapshot.getChildren()) {
                        CustomUserData customUserData = singlepost.getValue(CustomUserData.class);
                        if (customUserData != null) {
                            postLists.add(customUserData);
                        }
                    }

                    // Added: Sort by priority (Urgent first, then High, Normal, Low)
                    Collections.sort(postLists, (r1, r2) -> {
                        int priority1 = getPriorityValue(r1.getPriorityLevel());
                        int priority2 = getPriorityValue(r2.getPriorityLevel());

                        if (priority1 != priority2) {
                            return Integer.compare(priority2, priority1); // Higher priority first
                        }

                        // If same priority, sort by posted date (most recent first)
                        if (r1.getPostedDate() != null && r2.getPostedDate() != null) {
                            return r2.getPostedDate().compareTo(r1.getPostedDate());
                        }
                        return 0;
                    });

                    restAdapter.notifyDataSetChanged();
                    pd.dismiss();
                } else {
                    pd.dismiss();
                    Toast.makeText(getActivity(), "No blood requests found!", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                pd.dismiss();
                Log.d("User", databaseError.getMessage());
                Toast.makeText(getActivity(), "Error loading requests: " + databaseError.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Added: Helper method to determine priority value for sorting
    private int getPriorityValue(String priority) {
        if (priority == null) return 0;

        switch (priority.toLowerCase()) {
            case "urgent": return 4;
            case "high": return 3;
            case "normal": return 2;
            case "low": return 1;
            default: return 0;
        }
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    public void onStop() {
        super.onStop();
    }

    @Override
    public void onPause() {
        super.onPause();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }
}