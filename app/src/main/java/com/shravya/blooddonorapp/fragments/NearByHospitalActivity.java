package com.shravya.blooddonorapp.fragments;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.shravya.blooddonorapp.R;
import com.shravya.blooddonorapp.adapters.HospitalAdapter;
import com.shravya.blooddonorapp.viewmodels.GetNearbyPlacesDataWithList;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

public class NearByHospitalActivity extends Fragment implements OnMapReadyCallback {

    private GoogleMap mMap;
    private View view;
    private Marker currentLocationMarker = null;
    private static final int PERMISSION_REQUEST = 99;
    private int PROXIMITY_RADIUS = 10000; // 10 km
    private FusedLocationProviderClient fusedLocationProviderClient;
    private boolean mapReady = false;
    private Location currentLocation = null;
    private LocationCallback locationCallback;
    private LocationRequest locationRequest;
    private static final String TAG = "NearByHospitalActivity";

    // UI Components
    private Button btnShowMap, btnShowList;
    private RelativeLayout mapContainer;
    private LinearLayout listContainer, emptyStateContainer;
    private RecyclerView hospitalsRecyclerView;
    private TextView tvLocationInfo;
    private HospitalAdapter hospitalAdapter;
    private List<HashMap<String, String>> hospitalList;
    private boolean isMapViewActive = true;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.near_by_hospitals, container, false);
        if (getActivity() != null) {
            getActivity().setTitle("Nearest hospitals");
        }
        return view;
    }

    @Override
    public void onViewCreated(@NonNull final View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initializeViews();
        hospitalList = new ArrayList<>();
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(requireActivity());

        createLocationRequest();
        createLocationCallback();

        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.gMap);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        } else {
            Toast.makeText(getActivity(), "MapFragment is null", Toast.LENGTH_LONG).show();
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!checkLocationPermission()) {
                requestLocationPermission();
            } else {
                startLocationUpdates();
            }
        } else {
            startLocationUpdates();
        }

        setupViewToggle();
        setupRecyclerView();
    }

    private void initializeViews() {
        btnShowMap = view.findViewById(R.id.btnShowMap);
        btnShowList = view.findViewById(R.id.btnShowList);
        mapContainer = view.findViewById(R.id.mapContainer);
        listContainer = view.findViewById(R.id.listContainer);
        hospitalsRecyclerView = view.findViewById(R.id.hospitalsRecyclerView);
        tvLocationInfo = view.findViewById(R.id.tvLocationInfo);
        emptyStateContainer = view.findViewById(R.id.emptyStateContainer);
    }

    private void setupViewToggle() {
        btnShowMap.setOnClickListener(v -> showMapView());
        btnShowList.setOnClickListener(v -> showListView());
    }

    private void setupRecyclerView() {
        hospitalAdapter = new HospitalAdapter(getContext(), hospitalList, currentLocation);
        hospitalsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        hospitalsRecyclerView.setAdapter(hospitalAdapter);
    }

    private void showMapView() {
        isMapViewActive = true;
        mapContainer.setVisibility(View.VISIBLE);
        listContainer.setVisibility(View.GONE);
    }

    private void showListView() {
        isMapViewActive = false;
        mapContainer.setVisibility(View.GONE);
        listContainer.setVisibility(View.VISIBLE);
        updateListView();
    }

    private void updateListView() {
        if (currentLocation != null) {
            String locationText = String.format("Near your location (%.1f km radius)", PROXIMITY_RADIUS / 1000.0);
            tvLocationInfo.setText(locationText);
        } else {
            tvLocationInfo.setText("Finding your location...");
        }

        if (hospitalList.isEmpty()) {
            hospitalsRecyclerView.setVisibility(View.GONE);
            emptyStateContainer.setVisibility(View.VISIBLE);
        } else {
            hospitalsRecyclerView.setVisibility(View.VISIBLE);
            emptyStateContainer.setVisibility(View.GONE);
            hospitalAdapter.updateHospitalList(hospitalList, currentLocation);
        }
    }

    private void createLocationRequest() {
        locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 10000)
                .setMinUpdateIntervalMillis(5000)
                .setMaxUpdateDelayMillis(15000)
                .build();
    }

    private void createLocationCallback() {
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                if (locationResult == null) return;
                for (Location location : locationResult.getLocations()) {
                    if (location != null) {
                        currentLocation = location;
                        if (mapReady) {
                            showCurrentLocationAndHospitals();
                            stopLocationUpdates();
                        }
                        if (!isMapViewActive) {
                            updateListView();
                        }
                        break;
                    }
                }
            }
        };
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mapReady = true;

        if (ContextCompat.checkSelfPermission(requireActivity(),
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            try {
                mMap.setMyLocationEnabled(true);
                mMap.getUiSettings().setZoomControlsEnabled(true);
            } catch (SecurityException e) {
                Log.e(TAG, "Security exception: " + e.getMessage());
            }

            if (currentLocation != null) {
                showCurrentLocationAndHospitals();
            } else {
                getLastKnownLocation();
            }
        }
    }

    private void getLastKnownLocation() {
        if (ActivityCompat.checkSelfPermission(requireActivity(),
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) return;

        fusedLocationProviderClient.getLastLocation()
                .addOnSuccessListener(requireActivity(), location -> {
                    if (location != null) {
                        currentLocation = location;
                        if (mapReady) {
                            showCurrentLocationAndHospitals();
                        }
                        updateListView();
                    } else {
                        startLocationUpdates();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getActivity(), "Failed to get location", Toast.LENGTH_SHORT).show();
                });
    }

    private void startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(requireActivity(),
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) return;
        fusedLocationProviderClient.requestLocationUpdates(locationRequest, locationCallback, getMainLooper());
    }

    private void stopLocationUpdates() {
        fusedLocationProviderClient.removeLocationUpdates(locationCallback);
    }

    private void showCurrentLocationAndHospitals() {
        if (mMap != null && currentLocation != null) {
            LatLng currentLatLng = new LatLng(currentLocation.getLatitude(), currentLocation.getLongitude());
            if (currentLocationMarker != null) {
                currentLocationMarker.remove();
            }
            MarkerOptions markerOptions = new MarkerOptions()
                    .position(currentLatLng)
                    .title("You are here")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE));
            currentLocationMarker = mMap.addMarker(markerOptions);
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15));

            showNearbyHospitals(currentLocation.getLatitude(), currentLocation.getLongitude());
        }
    }

    private void showNearbyHospitals(double latitude, double longitude) {
        Object[] dataTransfer = new Object[3];
        GetNearbyPlacesDataWithList getNearbyPlacesData = new GetNearbyPlacesDataWithList();
        String url = getUrl(latitude, longitude, "hospital");
        dataTransfer[0] = mMap;
        dataTransfer[1] = url;
        dataTransfer[2] = this;
        getNearbyPlacesData.execute(dataTransfer);
    }

    // ✅ Build Overpass API URL
    private String getUrl(double latitude, double longitude, String nearbyPlace) {
        return "https://overpass-api.de/api/interpreter?data=[out:json];" +
                "node[amenity=" + nearbyPlace + "](around:" + PROXIMITY_RADIUS + "," +
                latitude + "," + longitude + ");out;";
    }

    public void updateHospitalList(List<HashMap<String, String>> hospitals) {
        hospitalList.clear();
        if (hospitals != null && !hospitals.isEmpty()) {
            hospitalList.addAll(hospitals);
        }

        if (!isMapViewActive) {
            updateListView();
        }

        sortHospitalsByDistance();

        if (hospitals == null || hospitals.isEmpty()) {
            Toast.makeText(getContext(), "No hospitals found nearby", Toast.LENGTH_LONG).show();
            emptyStateContainer.setVisibility(View.VISIBLE);
            hospitalsRecyclerView.setVisibility(View.GONE);
        } else {
            emptyStateContainer.setVisibility(View.GONE);
            hospitalsRecyclerView.setVisibility(View.VISIBLE);
        }
    }

    private void sortHospitalsByDistance() {
        if (currentLocation != null && hospitalList != null && !hospitalList.isEmpty()) {
            Collections.sort(hospitalList, new Comparator<HashMap<String, String>>() {
                @Override
                public int compare(HashMap<String, String> h1, HashMap<String, String> h2) {
                    try {
                        double lat1 = Double.parseDouble(h1.get("lat"));
                        double lng1 = Double.parseDouble(h1.get("lng"));
                        double lat2 = Double.parseDouble(h2.get("lat"));
                        double lng2 = Double.parseDouble(h2.get("lng"));

                        Location loc1 = new Location("hospital1");
                        loc1.setLatitude(lat1);
                        loc1.setLongitude(lng1);

                        Location loc2 = new Location("hospital2");
                        loc2.setLatitude(lat2);
                        loc2.setLongitude(lng2);

                        float distance1 = currentLocation.distanceTo(loc1);
                        float distance2 = currentLocation.distanceTo(loc2);

                        return Float.compare(distance1, distance2);
                    } catch (NumberFormatException e) {
                        return 0;
                    }
                }
            });
        }
    }

    public boolean checkLocationPermission() {
        return ContextCompat.checkSelfPermission(requireActivity(),
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestLocationPermission() {
        ActivityCompat.requestPermissions(requireActivity(),
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION},
                PERMISSION_REQUEST);
    }

    @Override
    public void onPause() {
        super.onPause();
        stopLocationUpdates();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (checkLocationPermission() && currentLocation == null) {
            startLocationUpdates();
        }
    }

    private android.os.Looper getMainLooper() {
        return android.os.Looper.getMainLooper();
    }
}
