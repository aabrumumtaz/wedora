package com.example.wedora;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class OnboardingActivity extends AppCompatActivity {

    public static final String PREFS_NAME = "WedoraPrefs";
    public static final String KEY_ONBOARD_DONE = "onboarding_completed";

    private TextView tvOnboardStep, tvOnboardTitle, tvOnboardDesc;
    private MaterialButton btnSkipOnboarding, btnNextOnboarding;
    private int currentIndex = 0;

    private final String[] steps = {
            "01 OF 03 • WEDORA ROYAL EDITORIAL",
            "02 OF 03 • COMPLETE WEDDING SUITE",
            "03 OF 03 • INTELLIGENT PLANNING"
    };

    private final String[] titles = {
            "Plan Your Dream Wedding.",
            "Manage Every Wedding Detail.",
            "Let AI Plan Your Perfect Celebration."
    };

    private final String[] descriptions = {
            "Curate Dholki, Mayun, Mehndi, Barat, and Walima with royal precision in one luxury editorial planner.",
            "Track events, venues, vendors, guest RSVPs, PKR budget, checklist, and bridal moodboard photos effortlessly.",
            "Generate smart timelines, vendor matches, budget splits, and Pakistani rasam guidance tailored to your celebration."
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        tvOnboardStep = findViewById(R.id.tvOnboardStep);
        tvOnboardTitle = findViewById(R.id.tvOnboardTitle);
        tvOnboardDesc = findViewById(R.id.tvOnboardDesc);
        btnSkipOnboarding = findViewById(R.id.btnSkipOnboarding);
        btnNextOnboarding = findViewById(R.id.btnNextOnboarding);

        renderSlide();

        btnSkipOnboarding.setOnClickListener(v -> completeAndGoToLogin());

        btnNextOnboarding.setOnClickListener(v -> {
            if (currentIndex < titles.length - 1) {
                currentIndex++;
                renderSlide();
            } else {
                completeAndGoToLogin();
            }
        });
    }

    private void renderSlide() {
        tvOnboardStep.setText(steps[currentIndex]);
        tvOnboardTitle.setText(titles[currentIndex]);
        tvOnboardDesc.setText(descriptions[currentIndex]);
        btnNextOnboarding.setText(currentIndex == titles.length - 1 ? "Get Started" : "Next");
    }

    private void completeAndGoToLogin() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_ONBOARD_DONE, true).apply();

        startActivity(new Intent(OnboardingActivity.this, LoginActivity.class));
        finish();
    }
}