package com.shravya.blooddonorapp.activities;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import com.shravya.blooddonorapp.R;
import com.shravya.blooddonorapp.viewmodels.CustomUserData;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Calendar;

public class PostActivity extends AppCompatActivity {

    ProgressDialog pd;
    EditText textHospitalName, textLocation, textNeededDate, textNeededTime,
            textUnitsRequired, textPatientDetails, textContactNumber;
    Spinner spinnerBlood, spinnerPriority;
    Button btnPost;

    FirebaseDatabase fdb;
    DatabaseReference db_ref;
    FirebaseAuth mAuth;
    Calendar cal;
    String uid;
    String currentTime, currentDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post);

        // Initialize progress dialog
        pd = new ProgressDialog(this);
        pd.setMessage("Creating your blood request...");
        pd.setCancelable(false);
        pd.setCanceledOnTouchOutside(false);

        // Setup action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Post Blood Request");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Initialize views
        textHospitalName = findViewById(R.id.getHospitalName);
        textLocation = findViewById(R.id.getLocation);
        textNeededDate = findViewById(R.id.getNeededDate);
        textNeededTime = findViewById(R.id.getNeededTime);
        textUnitsRequired = findViewById(R.id.getUnitsRequired);
        textPatientDetails = findViewById(R.id.getPatientDetails);
        spinnerBlood = findViewById(R.id.SpinnerBlood);
        spinnerPriority = findViewById(R.id.SpinnerPriority);
        textContactNumber = findViewById(R.id.getContactNumber);
        btnPost = findViewById(R.id.postbtn);

        // Get current date and time for posting timestamp
        cal = Calendar.getInstance();
        int day = cal.get(Calendar.DAY_OF_MONTH);
        int month = cal.get(Calendar.MONTH) + 1; // Fix month (0-based)
        int year = cal.get(Calendar.YEAR);
        int hour = cal.get(Calendar.HOUR);
        if (hour == 0) hour = 12; // Fix 12-hour format
        int min = cal.get(Calendar.MINUTE);
        String ampm = (cal.get(Calendar.AM_PM) == 1) ? "PM" : "AM";

        currentTime = String.format("%02d:%02d %s", hour, min, ampm);
        currentDate = day + "/" + month + "/" + year;

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        fdb = FirebaseDatabase.getInstance();
        db_ref = fdb.getReference("blood_requests");

        // Check if user is authenticated
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            startActivity(new Intent(PostActivity.this, LoginActivity.class));
            finish();
            return;
        } else {
            uid = currentUser.getUid();
        }

        // Set up date picker
        textNeededDate.setOnClickListener(v -> showDatePicker());

        // Set up time picker
        textNeededTime.setOnClickListener(v -> showTimePicker());

        // Set button click listener
        btnPost.setOnClickListener(v -> createBloodRequest());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String selectedDate = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                    textNeededDate.setText(selectedDate);
                },
                year, month, day
        );

        // Set minimum date to today
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void showTimePicker() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, selectedHour, selectedMinute) -> {
                    String ampm = selectedHour >= 12 ? "PM" : "AM";
                    int displayHour = selectedHour;
                    if (displayHour == 0) {
                        displayHour = 12;
                    } else if (displayHour > 12) {
                        displayHour = displayHour - 12;
                    }
                    String selectedTime = String.format("%02d:%02d %s", displayHour, selectedMinute, ampm);
                    textNeededTime.setText(selectedTime);
                },
                hour, minute, false
        );
        timePickerDialog.show();
    }

    private void createBloodRequest() {
        // Get input values
        String hospitalName = textHospitalName.getText().toString().trim();
        String location = textLocation.getText().toString().trim();
        String neededDate = textNeededDate.getText().toString().trim();
        String neededTime = textNeededTime.getText().toString().trim();
        String unitsRequired = textUnitsRequired.getText().toString().trim();
        String patientDetails = textPatientDetails.getText().toString().trim();
        String contactNumber = textContactNumber.getText().toString().trim();
        String bloodGroup = spinnerBlood.getSelectedItem().toString();
        String priorityLevel = spinnerPriority.getSelectedItem().toString();

        // Validate inputs
        if (hospitalName.isEmpty()) {
            textHospitalName.setError("Please enter hospital name");
            textHospitalName.requestFocus();
            return;
        }

        if (hospitalName.length() < 3) {
            textHospitalName.setError("Please enter a valid hospital name");
            textHospitalName.requestFocus();
            return;
        }

        if (location.isEmpty()) {
            textLocation.setError("Please enter location");
            textLocation.requestFocus();
            return;
        }

        if (location.length() < 3) {
            textLocation.setError("Please enter a valid location");
            textLocation.requestFocus();
            return;
        }

        if (neededDate.isEmpty()) {
            textNeededDate.setError("Please select needed date");
            textNeededDate.requestFocus();
            return;
        }

        if (neededTime.isEmpty()) {
            textNeededTime.setError("Please select needed time");
            textNeededTime.requestFocus();
            return;
        }

        if (unitsRequired.isEmpty()) {
            textUnitsRequired.setError("Please enter units required");
            textUnitsRequired.requestFocus();
            return;
        }
        if (contactNumber.isEmpty()) {
            textContactNumber.setError("Please enter contact number");
            textContactNumber.requestFocus();
            return;
        }

        if (contactNumber.length() < 10) {
            textContactNumber.setError("Please enter a valid 10-digit contact number");
            textContactNumber.requestFocus();
            return;
        }

        if (!contactNumber.matches("^[6-9]\\d{9}$")) {
            textContactNumber.setError("Please enter a valid Indian mobile number");
            textContactNumber.requestFocus();
            return;
        }

        try {
            int units = Integer.parseInt(unitsRequired);
            if (units <= 0 || units > 20) {
                textUnitsRequired.setError("Please enter valid units (1-20)");
                textUnitsRequired.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            textUnitsRequired.setError("Please enter a valid number");
            textUnitsRequired.requestFocus();
            return;
        }

        if (patientDetails.isEmpty()) {
            textPatientDetails.setError("Please enter patient details");
            textPatientDetails.requestFocus();
            return;
        }

        if (patientDetails.length() < 10) {
            textPatientDetails.setError("Please provide detailed patient information");
            textPatientDetails.requestFocus();
            return;
        }

        if (bloodGroup.equals("Select Blood Group")) {
            Toast.makeText(this, "Please select blood group", Toast.LENGTH_SHORT).show();
            return;
        }

        if (priorityLevel.equals("Select Priority")) {
            Toast.makeText(this, "Please select priority level", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show progress dialog
        pd.show();

        // Generate unique request ID
        String requestId = uid + "_" + System.currentTimeMillis();

        // Create request data object
        CustomUserData requestData = new CustomUserData(
                bloodGroup,
                hospitalName,
                location,
                neededDate,
                neededTime,
                unitsRequired,
                patientDetails,
                priorityLevel,
                currentDate,
                currentTime,
                requestId,
                contactNumber
        );

        // Save to Firebase
        db_ref.child(requestId).setValue(requestData)
                .addOnSuccessListener(aVoid -> {
                    pd.dismiss();
                    Toast.makeText(PostActivity.this,
                            "Your blood request has been posted successfully!",
                            Toast.LENGTH_LONG).show();

                    // Clear form fields
                    clearForm();

                    // Navigate back to dashboard
                    startActivity(new Intent(PostActivity.this, Dashboard.class));
                    finish();
                })
                .addOnFailureListener(e -> {
                    pd.dismiss();
                    Toast.makeText(PostActivity.this,
                            "Failed to post request: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                    Log.e("PostActivity", "Error posting request", e);
                });
    }

    private void clearForm() {
        textHospitalName.setText("");
        textLocation.setText("");
        textNeededDate.setText("");
        textNeededTime.setText("");
        textUnitsRequired.setText("");
        textPatientDetails.setText("");
        textContactNumber.setText("");

        if (spinnerBlood.getAdapter().getCount() > 0) {
            spinnerBlood.setSelection(0);
        }
        if (spinnerPriority.getAdapter().getCount() > 0) {
            spinnerPriority.setSelection(0);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        startActivity(new Intent(PostActivity.this, Dashboard.class));
        finish();
    }
}