package com.shravya.blooddonorapp.viewmodels;

import android.os.AsyncTask;
import android.util.Log;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;
import com.shravya.blooddonorapp.fragments.NearByHospitalActivity;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;

public class GetNearbyPlacesDataWithList extends AsyncTask<Object, String, String> {
    private String osmData;
    private GoogleMap mMap;
    private String url;
    private NearByHospitalActivity activityReference;
    private static final String TAG = "NearbyPlacesDataList";

    @Override
    protected String doInBackground(Object... objects) {
        try {
            mMap = (GoogleMap) objects[0];
            url = (String) objects[1];
            activityReference = (NearByHospitalActivity) objects[2];

            DownloadUrl downloadUrl = new DownloadUrl();
            osmData = downloadUrl.readUrl(url);
            Log.d(TAG, "Data downloaded successfully, length: " + (osmData != null ? osmData.length() : 0));
        } catch (IOException e) {
            Log.e(TAG, "Error downloading data: " + e.getMessage());
        }
        return osmData;
    }

    @Override
    protected void onPostExecute(String result) {
        Log.d(TAG, "onPostExecute called with result: " + (result != null ? "Data received" : "No data"));
        if (result != null && !result.isEmpty()) {
            List<HashMap<String, String>> nearbyPlaceList;
            DataParser parser = new DataParser();
            nearbyPlaceList = parser.parse(result);

            if (nearbyPlaceList != null && !nearbyPlaceList.isEmpty()) {
                Log.d(TAG, "Parsed " + nearbyPlaceList.size() + " hospitals from Overpass API");

                // ✅ Show hospitals on the map
                showNearbyPlaces(nearbyPlaceList);

                // ✅ Update hospital list in the activity
                if (activityReference != null) {
                    activityReference.updateHospitalList(nearbyPlaceList);
                }
            } else {
                Log.d(TAG, "No hospitals found after parsing");
                if (activityReference != null) {
                    activityReference.updateHospitalList(null);
                }
            }
        } else {
            Log.d(TAG, "No data received from Overpass API");
            if (activityReference != null) {
                activityReference.updateHospitalList(null);
            }
        }
    }

    private void showNearbyPlaces(List<HashMap<String, String>> nearbyPlaces) {
        if (nearbyPlaces == null || nearbyPlaces.isEmpty() || mMap == null) {
            Log.d(TAG, "No nearby places found or map is null");
            return;
        }

        Log.d(TAG, "Displaying " + nearbyPlaces.size() + " hospital markers");

        // Build bounds so all markers fit in screen
        LatLngBounds.Builder boundsBuilder = new LatLngBounds.Builder();
        int validPlaces = 0;

        for (HashMap<String, String> place : nearbyPlaces) {
            try {
                String placeName = place.get("place_name");
                String vicinity = place.get("vicinity");
                String latStr = place.get("lat");
                String lngStr = place.get("lng");

                if (latStr == null || lngStr == null || latStr.isEmpty() || lngStr.isEmpty()) {
                    Log.w(TAG, "Invalid coordinates for place: " + placeName);
                    continue;
                }

                double lat = Double.parseDouble(latStr);
                double lng = Double.parseDouble(lngStr);
                LatLng latLng = new LatLng(lat, lng);

                // Marker options
                MarkerOptions markerOptions = new MarkerOptions()
                        .position(latLng)
                        .title(placeName != null ? placeName : "Hospital")
                        .snippet(vicinity != null ? vicinity : "Address not available")
                        .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED));

                mMap.addMarker(markerOptions);
                boundsBuilder.include(latLng);
                validPlaces++;

                Log.d(TAG, "Added marker: " + placeName + " at " + lat + "," + lng);
            } catch (Exception e) {
                Log.e(TAG, "Error adding marker: " + e.getMessage());
            }
        }

        // Zoom to show all hospitals
        if (validPlaces > 0) {
            try {
                LatLngBounds bounds = boundsBuilder.build();
                int padding = 200;
                mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, padding));
                Log.d(TAG, "Camera adjusted to show " + validPlaces + " hospitals");
            } catch (Exception e) {
                Log.e(TAG, "Error adjusting camera bounds: " + e.getMessage());
                mMap.animateCamera(CameraUpdateFactory.zoomTo(14f));
            }
        } else {
            Log.d(TAG, "No valid hospitals to display on map");
        }
    }
}
