package com.shravya.blooddonorapp.viewmodels;

import android.os.AsyncTask;
import android.util.Log;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;

public class GetNearbyPlacesData extends AsyncTask<Object, String, String> {
    private String googlePlacesData;
    private GoogleMap mMap;
    private String url;
    private static final String TAG = "GetNearbyPlacesData";

    @Override
    protected String doInBackground(Object... objects) {
        try {
            Log.d(TAG, "Starting background task...");
            mMap = (GoogleMap) objects[0];
            url = (String) objects[1];
            DownloadUrl downloadUrl = new DownloadUrl();
            googlePlacesData = downloadUrl.readUrl(url);
            Log.d(TAG, "Data downloaded successfully, length: " + (googlePlacesData != null ? googlePlacesData.length() : 0));
        } catch (IOException e) {
            Log.e(TAG, "Error downloading data: " + e.getMessage());
            e.printStackTrace();
        }
        return googlePlacesData;
    }

    @Override
    protected void onPostExecute(String result) {
        Log.d(TAG, "onPostExecute called with result: " + (result != null ? "Data received" : "No data"));

        if (result != null && !result.isEmpty()) {
            List<HashMap<String, String>> nearbyPlaceList;
            DataParser parser = new DataParser();
            nearbyPlaceList = parser.parse(result);

            if (nearbyPlaceList != null && !nearbyPlaceList.isEmpty()) {
                Log.d(TAG, "Parsed " + nearbyPlaceList.size() + " places");
                showNearbyPlaces(nearbyPlaceList);
            } else {
                Log.d(TAG, "No places found after parsing");
            }
        } else {
            Log.d(TAG, "No data received from API");
        }
    }

    private void showNearbyPlaces(List<HashMap<String, String>> nearbyPlaces) {
        if (nearbyPlaces == null || nearbyPlaces.isEmpty()) {
            Log.d(TAG, "No nearby places found");
            return;
        }

        Log.d(TAG, "Displaying " + nearbyPlaces.size() + " nearby places");

        // Builder for bounds to show all markers
        LatLngBounds.Builder boundsBuilder = new LatLngBounds.Builder();
        int validPlaces = 0;

        for (int i = 0; i < nearbyPlaces.size(); i++) {
            try {
                HashMap<String, String> googlePlace = nearbyPlaces.get(i);
                String placeName = googlePlace.get("place_name");
                String vicinity = googlePlace.get("vicinity");
                String rating = googlePlace.get("rating");
                String latStr = googlePlace.get("lat");
                String lngStr = googlePlace.get("lng");

                if (latStr == null || lngStr == null || latStr.isEmpty() || lngStr.isEmpty()) {
                    Log.w(TAG, "Invalid coordinates for place: " + placeName);
                    continue;
                }

                double lat = Double.parseDouble(latStr);
                double lng = Double.parseDouble(lngStr);
                LatLng latLng = new LatLng(lat, lng);

                // Create marker
                MarkerOptions markerOptions = new MarkerOptions();
                markerOptions.position(latLng);

                // Create detailed title with rating
                String title = placeName != null && !placeName.equals("-NA-") ? placeName : "Hospital";
                if (rating != null && !rating.equals("0") && !rating.equals("-NA-")) {
                    try {
                        double ratingValue = Double.parseDouble(rating);
                        title += " ★" + String.format("%.1f", ratingValue);
                    } catch (NumberFormatException e) {
                        // Ignore rating if not parseable
                    }
                }

                // Create snippet
                String snippet = vicinity != null && !vicinity.equals("-NA-") ? vicinity : "Hospital";

                markerOptions.title(title);
                markerOptions.snippet(snippet);
                markerOptions.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED));

                mMap.addMarker(markerOptions);
                boundsBuilder.include(latLng);
                validPlaces++;

                Log.d(TAG, "Added marker: " + title + " at " + lat + "," + lng);

            } catch (NumberFormatException e) {
                Log.e(TAG, "Error parsing coordinates for place " + i + ": " + e.getMessage());
            } catch (Exception e) {
                Log.e(TAG, "Error adding marker for place " + i + ": " + e.getMessage());
            }
        }

        // Adjust camera to show all markers
        if (validPlaces > 0) {
            try {
                LatLngBounds bounds = boundsBuilder.build();
                int padding = 200; // padding in pixels
                mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, padding));
                Log.d(TAG, "Camera adjusted to show " + validPlaces + " hospital markers");
            } catch (Exception e) {
                Log.e(TAG, "Error adjusting camera bounds: " + e.getMessage());
                // Fallback to just zoom to a reasonable level
                try {
                    mMap.animateCamera(CameraUpdateFactory.zoomTo(14f));
                } catch (Exception ex) {
                    Log.e(TAG, "Error with fallback zoom: " + ex.getMessage());
                }
            }
        } else {
            Log.d(TAG, "No valid places to display");
        }
    }
}