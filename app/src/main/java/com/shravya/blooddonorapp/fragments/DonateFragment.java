package com.shravya.blooddonorapp.fragments;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.shravya.blooddonorapp.R;
import com.shravya.blooddonorapp.viewmodels.DonorDataNew;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class DonateFragment extends Fragment {
    private static final String TAG = "DonateFragment";

    private TextInputEditText edtName, edtAge, edtWeight, edtPhone, edtAddress, edtLastDonate;
    private AutoCompleteTextView edtBloodGroup;
    private CheckBox chkMedical;
    private Button btnSubmit;
    private DatabaseReference donorRef;
    private FirebaseAuth mAuth;

    private final String[] bloodGroups = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};

    public DonateFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_donate, container, false);

        initViews(root);
        setupBloodGroupDropdown();
        setupDatePicker();

        return root;
    }

    private void initViews(View root) {
        edtName = root.findViewById(R.id.edtName);
        edtBloodGroup = root.findViewById(R.id.edtBloodGroup);
        edtAge = root.findViewById(R.id.edtAge);
        edtWeight = root.findViewById(R.id.edtWeight);
        edtPhone = root.findViewById(R.id.edtPhone);
        edtAddress = root.findViewById(R.id.edtAddress);
        edtLastDonate = root.findViewById(R.id.edtLastDonate);
        chkMedical = root.findViewById(R.id.chkMedical);
        btnSubmit = root.findViewById(R.id.btnSubmit);

        mAuth = FirebaseAuth.getInstance();
        donorRef = FirebaseDatabase.getInstance().getReference("donors");

        btnSubmit.setOnClickListener(v -> {
            btnSubmit.setEnabled(false); // Prevent multiple clicks
            checkEligibility();
        });
    }

    private void setupBloodGroupDropdown() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                bloodGroups
        );
        edtBloodGroup.setAdapter(adapter);
        edtBloodGroup.setOnClickListener(v -> edtBloodGroup.showDropDown());
    }

    private void setupDatePicker() {
        edtLastDonate.setInputType(0);
        edtLastDonate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    requireContext(),
                    (view, year, month, dayOfMonth) -> {
                        String selectedDate = String.format(Locale.getDefault(),
                                "%02d/%02d/%d", dayOfMonth, month + 1, year);
                        edtLastDonate.setText(selectedDate);
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );
            datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
            datePickerDialog.show();
        });
    }

    private void checkEligibility() {
        try {
            String name = edtName.getText().toString().trim();
            String bloodGroup = edtBloodGroup.getText().toString().trim();
            String phone = edtPhone.getText().toString().trim();
            String address = edtAddress.getText().toString().trim();
            String lastDonate = edtLastDonate.getText().toString().trim();
            String ageStr = edtAge.getText().toString().trim();
            String weightStr = edtWeight.getText().toString().trim();

            if (!validateInput(name, bloodGroup, phone, address, lastDonate, ageStr, weightStr)) {
                btnSubmit.setEnabled(true);
                return;
            }

            int age = Integer.parseInt(ageStr);
            int weight = Integer.parseInt(weightStr);

            EligibilityResult result = checkDonorEligibility(age, weight, lastDonate);

            if (!result.isEligible) {
                Toast.makeText(getActivity(), "Not Eligible: " + result.reason, Toast.LENGTH_LONG).show();
                btnSubmit.setEnabled(true);
            } else {
                saveDonorDirectly(name, bloodGroup, age, weight, phone, address, lastDonate);
            }

        } catch (Exception e) {
            Log.e(TAG, "Error in checkEligibility: ", e);
            Toast.makeText(getActivity(), "An error occurred. Please try again.", Toast.LENGTH_SHORT).show();
            btnSubmit.setEnabled(true);
        }
    }

    private boolean validateInput(String name, String bloodGroup, String phone, String address,
                                  String lastDonate, String ageStr, String weightStr) {

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(bloodGroup) || TextUtils.isEmpty(phone) ||
                TextUtils.isEmpty(address) || TextUtils.isEmpty(lastDonate) ||
                TextUtils.isEmpty(ageStr) || TextUtils.isEmpty(weightStr)) {
            Toast.makeText(getActivity(), "Please fill all fields", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!Patterns.PHONE.matcher(phone).matches() || phone.length() < 10) {
            Toast.makeText(getActivity(), "Please enter a valid phone number", Toast.LENGTH_SHORT).show();
            return false;
        }

        try {
            int age = Integer.parseInt(ageStr);
            int weight = Integer.parseInt(weightStr);

            if (age <= 0 || age > 120) {
                Toast.makeText(getActivity(), "Please enter a valid age", Toast.LENGTH_SHORT).show();
                return false;
            }

            if (weight <= 0 || weight > 300) {
                Toast.makeText(getActivity(), "Please enter a valid weight", Toast.LENGTH_SHORT).show();
                return false;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(getActivity(), "Please enter valid numbers for age and weight", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private EligibilityResult checkDonorEligibility(int age, int weight, String lastDonate) {
        EligibilityResult result = new EligibilityResult();

        if (age < 18 || age > 65) {
            result.isEligible = false;
            result.reason = "Age must be between 18 and 65 years.";
            return result;
        }

        if (weight < 50) {
            result.isEligible = false;
            result.reason = "Weight must be at least 50 kg.";
            return result;
        }

        if (!chkMedical.isChecked()) {
            result.isEligible = false;
            result.reason = "Please confirm you have no major medical issues.";
            return result;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        try {
            Calendar lastDate = Calendar.getInstance();
            lastDate.setTime(sdf.parse(lastDonate));
            Calendar today = Calendar.getInstance();

            long diff = today.getTimeInMillis() - lastDate.getTimeInMillis();
            long days = diff / (1000 * 60 * 60 * 24);

            if (days < 90) {
                result.isEligible = false;
                result.reason = "At least 90 days gap required since last donation. " +
                        "You can donate again after " + (90 - days) + " days.";
                return result;
            }
        } catch (ParseException e) {
            result.isEligible = false;
            result.reason = "Invalid date format. Please use the date picker.";
            return result;
        }

        result.isEligible = true;
        return result;
    }

    private void saveDonorDirectly(String name, String bloodGroup, int age, int weight,
                                   String phone, String address, String lastDonate) {

        String uid = donorRef.push().getKey();

        if (uid == null) {
            Toast.makeText(getActivity(), "Error: Unable to generate unique donor ID", Toast.LENGTH_SHORT).show();
            btnSubmit.setEnabled(true);
            return;
        }

        DonorDataNew donor = new DonorDataNew(uid, name, bloodGroup, age, weight,
                phone, address, lastDonate, true);

        donorRef.child(uid).setValue(donor)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(getActivity(), "Donor registered successfully!",
                            Toast.LENGTH_SHORT).show();
                    clearForm();
                    btnSubmit.setEnabled(true);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to save donor: ", e);
                    Toast.makeText(getActivity(), "Error: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                    btnSubmit.setEnabled(true);
                });
    }

    private void clearForm() {
        edtName.setText("");
        edtBloodGroup.setText("");
        edtAge.setText("");
        edtWeight.setText("");
        edtPhone.setText("");
        edtAddress.setText("");
        edtLastDonate.setText("");
        chkMedical.setChecked(false);
    }

    private static class EligibilityResult {
        boolean isEligible = false;
        String reason = "";
    }
}
