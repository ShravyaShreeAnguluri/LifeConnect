package com.shravya.blooddonorapp.viewmodels;

import java.io.Serializable;

public class CustomUserData implements Serializable {
    private String BloodGroup;
    private String HospitalName;
    private String Location;
    private String NeededByDate;
    private String NeededByTime;
    private String UnitsRequired;
    private String PatientDetails;
    private String PriorityLevel;
    private String PostedDate;
    private String PostedTime;
    private String RequestId;
    private String contactNumber;

    public CustomUserData() {
        // Empty constructor required for Firebase
    }

    public CustomUserData(String bloodGroup, String hospitalName, String location,
                          String neededByDate, String neededByTime, String unitsRequired,
                          String patientDetails, String priorityLevel, String postedDate,
                          String postedTime, String requestId, String contactNumber) {
        this.BloodGroup = bloodGroup;
        this.HospitalName = hospitalName;
        this.Location = location;
        this.NeededByDate = neededByDate;
        this.NeededByTime = neededByTime;
        this.UnitsRequired = unitsRequired;
        this.PatientDetails = patientDetails;
        this.PriorityLevel = priorityLevel;
        this.PostedDate = postedDate;
        this.PostedTime = postedTime;
        this.RequestId = requestId;
        this.contactNumber = contactNumber;
    }

    // Getters and Setters
    public String getBloodGroup() { return BloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.BloodGroup = bloodGroup; }

    public String getHospitalName() { return HospitalName; }
    public void setHospitalName(String hospitalName) { this.HospitalName = hospitalName; }

    public String getLocation() { return Location; }
    public void setLocation(String location) { this.Location = location; }

    public String getNeededByDate() { return NeededByDate; }
    public void setNeededByDate(String neededByDate) { this.NeededByDate = neededByDate; }

    public String getNeededByTime() { return NeededByTime; }
    public void setNeededByTime(String neededByTime) { this.NeededByTime = neededByTime; }

    public String getUnitsRequired() { return UnitsRequired; }
    public void setUnitsRequired(String unitsRequired) { this.UnitsRequired = unitsRequired; }

    public String getPatientDetails() { return PatientDetails; }
    public void setPatientDetails(String patientDetails) { this.PatientDetails = patientDetails; }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public String getPriorityLevel() { return PriorityLevel; }

    public void setPriorityLevel(String priorityLevel) { this.PriorityLevel = priorityLevel; }

    public String getPostedDate() { return PostedDate; }
    public void setPostedDate(String postedDate) { this.PostedDate = postedDate; }

    public String getPostedTime() { return PostedTime; }
    public void setPostedTime(String postedTime) { this.PostedTime = postedTime; }

    public String getRequestId() { return RequestId; }
    public void setRequestId(String requestId) { this.RequestId = requestId; }

    // Helper methods for display
    public String getNeededByFormatted() {
        if (NeededByDate != null && NeededByTime != null) {
            return "Needed by: " + NeededByDate + ", " + NeededByTime;
        }
        return "Needed by: Not specified";
    }

    public String getUnitsRequiredFormatted() {
        if (UnitsRequired != null) {
            return "Units Required: " + UnitsRequired;
        }
        return "Units Required: Not specified";
    }
}