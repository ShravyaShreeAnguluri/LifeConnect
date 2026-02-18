package com.shravya.blooddonorapp.activities;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.ProgressDialog;
import android.content.Intent;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.BounceInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.animation.CycleInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import android.os.Handler;

import com.shravya.blooddonorapp.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    private Button signin, signup, resetpass;
    private EditText inputemail, inputpassword;
    private FirebaseAuth mAuth;
    private ProgressDialog pd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        pd = new ProgressDialog(this);
        pd.setMessage("Loading...");
        pd.setCancelable(true);
        pd.setCanceledOnTouchOutside(false);

        mAuth = FirebaseAuth.getInstance();

        if (mAuth.getCurrentUser() != null) {
            Intent intent = new Intent(getApplicationContext(), Dashboard.class);
            startActivity(intent);
            finish();
        }

        inputemail = findViewById(R.id.input_username);
        inputpassword = findViewById(R.id.input_password);
        signin = findViewById(R.id.button_login);
        signup = findViewById(R.id.button_register);
        resetpass = findViewById(R.id.button_forgot_password);

        // Start enhanced entrance animations
        startEnhancedEntrance();
        startSubtleParticles();
        setupInputFocusEffects();

        signin.setOnClickListener(v -> {
            performEnhancedButtonClick(v);

            final String email = inputemail.getText().toString();
            final String password = inputpassword.getText().toString();

            try {
                if (password.length() > 0 && email.length() > 0) {
                    startLoadingAnimation();
                    pd.show();

                    mAuth.signInWithEmailAndPassword(email, password)
                            .addOnCompleteListener(LoginActivity.this, new OnCompleteListener<AuthResult>() {
                                @Override
                                public void onComplete(@NonNull Task<AuthResult> task) {
                                    if (!task.isSuccessful()) {
                                        performEnhancedError();
                                        Toast.makeText(getApplicationContext(),
                                                "Authentication Failed",
                                                Toast.LENGTH_LONG).show();
                                        Log.v("error", task.getException().getMessage());
                                    } else {
                                        performSuccessAnimation();
                                        new Handler().postDelayed(() -> {
                                            Intent intent = new Intent(getApplicationContext(), Dashboard.class);
                                            startActivity(intent);
                                            finish();
                                        }, 1000);
                                    }
                                    pd.dismiss();
                                }
                            });
                } else {
                    performValidationError();
                    Toast.makeText(getApplicationContext(),
                            "Please fill all the fields.",
                            Toast.LENGTH_LONG).show();
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        signup.setOnClickListener(v -> {
            performEnhancedButtonClick(v);
            performPageTransition();
            new Handler().postDelayed(() -> {
                Intent intent = new Intent(getApplicationContext(), ProfileActivity.class);
                startActivity(intent);
            }, 400);
        });

        resetpass.setOnClickListener(v -> {
            performEnhancedButtonClick(v);
            performPageTransition();
            new Handler().postDelayed(() -> {
                Intent intent = new Intent(getApplicationContext(), RestorePassword.class);
                startActivity(intent);
            }, 400);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Only restart animations if coming back from another activity
        // Add a small delay to ensure the layout is ready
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
                findViewById(R.id.logo_container),
                findViewById(R.id.logo_icon),
                inputemail,
                inputpassword,
                signin,
                signup,
                resetpass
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

        // Use a longer delay to avoid conflicts
        new Handler().postDelayed(() -> {
            animateInputFieldsEntrance();
        }, 200);

        new Handler().postDelayed(() -> {
            animateButtonsEntrance();
        }, 400);

        // Start continuous animations after entrance is complete
        new Handler().postDelayed(() -> {
            startContinuousAnimations();
        }, 2000);
    }

    private void setInitialAnimationStates() {
        // Logo area - exactly as in original code
        View logoArea = findViewById(R.id.logo_container);
        if (logoArea == null) {
            ImageView logoIcon = findViewById(R.id.logo_icon);
            if (logoIcon != null) {
                logoIcon.setAlpha(0f);
                logoIcon.setScaleX(0.3f);
                logoIcon.setScaleY(0.3f);
                logoIcon.setRotation(0f); // Reset rotation
            }
        } else {
            logoArea.setAlpha(0f);
            logoArea.setScaleX(0.3f);
            logoArea.setScaleY(0.3f);
            logoArea.setTranslationY(-200f);
            logoArea.setRotation(0f); // Reset rotation
        }

        // Reset input fields
        if (inputemail != null) {
            inputemail.setAlpha(0f);
            inputemail.setTranslationY(50f);
            inputemail.setTranslationX(0f); // Reset X translation
            inputemail.setScaleX(1f); // Reset scale
            inputemail.setScaleY(1f);
        }

        if (inputpassword != null) {
            inputpassword.setAlpha(0f);
            inputpassword.setTranslationY(50f);
            inputpassword.setTranslationX(0f); // Reset X translation
            inputpassword.setScaleX(1f); // Reset scale
            inputpassword.setScaleY(1f);
        }

        // Reset buttons
        if (signin != null) {
            signin.setAlpha(0f);
            signin.setTranslationY(60f);
            signin.setTranslationX(0f); // Reset X translation
            signin.setScaleX(1f); // Reset scale
            signin.setScaleY(1f);
        }

        if (signup != null) {
            signup.setAlpha(0f);
            signup.setTranslationY(80f);
            signup.setTranslationX(0f); // Reset X translation
            signup.setScaleX(1f); // Reset scale
            signup.setScaleY(1f);
        }

        if (resetpass != null) {
            resetpass.setAlpha(0f);
            resetpass.setTranslationY(100f);
            resetpass.setTranslationX(0f); // Reset X translation
            resetpass.setScaleX(1f); // Reset scale
            resetpass.setScaleY(1f);
        }
    }

    private void animateLogoEntrance() {
        View logoArea = findViewById(R.id.logo_container);
        ImageView logoIcon = findViewById(R.id.logo_icon);

        View logoToAnimate = logoArea != null ? logoArea : logoIcon;
        if (logoToAnimate != null) {
            ObjectAnimator fadeIn = ObjectAnimator.ofFloat(logoToAnimate, "alpha", 0f, 1f);
            ObjectAnimator scaleX = ObjectAnimator.ofFloat(logoToAnimate, "scaleX", 0.3f, 1.2f, 1f);
            ObjectAnimator scaleY = ObjectAnimator.ofFloat(logoToAnimate, "scaleY", 0.3f, 1.2f, 1f);

            AnimatorSet logoSet = new AnimatorSet();
            logoSet.playTogether(fadeIn, scaleX, scaleY);
            logoSet.setDuration(1000);
            logoSet.setInterpolator(new OvershootInterpolator(1.1f));

            if (logoArea != null) {
                ObjectAnimator slideDown = ObjectAnimator.ofFloat(logoArea, "translationY", -200f, 50f, 0f);
                logoSet.play(slideDown).with(fadeIn);
            }

            logoSet.start();
        }
    }

    private void animateInputFieldsEntrance() {
        new Handler().postDelayed(() -> {
            if (inputemail != null) {
                ObjectAnimator fade = ObjectAnimator.ofFloat(inputemail, "alpha", 0f, 1f);
                ObjectAnimator slide = ObjectAnimator.ofFloat(inputemail, "translationY", 50f, 0f);

                AnimatorSet set = new AnimatorSet();
                set.playTogether(fade, slide);
                set.setDuration(500);
                set.setInterpolator(new OvershootInterpolator());
                set.start();
            }
        }, 400);

        new Handler().postDelayed(() -> {
            if (inputpassword != null) {
                ObjectAnimator fade = ObjectAnimator.ofFloat(inputpassword, "alpha", 0f, 1f);
                ObjectAnimator slide = ObjectAnimator.ofFloat(inputpassword, "translationY", 50f, 0f);

                AnimatorSet set = new AnimatorSet();
                set.playTogether(fade, slide);
                set.setDuration(500);
                set.setInterpolator(new OvershootInterpolator());
                set.start();
            }
        }, 600);
    }

    private void animateButtonsEntrance() {
        new Handler().postDelayed(() -> {
            if (signin != null) {
                ObjectAnimator fade = ObjectAnimator.ofFloat(signin, "alpha", 0f, 1f);
                ObjectAnimator slide = ObjectAnimator.ofFloat(signin, "translationY", 60f, 0f);
                AnimatorSet set = new AnimatorSet();
                set.playTogether(fade, slide);
                set.setDuration(500);
                set.setInterpolator(new DecelerateInterpolator());
                set.start();
            }
        }, 800);

        animateSecondaryButton(signup, 1000);
        animateSecondaryButton(resetpass, 1200);
    }

    private void animateSecondaryButton(Button button, int delay) {
        new Handler().postDelayed(() -> {
            if (button != null) {
                ObjectAnimator fade = ObjectAnimator.ofFloat(button, "alpha", 0f, 1f);
                ObjectAnimator slide = ObjectAnimator.ofFloat(button, "translationY", 80f, 0f);
                AnimatorSet set = new AnimatorSet();
                set.playTogether(fade, slide);
                set.setDuration(500);
                set.setInterpolator(new DecelerateInterpolator());
                set.start();
            }
        }, delay);
    }

    private void startContinuousAnimations() {
        new Handler().postDelayed(() -> {
            startLogoBreathing();
            startSigninButtonGlow();
        }, 2000);
    }

    private void startLogoBreathing() {
        ImageView logoIcon = findViewById(R.id.logo_icon);
        View logoContainer = findViewById(R.id.logo_container);
        View logoToAnimate = logoIcon != null ? logoIcon : logoContainer;

        if (logoToAnimate != null) {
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

    private void startSigninButtonGlow() {
        if (signin != null) {
            ObjectAnimator glow = ObjectAnimator.ofFloat(signin, "alpha", 1f, 0.85f, 1f);
            glow.setDuration(2500);
            glow.setRepeatCount(ObjectAnimator.INFINITE);
            glow.setInterpolator(new AccelerateDecelerateInterpolator());
            glow.start();
        }
    }

    private void startSubtleParticles() {
        new Handler().postDelayed(this::createSubtleParticleEffects, 3000);
    }

    private void createSubtleParticleEffects() {
        View[] smallElements = findSmallDecorationElements();
        for (View element : smallElements) {
            if (element != null) {
                ObjectAnimator pulse = ObjectAnimator.ofFloat(element, "alpha", 0.2f, 0.6f, 0.2f);
                pulse.setDuration(4000 + (int)(Math.random() * 2000));
                pulse.setRepeatCount(ObjectAnimator.INFINITE);
                pulse.setInterpolator(new AccelerateDecelerateInterpolator());
                pulse.start();
            }
        }
    }

    private View[] findSmallDecorationElements() {
        return new View[]{
                findViewById(R.id.particle_1),
                findViewById(R.id.particle_2),
                findViewById(R.id.particle_3),
                findViewById(R.id.particle_4)
        };
    }

    private void setupInputFocusEffects() {
        if (inputemail != null) {
            inputemail.setOnFocusChangeListener((v, hasFocus) -> animateInputFocus(v, hasFocus));
        }
        if (inputpassword != null) {
            inputpassword.setOnFocusChangeListener((v, hasFocus) -> animateInputFocus(v, hasFocus));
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

    private void performEnhancedError() {
        if (inputemail != null && inputpassword != null) {
            ObjectAnimator emailShake = ObjectAnimator.ofFloat(inputemail, "translationX", 0, 30, -30, 20, -20, 0);
            ObjectAnimator passwordShake = ObjectAnimator.ofFloat(inputpassword, "translationX", 0, -30, 30, -20, 20, 0);

            emailShake.setDuration(600);
            passwordShake.setDuration(600);
            emailShake.setInterpolator(new CycleInterpolator(2));
            passwordShake.setInterpolator(new CycleInterpolator(2));

            emailShake.start();
            passwordShake.start();

            performErrorColorFlash();
        }
    }

    private void performErrorColorFlash() {
        ValueAnimator colorFlash = ValueAnimator.ofFloat(0f, 0.3f, 0f);
        colorFlash.setDuration(400);
        colorFlash.addUpdateListener(animation -> {
            float alpha = (float) animation.getAnimatedValue();
            if (inputemail != null) {
                inputemail.setAlpha(1f - alpha * 0.2f);
            }
            if (inputpassword != null) {
                inputpassword.setAlpha(1f - alpha * 0.2f);
            }
        });
        colorFlash.start();
    }

    private void performValidationError() {
        if (inputemail != null && inputpassword != null) {
            ObjectAnimator emailPulse = ObjectAnimator.ofFloat(inputemail, "scaleX", 1f, 1.05f, 1f);
            ObjectAnimator passwordPulse = ObjectAnimator.ofFloat(inputpassword, "scaleX", 1f, 1.05f, 1f);

            emailPulse.setDuration(300);
            passwordPulse.setDuration(300);
            passwordPulse.setStartDelay(100);

            emailPulse.start();
            passwordPulse.start();
        }
    }

    private void performSuccessAnimation() {
        View logoElement = findViewById(R.id.logo_icon);
        if (logoElement == null) logoElement = findViewById(R.id.logo_container);

        if (logoElement != null) {
            ObjectAnimator celebrateX = ObjectAnimator.ofFloat(logoElement, "scaleX", 1f, 1.15f, 1f);
            ObjectAnimator celebrateY = ObjectAnimator.ofFloat(logoElement, "scaleY", 1f, 1.15f, 1f);
            ObjectAnimator spin = ObjectAnimator.ofFloat(logoElement, "rotation", 0f, 360f);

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
        View[] views = {inputemail, inputpassword, signup, resetpass};
        for (int i = 0; i < views.length; i++) {
            if (views[i] != null) {
                ObjectAnimator fadeOut = ObjectAnimator.ofFloat(views[i], "alpha", 1f, 0.3f);
                fadeOut.setDuration(600);
                fadeOut.setStartDelay(i * 100);
                fadeOut.start();
            }
        }
    }

    private void startLoadingAnimation() {
        if (signin != null) {
            ObjectAnimator pulse = ObjectAnimator.ofFloat(signin, "alpha", 1f, 0.6f, 1f);
            pulse.setDuration(1000);
            pulse.setRepeatCount(ObjectAnimator.INFINITE);
            pulse.start();
        }
    }

    private void performPageTransition() {
        View[] allViews = {inputemail, inputpassword, signin, signup, resetpass};

        for (int i = 0; i < allViews.length; i++) {
            if (allViews[i] != null) {
                ObjectAnimator slideOut = ObjectAnimator.ofFloat(allViews[i], "translationX", 0f, -400f);
                ObjectAnimator fadeOut = ObjectAnimator.ofFloat(allViews[i], "alpha", 1f, 0f);

                AnimatorSet exitSet = new AnimatorSet();
                exitSet.playTogether(slideOut, fadeOut);
                exitSet.setDuration(350);
                exitSet.setStartDelay(i * 50);
                exitSet.setInterpolator(new AccelerateDecelerateInterpolator());
                exitSet.start();
            }
        }
    }
}