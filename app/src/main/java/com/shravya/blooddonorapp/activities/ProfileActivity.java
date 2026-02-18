package com.shravya.blooddonorapp.activities;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.ProgressDialog;
import android.content.Intent;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.BounceInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.animation.CycleInterpolator;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import com.shravya.blooddonorapp.R;
import com.shravya.blooddonorapp.viewmodels.UserData;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

public class ProfileActivity extends AppCompatActivity {

    private EditText inputemail, inputpassword, retypePassword, fullName, address, contact;
    private FirebaseAuth mAuth;
    private Button btnSignup;
    private ProgressDialog pd;
    private Spinner gender, bloodgroup, division;
    private boolean isUpdate = false;
    private DatabaseReference db_ref, donor_ref;
    private FirebaseDatabase db_User;
    private CheckBox isDonor;

    // Floating circles
    private View circle1, circle2, circle3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        pd = new ProgressDialog(this);
        pd.setMessage("Loading...");
        pd.setCancelable(true);
        pd.setCanceledOnTouchOutside(false);
        pd.show();

        setContentView(R.layout.activity_profile);



        db_User = FirebaseDatabase.getInstance();
        db_ref = db_User.getReference("users");
        donor_ref = db_User.getReference("donors");
        mAuth = FirebaseAuth.getInstance();
        FirebaseDatabase database = FirebaseDatabase.getInstance(
                "https://blooddonor-4c5e1-default-rtdb.asia-southeast1.firebasedatabase.app"
        );

        inputemail = findViewById(R.id.input_userEmail);
        inputpassword = findViewById(R.id.input_password);
        retypePassword = findViewById(R.id.input_password_confirm);
        fullName = findViewById(R.id.input_fullName);
        gender = findViewById(R.id.gender);
        address = findViewById(R.id.inputAddress);
        division = findViewById(R.id.inputDivision);
        bloodgroup = findViewById(R.id.inputBloodGroup);
        contact = findViewById(R.id.inputMobile);
        isDonor = findViewById(R.id.checkbox);
        btnSignup = findViewById(R.id.button_register);

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Start enhanced entrance animations
        startEnhancedEntrance();
        setupInputFocusEffects();

        if (mAuth.getCurrentUser() != null) {
            inputemail.setVisibility(View.GONE);
            inputpassword.setVisibility(View.GONE);
            retypePassword.setVisibility(View.GONE);
            btnSignup.setText("Update Profile");
            pd.dismiss();
            getSupportActionBar().setTitle("Profile");
            //findViewById(R.id.image_logo).setVisibility(View.GONE);
            isUpdate = true;

            Query Profile = db_ref.child(mAuth.getCurrentUser().getUid());
            Profile.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    UserData userData = dataSnapshot.getValue(UserData.class);
                    if (userData != null) {
                        pd.show();
                        fullName.setText(userData.getName());
                        gender.setSelection(userData.getGender());
                        address.setText(userData.getAddress());
                        contact.setText(userData.getContact());
                        bloodgroup.setSelection(userData.getBloodGroup());
                        division.setSelection(userData.getDivision());
                        Query donor = donor_ref.child(division.getSelectedItem().toString())
                                .child(bloodgroup.getSelectedItem().toString())
                                .child(mAuth.getCurrentUser().getUid());

                        donor.addListenerForSingleValueEvent(new ValueEventListener() {

                            @Override
                            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                                if(dataSnapshot.exists()) {
                                    isDonor.setChecked(true);
                                    isDonor.setText("Unmark this to leave from donors");
                                } else {
                                    Toast.makeText(ProfileActivity.this,
                                            "You are not a donor! Be a donor and save lives by donating blood.",
                                            Toast.LENGTH_LONG).show();
                                }
                                pd.dismiss();
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError databaseError) {
                                Log.d("User", databaseError.getMessage());
                            }
                        });
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    Log.d("User", databaseError.getMessage());
                }
            });

        } else pd.dismiss();

        btnSignup.setOnClickListener(v -> {
            performEnhancedButtonClick(v);

            final String email = inputemail.getText().toString();
            final String password = inputpassword.getText().toString();
            final String ConfirmPassword = retypePassword.getText().toString();
            final String Name = fullName.getText().toString();
            final int Gender = gender.getSelectedItemPosition();
            final String Contact = contact.getText().toString();
            final int BloodGroup = bloodgroup.getSelectedItemPosition();
            final String Address = address.getText().toString();
            final int Division = division.getSelectedItemPosition();
            final String blood = bloodgroup.getSelectedItem().toString();
            final String div   = division.getSelectedItem().toString();

            try {
                if (Name.length() <= 2) {
                    ShowError("Name");
                    fullName.requestFocusFromTouch();
                    performValidationError(fullName);
                } else if (Contact.length() < 11) {
                    ShowError("Contact Number");
                    contact.requestFocusFromTouch();
                    performValidationError(contact);
                } else if (Address.length() <= 2) {
                    ShowError("Address");
                    address.requestFocusFromTouch();
                    performValidationError(address);
                } else {
                    if (!isUpdate) {
                        if (email.length() == 0) {
                            ShowError("Email ID");
                            inputemail.requestFocusFromTouch();
                            performValidationError(inputemail);
                        } else if (password.length() <= 5) {
                            ShowError("Password");
                            inputpassword.requestFocusFromTouch();
                            performValidationError(inputpassword);
                        } else if (!password.equals(ConfirmPassword)) {
                            Toast.makeText(ProfileActivity.this, "Password did not match!", Toast.LENGTH_LONG)
                                    .show();
                            retypePassword.requestFocusFromTouch();
                            performEnhancedError(inputpassword, retypePassword);
                        } else {
                            startLoadingAnimation();
                            pd.show();

                            mAuth.createUserWithEmailAndPassword(email, password)
                                    .addOnCompleteListener(ProfileActivity.this, task -> {
                                        if (!task.isSuccessful()) {
                                            performEnhancedError(inputemail, inputpassword);
                                            Toast.makeText(ProfileActivity.this, "Registration failed! try again.", Toast.LENGTH_LONG)
                                                    .show();
                                            Log.v("error", task.getException().getMessage());
                                        } else {
                                            String id = mAuth.getCurrentUser().getUid();
                                            db_ref.child(id).child("Name").setValue(Name);
                                            db_ref.child(id).child("Gender").setValue(Gender);
                                            db_ref.child(id).child("Contact").setValue(Contact);
                                            db_ref.child(id).child("BloodGroup").setValue(BloodGroup);
                                            db_ref.child(id).child("Address").setValue(Address);
                                            db_ref.child(id).child("Division").setValue(Division);

                                            if(isDonor.isChecked()) {
                                                donor_ref.child(div).child(blood).child(id).child("UID").setValue(id);
                                                donor_ref.child(div).child(blood).child(id).child("LastDonate").setValue("Don't donate yet!");
                                                donor_ref.child(div).child(blood).child(id).child("TotalDonate").setValue(0);
                                                donor_ref.child(div).child(blood).child(id).child("Name").setValue(Name);
                                                donor_ref.child(div).child(blood).child(id).child("Contact").setValue(Contact);
                                                donor_ref.child(div).child(blood).child(id).child("Address").setValue(Address);
                                            }

                                            performSuccessAnimation();
                                            Toast.makeText(getApplicationContext(), "Welcome, your account has been created!", Toast.LENGTH_LONG)
                                                    .show();
                                            new Handler().postDelayed(() -> {
                                                startActivity(new Intent(ProfileActivity.this, Dashboard.class));
                                                finish();
                                            }, 1000);
                                        }
                                        pd.dismiss();
                                    });
                        }
                    } else {
                        // Update logic
                        String id = mAuth.getCurrentUser().getUid();
                        db_ref.child(id).child("Name").setValue(Name);
                        db_ref.child(id).child("Gender").setValue(Gender);
                        db_ref.child(id).child("Contact").setValue(Contact);
                        db_ref.child(id).child("BloodGroup").setValue(BloodGroup);
                        db_ref.child(id).child("Address").setValue(Address);
                        db_ref.child(id).child("Division").setValue(Division);

                        if(isDonor.isChecked()) {
                            donor_ref.child(div).child(blood).child(id).child("UID").setValue(id);
                            donor_ref.child(div).child(blood).child(id).child("LastDonate").setValue("Don't donate yet!");
                            donor_ref.child(div).child(blood).child(id).child("TotalDonate").setValue(0);
                            donor_ref.child(div).child(blood).child(id).child("Name").setValue(Name);
                            donor_ref.child(div).child(blood).child(id).child("Contact").setValue(Contact);
                            donor_ref.child(div).child(blood).child(id).child("Address").setValue(Address);
                        } else {
                            donor_ref.child(div).child(blood).child(id).removeValue();
                        }

                        performSuccessAnimation();
                        Toast.makeText(getApplicationContext(), "Your account has been updated!", Toast.LENGTH_LONG)
                                .show();
                        new Handler().postDelayed(() -> {
                            startActivity(new Intent(ProfileActivity.this, Dashboard.class));
                            finish();
                        }, 1000);
                    }
                    pd.dismiss();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Only restart animations if coming back from another activity
        new Handler().postDelayed(() -> {
            // Stop any running animations first
            stopAllRunningAnimations();

            // Reset and restart entrance animations
            startEnhancedEntrance();

        }, 100); // Small delay to ensure views are ready
    }

    private void stopAllRunningAnimations() {
        // Stop animations on all views to prevent conflicts
        View[] allViews = {
                findViewById(R.id.image_logo),
                fullName,
                gender,
                bloodgroup,
                contact,
                address,
                division,
                inputemail,
                inputpassword,
                retypePassword,
                isDonor,
                btnSignup
        };

        for (View view : allViews) {
            if (view != null) {
                view.clearAnimation();
                view.animate().cancel();
            }
        }
    }

    // ---------------------- Entrance Animations ----------------------

    private void startEnhancedEntrance() {
        // Clear any existing animations first
        stopAllRunningAnimations();

        // Set initial states
        setInitialAnimationStates();

        // Start animations in sequence with proper delays
        animateLogoEntrance();

        new Handler().postDelayed(() -> {
            animateInputFieldsEntrance();
        }, 200);

        new Handler().postDelayed(() -> {
            animateButtonEntrance();
        }, 600);

        // Start continuous animations after entrance is complete
        new Handler().postDelayed(() -> {
            startContinuousAnimations();
        }, 2000);
    }

    private void setInitialAnimationStates() {
        // Logo
        ImageView logo = findViewById(R.id.image_logo);
        if (logo != null) {
            logo.setAlpha(0f);
            logo.setScaleX(0.3f);
            logo.setScaleY(0.3f);
            logo.setTranslationY(-100f);
            logo.setRotation(0f);
        }

        // Input fields
        View[] inputViews = {fullName, gender, bloodgroup, contact, address, division, inputemail, inputpassword, retypePassword};
        for (int i = 0; i < inputViews.length; i++) {
            if (inputViews[i] != null) {
                inputViews[i].setAlpha(0f);
                inputViews[i].setTranslationY(50f + (i * 10f));
                inputViews[i].setTranslationX(0f);
                inputViews[i].setScaleX(1f);
                inputViews[i].setScaleY(1f);
            }
        }

        // Checkbox and button
        if (isDonor != null) {
            isDonor.setAlpha(0f);
            isDonor.setTranslationY(60f);
            isDonor.setTranslationX(0f);
            isDonor.setScaleX(1f);
            isDonor.setScaleY(1f);
        }

        if (btnSignup != null) {
            btnSignup.setAlpha(0f);
            btnSignup.setTranslationY(80f);
            btnSignup.setTranslationX(0f);
            btnSignup.setScaleX(1f);
            btnSignup.setScaleY(1f);
        }
    }

    private void animateLogoEntrance() {
        ImageView logo = findViewById(R.id.image_logo);
        if (logo != null && logo.getVisibility() == View.VISIBLE) {
            ObjectAnimator fadeIn = ObjectAnimator.ofFloat(logo, "alpha", 0f, 1f);
            ObjectAnimator scaleX = ObjectAnimator.ofFloat(logo, "scaleX", 0.3f, 1.2f, 1f);
            ObjectAnimator scaleY = ObjectAnimator.ofFloat(logo, "scaleY", 0.3f, 1.2f, 1f);
            ObjectAnimator slideDown = ObjectAnimator.ofFloat(logo, "translationY", -100f, 20f, 0f);

            AnimatorSet logoSet = new AnimatorSet();
            logoSet.playTogether(fadeIn, scaleX, scaleY, slideDown);
            logoSet.setDuration(1000);
            logoSet.setInterpolator(new OvershootInterpolator(1.1f));
            logoSet.start();
        }
    }

    private void animateInputFieldsEntrance() {
        View[] inputViews = {fullName, gender, bloodgroup, contact, address, division, inputemail, inputpassword, retypePassword};

        for (int i = 0; i < inputViews.length; i++) {
            if (inputViews[i] != null && inputViews[i].getVisibility() == View.VISIBLE) {
                final View view = inputViews[i];
                final int delay = i * 100 + 200;

                new Handler().postDelayed(() -> {
                    ObjectAnimator fade = ObjectAnimator.ofFloat(view, "alpha", 0f, 1f);
                    ObjectAnimator slide = ObjectAnimator.ofFloat(view, "translationY", view.getTranslationY(), 0f);

                    AnimatorSet set = new AnimatorSet();
                    set.playTogether(fade, slide);
                    set.setDuration(500);
                    set.setInterpolator(new OvershootInterpolator(0.8f));
                    set.start();
                }, delay);
            }
        }
    }

    private void animateButtonEntrance() {
        new Handler().postDelayed(() -> {
            if (isDonor != null) {
                ObjectAnimator fade = ObjectAnimator.ofFloat(isDonor, "alpha", 0f, 1f);
                ObjectAnimator slide = ObjectAnimator.ofFloat(isDonor, "translationY", 60f, 0f);
                AnimatorSet set = new AnimatorSet();
                set.playTogether(fade, slide);
                set.setDuration(500);
                set.setInterpolator(new DecelerateInterpolator());
                set.start();
            }
        }, 200);

        new Handler().postDelayed(() -> {
            if (btnSignup != null) {
                ObjectAnimator fade = ObjectAnimator.ofFloat(btnSignup, "alpha", 0f, 1f);
                ObjectAnimator slide = ObjectAnimator.ofFloat(btnSignup, "translationY", 80f, 0f);
                AnimatorSet set = new AnimatorSet();
                set.playTogether(fade, slide);
                set.setDuration(500);
                set.setInterpolator(new DecelerateInterpolator());
                set.start();
            }
        }, 400);
    }

    private void startContinuousAnimations() {
        startLogoBreathing();
        startButtonGlow();
    }

    private void startLogoBreathing() {
        ImageView logoIcon = findViewById(R.id.image_logo);
        View logoContainer = findViewById(R.id.logo_container);
        View logoToAnimate = logoIcon != null ? logoIcon : logoContainer;

        if (logoToAnimate != null && logoToAnimate.getVisibility() == View.VISIBLE) {
            ObjectAnimator breatheX = ObjectAnimator.ofFloat(logoToAnimate, "scaleX", 1f, 1.05f, 1f);
            ObjectAnimator breatheY = ObjectAnimator.ofFloat(logoToAnimate, "scaleY", 1f, 1.05f, 1f);

            breatheX.setDuration(3000);
            breatheY.setDuration(3000);
            breatheX.setRepeatCount(ObjectAnimator.INFINITE);
            breatheY.setRepeatCount(ObjectAnimator.INFINITE);
            breatheX.setInterpolator(new AccelerateDecelerateInterpolator());
            breatheY.setInterpolator(new AccelerateDecelerateInterpolator());

            breatheX.start();
            breatheY.start();
        }
    }

    private void startButtonGlow() {
        if (btnSignup != null) {
            ObjectAnimator glow = ObjectAnimator.ofFloat(btnSignup, "alpha", 1f, 0.85f, 1f);
            glow.setDuration(2500);
            glow.setRepeatCount(ObjectAnimator.INFINITE);
            glow.setInterpolator(new AccelerateDecelerateInterpolator());
            glow.start();
        }
    }

    private void setupInputFocusEffects() {
        View[] inputViews = {fullName, contact, address, inputemail, inputpassword, retypePassword};

        for (View view : inputViews) {
            if (view != null) {
                view.setOnFocusChangeListener((v, hasFocus) -> animateInputFocus(v, hasFocus));
            }
        }
    }

    private void animateInputFocus(View view, boolean focused) {
        float targetScale = focused ? 1.02f : 1f;
        float targetAlpha = focused ? 1f : 0.95f;

        ObjectAnimator scaleX = ObjectAnimator.ofFloat(view, "scaleX", view.getScaleX(), targetScale);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(view, "scaleY", view.getScaleY(), targetScale);
        ObjectAnimator alpha = ObjectAnimator.ofFloat(view, "alpha", view.getAlpha(), targetAlpha);

        AnimatorSet focusSet = new AnimatorSet();
        focusSet.playTogether(scaleX, scaleY, alpha);
        focusSet.setDuration(200);
        focusSet.setInterpolator(new DecelerateInterpolator());
        focusSet.start();
    }

    // ---------------------- Other Animations ----------------------

    private void performEnhancedButtonClick(View view) {
        ObjectAnimator scaleDownX = ObjectAnimator.ofFloat(view, "scaleX", 1f, 0.95f);
        ObjectAnimator scaleDownY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 0.95f);
        ObjectAnimator dimAlpha = ObjectAnimator.ofFloat(view, "alpha", 1f, 0.8f);

        AnimatorSet pressSet = new AnimatorSet();
        pressSet.playTogether(scaleDownX, scaleDownY, dimAlpha);
        pressSet.setDuration(100);

        pressSet.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                ObjectAnimator scaleUpX = ObjectAnimator.ofFloat(view, "scaleX", 0.95f, 1.02f, 1f);
                ObjectAnimator scaleUpY = ObjectAnimator.ofFloat(view, "scaleY", 0.95f, 1.02f, 1f);
                ObjectAnimator brightAlpha = ObjectAnimator.ofFloat(view, "alpha", 0.8f, 1f);

                AnimatorSet releaseSet = new AnimatorSet();
                releaseSet.playTogether(scaleUpX, scaleUpY, brightAlpha);
                releaseSet.setDuration(200);
                releaseSet.setInterpolator(new OvershootInterpolator());
                releaseSet.start();
            }
        });

        pressSet.start();
    }

    private void performEnhancedError(View view1, View view2) {
        if (view1 != null) {
            ObjectAnimator shake1 = ObjectAnimator.ofFloat(view1, "translationX", 0, 30, -30, 20, -20, 0);
            shake1.setDuration(600);
            shake1.setInterpolator(new CycleInterpolator(2));
            shake1.start();
        }

        if (view2 != null) {
            ObjectAnimator shake2 = ObjectAnimator.ofFloat(view2, "translationX", 0, -30, 30, -20, 20, 0);
            shake2.setDuration(600);
            shake2.setInterpolator(new CycleInterpolator(2));
            shake2.start();
        }

        performErrorColorFlash();
    }

    private void performErrorColorFlash() {
        ValueAnimator colorFlash = ValueAnimator.ofFloat(0f, 0.3f, 0f);
        colorFlash.setDuration(400);
        colorFlash.addUpdateListener(animation -> {
            float alpha = (float) animation.getAnimatedValue();
            View[] errorViews = {inputemail, inputpassword, retypePassword};
            for (View view : errorViews) {
                if (view != null && view.getVisibility() == View.VISIBLE) {
                    view.setAlpha(1f - alpha * 0.2f);
                }
            }
        });
        colorFlash.start();
    }

    private void performValidationError(View view) {
        if (view != null) {
            ObjectAnimator pulse = ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.05f, 1f);
            pulse.setDuration(300);
            pulse.start();
        }
    }

    private void performSuccessAnimation() {
        ImageView logo = findViewById(R.id.image_logo);
        if (logo != null && logo.getVisibility() == View.VISIBLE) {
            ObjectAnimator celebrateX = ObjectAnimator.ofFloat(logo, "scaleX", 1f, 1.15f, 1f);
            ObjectAnimator celebrateY = ObjectAnimator.ofFloat(logo, "scaleY", 1f, 1.15f, 1f);
            ObjectAnimator spin = ObjectAnimator.ofFloat(logo, "rotation", 0f, 360f);

            celebrateX.setDuration(800);
            celebrateY.setDuration(800);
            spin.setDuration(800);

            celebrateX.setInterpolator(new AccelerateDecelerateInterpolator());
            celebrateY.setInterpolator(new AccelerateDecelerateInterpolator());

            celebrateX.start();
            celebrateY.start();
            spin.start();
        }

        performSuccessTransition();
    }

    private void performSuccessTransition() {
        View[] views = {fullName, gender, bloodgroup, contact, address, division, inputemail, inputpassword, retypePassword, isDonor};
        for (int i = 0; i < views.length; i++) {
            if (views[i] != null && views[i].getVisibility() == View.VISIBLE) {
                ObjectAnimator fadeOut = ObjectAnimator.ofFloat(views[i], "alpha", 1f, 0.3f);
                fadeOut.setDuration(600);
                fadeOut.setStartDelay(i * 100);
                fadeOut.start();
            }
        }
    }

    private void startLoadingAnimation() {
        if (btnSignup != null) {
            ObjectAnimator pulse = ObjectAnimator.ofFloat(btnSignup, "alpha", 1f, 0.6f, 1f);
            pulse.setDuration(1000);
            pulse.setRepeatCount(ObjectAnimator.INFINITE);
            pulse.start();
        }
    }

    // ---------------------- Original Methods ----------------------

    private void startFloatingAnimation(View view, float deltaY, float startY, long duration) {
        ObjectAnimator animator = ObjectAnimator.ofFloat(view, "translationY", startY, deltaY, startY);
        animator.setDuration(duration);
        animator.setRepeatMode(ValueAnimator.REVERSE);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.start();
    }

    private void ShowError(String error) {
        Toast.makeText(ProfileActivity.this, "Please, Enter a valid "+error,
                Toast.LENGTH_LONG).show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if(item.getItemId() == android.R.id.home){
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}