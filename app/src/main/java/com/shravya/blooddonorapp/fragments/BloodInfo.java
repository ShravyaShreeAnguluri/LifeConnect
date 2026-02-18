package com.shravya.blooddonorapp.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.shravya.blooddonorapp.R;

public class BloodInfo extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.bloodinfo, container, false);

        // Set the activity title
        if (getActivity() != null) {
            getActivity().setTitle("Blood Donation Information");
        }

        // Initialize animations and interactions
        initializeAnimations(view);

        return view;
    }

    private void initializeAnimations(View rootView) {
        // Add fade-in animations for cards
        animateCardEntrance(rootView);

        // Add click listeners for expandable FAQ items (optional enhancement)
        setupFAQInteractions(rootView);
    }

    private void animateCardEntrance(View rootView) {
        // Find all card layouts and animate them
        LinearLayout benefitsCard = rootView.findViewById(R.id.benefits_card);
        LinearLayout eligibilityCard = rootView.findViewById(R.id.eligibility_card);
        LinearLayout faqCard = rootView.findViewById(R.id.faq_card);

        // Animate cards with staggered entrance
        animateViewFadeIn(benefitsCard, 300);
        animateViewFadeIn(eligibilityCard, 500);
        animateViewFadeIn(faqCard, 700);
    }

    private void animateViewFadeIn(View view, int delay) {
        if (view != null) {
            view.setAlpha(0f);
            view.setTranslationY(50f);

            ObjectAnimator fadeIn = ObjectAnimator.ofFloat(view, "alpha", 0f, 1f);
            ObjectAnimator slideUp = ObjectAnimator.ofFloat(view, "translationY", 50f, 0f);

            fadeIn.setDuration(600);
            slideUp.setDuration(600);

            fadeIn.setStartDelay(delay);
            slideUp.setStartDelay(delay);

            fadeIn.start();
            slideUp.start();
        }
    }

    private void setupFAQInteractions(View rootView) {
        // Optional: Add click listeners to FAQ items to expand/collapse details
        // This can be enhanced further based on your requirements

        // Example: Add ripple effect on FAQ item click
        setupFAQItemClick(rootView, R.id.faq_item_1);
        setupFAQItemClick(rootView, R.id.faq_item_2);
        setupFAQItemClick(rootView, R.id.faq_item_3);
        setupFAQItemClick(rootView, R.id.faq_item_4);
        setupFAQItemClick(rootView, R.id.faq_item_5);
    }

    private void setupFAQItemClick(View rootView, int faqItemId) {
        LinearLayout faqItem = rootView.findViewById(faqItemId);
        if (faqItem != null) {
            faqItem.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Add subtle animation feedback
                    animateItemClick(v);
                }
            });
        }
    }

    private void animateItemClick(View view) {
        // Create a subtle scale animation for user feedback
        ValueAnimator scaleDown = ValueAnimator.ofFloat(1f, 0.95f);
        ValueAnimator scaleUp = ValueAnimator.ofFloat(0.95f, 1f);

        scaleDown.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                float scale = (float) animation.getAnimatedValue();
                view.setScaleX(scale);
                view.setScaleY(scale);
            }
        });

        scaleUp.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                float scale = (float) animation.getAnimatedValue();
                view.setScaleX(scale);
                view.setScaleY(scale);
            }
        });

        scaleDown.setDuration(100);
        scaleUp.setDuration(100);

        scaleDown.start();
        scaleUp.setStartDelay(100);
        scaleUp.start();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh any dynamic content if needed
        updateDynamicContent();
    }

    private void updateDynamicContent() {
        // This method can be used to update any dynamic content
        // such as current donation statistics, recent updates, etc.

        if (getView() != null) {
            // Example: Update any dynamic text views here
            // TextView dynamicInfo = getView().findViewById(R.id.dynamic_info);
            // if (dynamicInfo != null) {
            //     dynamicInfo.setText("Updated information...");
            // }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Clean up any resources if needed
    }
}