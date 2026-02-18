package com.shravya.blooddonorapp.viewmodels;

import com.google.firebase.database.IgnoreExtraProperties;
import java.util.HashMap;
import java.util.Map;

@IgnoreExtraProperties
public class DonorDataNew {
    private String UID;
    private String Name;
    private String BloodGroup;
    private int Age;
    private int Weight;
    private String Contact;
    private String Address;
    private String LastDonate;
    private boolean Eligible;
    private long timestamp;
    private int totalDonations;

    public DonorDataNew() {
        // Default constructor required for Firebase
        this.timestamp = System.currentTimeMillis();
        this.totalDonations = 0;
    }

    public DonorDataNew(String uid, String name, String bloodGroup, int age, int weight,
                        String contact, String address, String lastDonate, boolean eligible) {
        this.UID = uid;
        this.Name = name;
        this.BloodGroup = bloodGroup;
        this.Age = age;
        this.Weight = weight;
        this.Contact = contact;
        this.Address = address;
        this.LastDonate = lastDonate;
        this.Eligible = eligible;
        this.timestamp = System.currentTimeMillis();
        this.totalDonations = 1; // First donation
    }

    // Getters
    public String getUID() { return UID; }
    public String getName() { return Name; }
    public String getBloodGroup() { return BloodGroup; }
    public int getAge() { return Age; }
    public int getWeight() { return Weight; }
    public String getContact() { return Contact; }
    public String getAddress() { return Address; }
    public String getLastDonate() { return LastDonate; }
    public boolean isEligible() { return Eligible; }
    public long getTimestamp() { return timestamp; }
    public int getTotalDonations() { return totalDonations; }

    // Setters for Firebase
    public void setUID(String UID) { this.UID = UID; }
    public void setName(String name) { this.Name = name; }
    public void setBloodGroup(String bloodGroup) { this.BloodGroup = bloodGroup; }
    public void setAge(int age) { this.Age = age; }
    public void setWeight(int weight) { this.Weight = weight; }
    public void setContact(String contact) { this.Contact = contact; }
    public void setAddress(String address) { this.Address = address; }
    public void setLastDonate(String lastDonate) { this.LastDonate = lastDonate; }
    public void setEligible(boolean eligible) { this.Eligible = eligible; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    public void setTotalDonations(int totalDonations) { this.totalDonations = totalDonations; }

    // Convert to Map for Firebase updates
    public Map<String, Object> toMap() {
        HashMap<String, Object> result = new HashMap<>();
        result.put("UID", UID);
        result.put("Name", Name);
        result.put("BloodGroup", BloodGroup);
        result.put("Age", Age);
        result.put("Weight", Weight);
        result.put("Contact", Contact);
        result.put("Address", Address);
        result.put("LastDonate", LastDonate);
        result.put("Eligible", Eligible);
        result.put("timestamp", timestamp);
        result.put("totalDonations", totalDonations);
        return result;
    }

    @Override
    public String toString() {
        return "DonorDataNew{" +
                "UID='" + UID + '\'' +
                ", Name='" + Name + '\'' +
                ", BloodGroup='" + BloodGroup + '\'' +
                ", Age=" + Age +
                ", Weight=" + Weight +
                ", Contact='" + Contact + '\'' +
                ", Address='" + Address + '\'' +
                ", LastDonate='" + LastDonate + '\'' +
                ", Eligible=" + Eligible +
                ", timestamp=" + timestamp +
                ", totalDonations=" + totalDonations +
                '}';
    }
}