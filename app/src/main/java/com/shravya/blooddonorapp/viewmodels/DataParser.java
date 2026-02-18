package com.shravya.blooddonorapp.viewmodels;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Parses Overpass (OpenStreetMap) API JSON for hospitals.
 */
public class DataParser {
    private static final String TAG = "DataParser";

    public List<HashMap<String, String>> parse(String jsonData) {
        List<HashMap<String, String>> placesList = new ArrayList<>();

        try {
            JSONObject jsonObject = new JSONObject(jsonData);
            JSONArray elementsArray = jsonObject.getJSONArray("elements");

            for (int i = 0; i < elementsArray.length(); i++) {
                JSONObject placeJson = elementsArray.getJSONObject(i);
                HashMap<String, String> placeMap = new HashMap<>();

                // Coordinates
                double lat = placeJson.getDouble("lat");
                double lon = placeJson.getDouble("lon");

                String name = "Hospital";
                String address = "Address not available";

                if (placeJson.has("tags")) {
                    JSONObject tags = placeJson.getJSONObject("tags");
                    if (tags.has("name")) {
                        name = tags.getString("name");
                    }
                    if (tags.has("addr:street")) {
                        address = tags.getString("addr:street");
                    } else if (tags.has("addr:full")) {
                        address = tags.getString("addr:full");
                    }
                }

                placeMap.put("place_name", name);
                placeMap.put("vicinity", address);
                placeMap.put("lat", String.valueOf(lat));
                placeMap.put("lng", String.valueOf(lon));
                placeMap.put("rating", "-NA-"); // OSM has no ratings

                placesList.add(placeMap);
            }
        } catch (JSONException e) {
            Log.e(TAG, "Error parsing Overpass API response: " + e.getMessage());
        }

        return placesList;
    }
}
