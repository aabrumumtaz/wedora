package com.example.wedora;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class BridalAtelierStudioActivity extends AppCompatActivity {

    public static final String PREFS_LOOKBOOK = "wedora_lookbook_prefs";
    public static final String KEY_SELECTED_DRESS_TITLE = "selected_dress_title";
    public static final String KEY_SELECTED_DRESS_EVENT = "selected_dress_event";
    public static final String KEY_SELECTED_HAIRSTYLE = "selected_hairstyle";
    public static final String KEY_SELECTED_MAKEUP = "selected_makeup";
    public static final String KEY_SELECTED_ARTIST = "selected_artist";
    public static final String KEY_SELECTED_PHOTOGRAPHER = "selected_photographer";

    private static final String COLOR_BG = "#FAF6F0";
    private static final String COLOR_CARD = "#FFFFFF";
    private static final String COLOR_SOFT_CREAM = "#F7EFE2";
    private static final String COLOR_MAROON = "#5A1220";
    private static final String COLOR_GOLD = "#C6973F";
    private static final String COLOR_TEXT = "#2B2123";
    private static final String COLOR_MUTED = "#6E5C5F";

    private TextView tvCurrentSelectionSummary;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            buildUi();
        } catch (Throwable e) {
            Toast.makeText(this, "Atelier Studio load error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            syncLookbookPrefs();
            refreshCurrentSelectionSummary();
        } catch (Throwable ignored) {
        }
    }

    private void syncLookbookPrefs() {
        SharedPreferences lookPrefs = getSharedPreferences(PREFS_LOOKBOOK, MODE_PRIVATE);
        SharedPreferences atelierPrefs = getSharedPreferences(WeddingLookbookActivity.PREFS_BRIDAL, MODE_PRIVATE);

        String dress = lookPrefs.getString(KEY_SELECTED_DRESS_TITLE, "");
        String event = lookPrefs.getString(KEY_SELECTED_DRESS_EVENT, "");
        String hair = lookPrefs.getString(KEY_SELECTED_HAIRSTYLE, "");
        String makeup = lookPrefs.getString(KEY_SELECTED_MAKEUP, "");
        String artist = lookPrefs.getString(KEY_SELECTED_ARTIST, "");
        String photographer = lookPrefs.getString(KEY_SELECTED_PHOTOGRAPHER, "");

        SharedPreferences.Editor atelierEditor = atelierPrefs.edit();
        if (!dress.trim().isEmpty()) {
            atelierEditor.putString(WeddingLookbookActivity.KEY_SELECTED_DRESS, dress.trim());
        }
        if (!event.trim().isEmpty()) {
            atelierEditor.putString(WeddingLookbookActivity.KEY_SELECTED_EVENT, event.trim());
        }
        if (!hair.trim().isEmpty()) {
            atelierEditor.putString(WeddingLookbookActivity.KEY_SELECTED_HAIRSTYLE, hair.trim());
        }
        if (!makeup.trim().isEmpty()) {
            atelierEditor.putString(WeddingLookbookActivity.KEY_SELECTED_MAKEUP_LOOK, makeup.trim());
        }
        if (!artist.trim().isEmpty()) {
            atelierEditor.putString(WeddingLookbookActivity.KEY_SELECTED_MUA, artist.trim());
        }
        if (!photographer.trim().isEmpty()) {
            atelierEditor.putString(WeddingLookbookActivity.KEY_SELECTED_PHOTOGRAPHER, photographer.trim());
        }
        atelierEditor.apply();
    }

    private void buildUi() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.parseColor(COLOR_BG));
        scrollView.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(32));

        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);

        Button btnBack = new Button(this);
        btnBack.setText("←");
        btnBack.setTextColor(Color.parseColor(COLOR_MAROON));
        btnBack.setTextSize(16f);
        btnBack.setTypeface(null, Typeface.BOLD);
        btnBack.setAllCaps(false);
        btnBack.setMinWidth(dp(42));
        btnBack.setMinimumWidth(dp(42));
        btnBack.setMinHeight(dp(40));
        btnBack.setMinimumHeight(dp(40));
        btnBack.setPadding(dp(8), dp(4), dp(8), dp(4));
        btnBack.setBackground(createPillBg(COLOR_SOFT_CREAM, COLOR_GOLD, 10, 1));
        btnBack.setOnClickListener(v -> finish());

        TextView tvTitle = new TextView(this);
        tvTitle.setText("Bridal Atelier Studio");
        tvTitle.setTextColor(Color.parseColor(COLOR_MAROON));
        tvTitle.setTextSize(20f);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setPadding(dp(12), 0, 0, 0);

        topBar.addView(btnBack);
        topBar.addView(tvTitle);
        root.addView(topBar);

        TextView tvSubtitle = new TextView(this);
        tvSubtitle.setText("Curate your Wedding Dress, Hairstyle, Makeup, Makeup Artist, Photographer & Full Look AI in one place.");
        tvSubtitle.setTextColor(Color.parseColor(COLOR_MUTED));
        tvSubtitle.setTextSize(13f);
        tvSubtitle.setPadding(0, dp(8), 0, dp(14));
        root.addView(tvSubtitle);

        LinearLayout summaryCard = new LinearLayout(this);
        summaryCard.setOrientation(LinearLayout.VERTICAL);
        summaryCard.setBackground(createPillBg(COLOR_SOFT_CREAM, COLOR_GOLD, 14, 1));
        summaryCard.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams sumLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sumLp.bottomMargin = dp(16);
        summaryCard.setLayoutParams(sumLp);

        TextView tvSumHeader = new TextView(this);
        tvSumHeader.setText("CURRENT FULL LOOK SELECTION");
        tvSumHeader.setTextColor(Color.parseColor(COLOR_MAROON));
        tvSumHeader.setTextSize(11f);
        tvSumHeader.setTypeface(null, Typeface.BOLD);
        tvSumHeader.setLetterSpacing(0.08f);
        summaryCard.addView(tvSumHeader);

        tvCurrentSelectionSummary = new TextView(this);
        tvCurrentSelectionSummary.setTextColor(Color.parseColor(COLOR_TEXT));
        tvCurrentSelectionSummary.setTextSize(12f);
        tvCurrentSelectionSummary.setPadding(0, dp(6), 0, 0);
        summaryCard.addView(tvCurrentSelectionSummary);

        root.addView(summaryCard);

        root.addView(buildModuleCard(
                "1. Wedding Dresses",
                "Explore Dholki, Mehndi, Barat & Walima dresses with pictures, prices, sizes & favourites.",
                "Open Dresses",
                () -> openActivity("com.example.wedora.WeddingDressesActivity", "Wedding Dresses")));

        root.addView(buildModuleCard(
                "2. Bridal Hairstyles",
                "Choose classic bridal bun, soft curls, floral mehndi braid or sleek reception waves.",
                "Select Hairstyle",
                () -> openActivity("com.example.wedora.HairstyleSelectionActivity", "Bridal Hairstyles (Next Step)")));

        root.addView(buildModuleCard(
                "3. Makeup & TFLite Look Scanner",
                "Scan makeup inspiration with TFLite AI or pick Dholki, Mehndi, Barat & Walima makeup looks.",
                "Open Makeup & AI Scanner",
                () -> openActivity("com.example.wedora.MakeupArtistFinderActivity", "Makeup Artist & Scanner")));

        root.addView(buildModuleCard(
                "4. Nearby Bridal Stores",
                "Check city-wise bridal boutiques, addresses, distance, price ranges & collections.",
                "Explore Stores",
                () -> openActivity("com.example.wedora.NearbyBridalStoresActivity", "Nearby Bridal Stores (Next Step)")));

        root.addView(buildModuleCard(
                "5. Wedding Photographer Finder",
                "Browse Traditional, Candid, Cinematic, Videography & Couple Portrait studios and request bookings.",
                "Find Photographers",
                () -> openActivity("com.example.wedora.PhotographerFinderActivity", "Photographer Finder (Next Step)")));

        root.addView(buildModuleCard(
                "6. Full Look AI & My Wedding Lookbook",
                "Combine your selected dress, makeup & hairstyle into a complete AI bridal look and view saved items.",
                "Generate Full Look AI",
                () -> {
                    syncLookbookPrefs();
                    openActivity("com.example.wedora.WeddingLookbookActivity", "Full Look AI & Lookbook (Next Step)");
                }));

        scrollView.addView(root);
        setContentView(scrollView);
        syncLookbookPrefs();
        refreshCurrentSelectionSummary();
    }

    private LinearLayout buildModuleCard(String title, String desc, String buttonText, Runnable action) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(createPillBg(COLOR_CARD, COLOR_GOLD, 16, 1));
        card.setPadding(dp(14), dp(14), dp(14), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(12);
        card.setLayoutParams(lp);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(title);
        tvTitle.setTextColor(Color.parseColor(COLOR_MAROON));
        tvTitle.setTextSize(16f);
        tvTitle.setTypeface(null, Typeface.BOLD);
        card.addView(tvTitle);

        TextView tvDesc = new TextView(this);
        tvDesc.setText(desc);
        tvDesc.setTextColor(Color.parseColor(COLOR_MUTED));
        tvDesc.setTextSize(12f);
        tvDesc.setPadding(0, dp(4), 0, dp(10));
        card.addView(tvDesc);

        Button btn = new Button(this);
        btn.setText(buttonText);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(12f);
        btn.setTypeface(null, Typeface.BOLD);
        btn.setAllCaps(false);
        btn.setMinHeight(dp(40));
        btn.setMinimumHeight(dp(40));
        btn.setBackground(createPillBg(COLOR_MAROON, COLOR_MAROON, 20, 1));
        btn.setOnClickListener(v -> action.run());
        card.addView(btn);

        return card;
    }

    private void refreshCurrentSelectionSummary() {
        if (tvCurrentSelectionSummary == null) return;
        SharedPreferences prefs = getSharedPreferences(PREFS_LOOKBOOK, MODE_PRIVATE);
        String dress = prefs.getString(KEY_SELECTED_DRESS_TITLE, "Not selected yet");
        String event = prefs.getString(KEY_SELECTED_DRESS_EVENT, "—");
        String hair = prefs.getString(KEY_SELECTED_HAIRSTYLE, "Not selected yet");
        String makeup = prefs.getString(KEY_SELECTED_MAKEUP, "Not selected yet");

        tvCurrentSelectionSummary.setText(
                "Event: " + event + "\n" +
                        "Dress: " + dress + "\n" +
                        "Hairstyle: " + hair + "\n" +
                        "Makeup: " + makeup
        );
    }

    private void openActivity(String className, String fallbackLabel) {
        try {
            Class<?> clazz = Class.forName(className);
            startActivity(new Intent(this, clazz));
        } catch (Exception e) {
            Toast.makeText(this, fallbackLabel + " — ab agle step mein add hoga!", Toast.LENGTH_SHORT).show();
        }
    }

    private GradientDrawable createPillBg(String fillHex, String strokeHex, int radiusDp, int strokeDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.parseColor(fillHex));
        gd.setCornerRadius(dp(radiusDp));
        gd.setStroke(dp(strokeDp), Color.parseColor(strokeHex));
        return gd;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}