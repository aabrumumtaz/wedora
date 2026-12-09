package com.example.wedora;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 2500L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(buildSplashScreen());

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (isFinishing() || isDestroyed()) return;

            if (FirebaseAuth.getInstance().getCurrentUser() != null) {
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
            } else {
                SharedPreferences prefs = getSharedPreferences(OnboardingActivity.PREFS_NAME, MODE_PRIVATE);
                boolean onboardDone = prefs.getBoolean(OnboardingActivity.KEY_ONBOARD_DONE, false);
                Class<?> target = onboardDone ? LoginActivity.class : OnboardingActivity.class;
                startActivity(new Intent(SplashActivity.this, target));
            }
            finish();
        }, SPLASH_DELAY_MS);
    }

    private View buildSplashScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(Color.parseColor("#FAF6F0"));
        root.setPadding(dp(28), dp(28), dp(28), dp(28));

        View goldTopRule = new View(this);
        goldTopRule.setBackgroundColor(Color.parseColor("#C6973F"));
        LinearLayout.LayoutParams ruleLp = new LinearLayout.LayoutParams(dp(72), dp(2));
        ruleLp.bottomMargin = dp(16);
        goldTopRule.setLayoutParams(ruleLp);

        TextView tvBrandName = new TextView(this);
        tvBrandName.setText("WEDORA");
        tvBrandName.setTextColor(Color.parseColor("#5A1220"));
        tvBrandName.setTextSize(38f);
        tvBrandName.setTypeface(Typeface.SERIF, Typeface.BOLD);
        tvBrandName.setLetterSpacing(0.18f);
        tvBrandName.setGravity(Gravity.CENTER);
        tvBrandName.setVisibility(View.VISIBLE);

        TextView tvTagline = new TextView(this);
        tvTagline.setText("ROYAL HERITAGE WEDDING ATELIER");
        tvTagline.setTextColor(Color.parseColor("#9C6B19"));
        tvTagline.setTextSize(12f);
        tvTagline.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        tvTagline.setLetterSpacing(0.14f);
        tvTagline.setGravity(Gravity.CENTER);
        tvTagline.setVisibility(View.VISIBLE);
        LinearLayout.LayoutParams tagLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        tagLp.topMargin = dp(8);
        tvTagline.setLayoutParams(tagLp);

        View goldBottomRule = new View(this);
        GradientDrawable lineGrad = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{
                        Color.TRANSPARENT,
                        Color.parseColor("#C6973F"),
                        Color.TRANSPARENT
                }
        );
        goldBottomRule.setBackground(lineGrad);
        LinearLayout.LayoutParams bottomLp = new LinearLayout.LayoutParams(dp(140), dp(2));
        bottomLp.topMargin = dp(18);
        goldBottomRule.setLayoutParams(bottomLp);

        root.addView(goldTopRule);
        root.addView(tvBrandName);
        root.addView(tvTagline);
        root.addView(goldBottomRule);

        return root;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}