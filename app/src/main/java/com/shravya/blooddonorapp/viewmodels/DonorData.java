package com.shravya.blooddonorapp.viewmodels;

public class DonorData {

    private int TotalDonate;
    private String LastDonate, Name, Contact, UID, Address;

    public DonorData() {
        // Default constructor required for Firebase
    }

    public DonorData(int totalDonate, String lastDonate, String name, String contact, String address, String uid) {
        this.TotalDonate = totalDonate;
        this.LastDonate = lastDonate;
        this.Name = name;
        this.Contact = contact;
        this.UID = uid;
        this.Address = address;
    }

    public int getTotalDonate() {
        return TotalDonate;
    }

    public void setTotalDonate(int totalDonate) {
        this.TotalDonate = totalDonate;
    }

    public String getLastDonate() {
        return LastDonate;
    }

    public void setLastDonate(String lastDonate) {
        this.LastDonate = lastDonate;
    }

    public String getUID() {
        return UID;
    }

    public void setUID(String uid) {
        this.UID = uid;
    }

    public String getName() {
        return Name;
    }

    public void setName(String donorName) {
        this.Name = donorName;   // ✅ fixed
    }

    public String getContact() {
        return Contact;
    }

    public void setContact(String donorContact) {
        this.Contact = donorContact;   // ✅ fixed
    }

    public String getAddress() {
        return Address;
    }

    public void setAddress(String address) {
        this.Address = address;
    }
}
