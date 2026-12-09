package com.example.wedora;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class WeddingLookbookActivity extends AppCompatActivity {

    public static final String PREFS_BRIDAL = "wedora_bridal_atelier_prefs";
    public static final String KEY_SELECTED_EVENT = "selected_event";
    public static final String KEY_SELECTED_DRESS = "selected_dress";
    public static final String KEY_SELECTED_DRESS_IMAGE = "selected_dress_image";
    public static final String KEY_SELECTED_HAIRSTYLE = "selected_hairstyle";
    public static final String KEY_SELECTED_HAIRSTYLE_IMAGE = "selected_hairstyle_image";
    public static final String KEY_SELECTED_MAKEUP_LOOK = "selected_makeup_look";
    public static final String KEY_SELECTED_MUA = "selected_mua";
    public static final String KEY_SELECTED_STORE = "selected_store";
    public static final String KEY_SELECTED_PHOTOGRAPHER = "selected_photographer";
    public static final String KEY_FAV_DRESSES = "fav_dresses_json";
    public static final String KEY_SHORTLISTED_STORES = "shortlisted_stores_json";
    public static final String KEY_MUA_BOOKINGS = "mua_bookings_json";

    private static final String COLOR_BG = "#FAF6F0";
    private static final String COLOR_CARD = "#FFFFFF";
    private static final String COLOR_SOFT_CREAM = "#F7EFE2";
    private static final String COLOR_MAROON = "#5A1220";
    private static final String COLOR_GOLD = "#C6973F";
    private static final String COLOR_TEXT = "#2B2123";
    private static final String COLOR_MUTED = "#6E5C5F";

    private TextView tvLookBadge;
    private ImageView ivDressPreview;
    private TextView tvDressImageNote;
    private ImageView ivHairstylePreview;
    private TextView tvHairstyleNameLabel;
    private TextView tvHairstyleImageNote;
    private TextView tvSummaryDetails;
    private TextView tvAiTip;
    private TextView tvActivityCounts;

    private String currentEvent;
    private String currentDress;
    private String currentDressImage;
    private String currentHairstyle;
    private String currentHairstyleImage;
    private String currentMakeupLook;
    private String currentMua;
    private String currentStore;
    private String currentPhotographer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        loadBridalState();
        buildUi();
        renderFullLookCard();
        renderActivityCounts();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBridalState();
        renderFullLookCard();
        renderActivityCounts();
    }

    private void loadBridalState() {
        SharedPreferences prefs = getSharedPreferences(PREFS_BRIDAL, MODE_PRIVATE);
        currentEvent = prefs.getString(KEY_SELECTED_EVENT, "Barat");
        currentDress = prefs.getString(KEY_SELECTED_DRESS, "Royal Crimson Zardozi Barat Lehenga");
        currentDressImage = prefs.getString(KEY_SELECTED_DRESS_IMAGE, "");
        currentHairstyle = prefs.getString(KEY_SELECTED_HAIRSTYLE, "Royal Bridal Bun & Dupatta Anchor");
        currentHairstyleImage = prefs.getString(KEY_SELECTED_HAIRSTYLE_IMAGE, "");
        currentMakeupLook = prefs.getString(KEY_SELECTED_MAKEUP_LOOK, "Classic Bridal Glam");
        currentMua = prefs.getString(KEY_SELECTED_MUA, "Not selected yet");
        currentStore = prefs.getString(KEY_SELECTED_STORE, "Not selected yet");
        currentPhotographer = prefs.getString(KEY_SELECTED_PHOTOGRAPHER, "Not selected yet");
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
        tvTitle.setText("Wedding Lookbook & Full Look AI");
        tvTitle.setTextColor(Color.parseColor(COLOR_MAROON));
        tvTitle.setTextSize(19f);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setPadding(dp(12), 0, 0, 0);

        topBar.addView(btnBack);
        topBar.addView(tvTitle);
        root.addView(topBar);

        LinearLayout lookCard = new LinearLayout(this);
        lookCard.setOrientation(LinearLayout.VERTICAL);
        lookCard.setBackground(createPillBg(COLOR_CARD, COLOR_GOLD, 16, 1));
        lookCard.setPadding(dp(16), dp(14), dp(16), dp(16));
        LinearLayout.LayoutParams lookLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lookLp.topMargin = dp(14);
        lookCard.setLayoutParams(lookLp);

        tvLookBadge = new TextView(this);
        tvLookBadge.setTextColor(Color.parseColor(COLOR_GOLD));
        tvLookBadge.setTextSize(11f);
        tvLookBadge.setTypeface(null, Typeface.BOLD);
        lookCard.addView(tvLookBadge);

        TextView tvCardHeading = new TextView(this);
        tvCardHeading.setText("Curated Bridal Combination");
        tvCardHeading.setTextColor(Color.parseColor(COLOR_MAROON));
        tvCardHeading.setTextSize(18f);
        tvCardHeading.setTypeface(null, Typeface.BOLD);
        tvCardHeading.setPadding(0, dp(2), 0, dp(10));
        lookCard.addView(tvCardHeading);

        // 1. Dress Preview (Top)
        LinearLayout dressBox = new LinearLayout(this);
        dressBox.setOrientation(LinearLayout.VERTICAL);
        dressBox.setBackground(createPillBg(COLOR_SOFT_CREAM, COLOR_GOLD, 12, 1));
        dressBox.setPadding(dp(10), dp(10), dp(10), dp(10));
        LinearLayout.LayoutParams dressBoxLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dressBoxLp.bottomMargin = dp(10);
        dressBox.setLayoutParams(dressBoxLp);

        TextView tvDressHeading = new TextView(this);
        tvDressHeading.setText("SELECTED DRESS PREVIEW");
        tvDressHeading.setTextColor(Color.parseColor(COLOR_MAROON));
        tvDressHeading.setTextSize(11f);
        tvDressHeading.setTypeface(null, Typeface.BOLD);
        tvDressHeading.setPadding(0, 0, 0, dp(6));
        dressBox.addView(tvDressHeading);

        ivDressPreview = new ImageView(this);
        LinearLayout.LayoutParams dressImgLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(240));
        ivDressPreview.setLayoutParams(dressImgLp);
        ivDressPreview.setBackgroundColor(Color.parseColor(COLOR_CARD));
        ivDressPreview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        ivDressPreview.setAdjustViewBounds(true);
        dressBox.addView(ivDressPreview);

        tvDressImageNote = new TextView(this);
        tvDressImageNote.setTextColor(Color.parseColor(COLOR_MUTED));
        tvDressImageNote.setTextSize(11f);
        tvDressImageNote.setPadding(0, dp(6), 0, 0);
        dressBox.addView(tvDressImageNote);

        lookCard.addView(dressBox);

        // 2. Hairstyle Preview (Below Dress)
        LinearLayout hairBox = new LinearLayout(this);
        hairBox.setOrientation(LinearLayout.VERTICAL);
        hairBox.setBackground(createPillBg(COLOR_SOFT_CREAM, COLOR_GOLD, 12, 1));
        hairBox.setPadding(dp(10), dp(10), dp(10), dp(10));
        LinearLayout.LayoutParams hairBoxLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hairBoxLp.bottomMargin = dp(12);
        hairBox.setLayoutParams(hairBoxLp);

        TextView tvHairHeading = new TextView(this);
        tvHairHeading.setText("SELECTED HAIRSTYLE WITH DRESS");
        tvHairHeading.setTextColor(Color.parseColor(COLOR_MAROON));
        tvHairHeading.setTextSize(11f);
        tvHairHeading.setTypeface(null, Typeface.BOLD);
        hairBox.addView(tvHairHeading);

        tvHairstyleNameLabel = new TextView(this);
        tvHairstyleNameLabel.setTextColor(Color.parseColor(COLOR_TEXT));
        tvHairstyleNameLabel.setTextSize(14f);
        tvHairstyleNameLabel.setTypeface(null, Typeface.BOLD);
        tvHairstyleNameLabel.setPadding(0, dp(2), 0, dp(6));
        hairBox.addView(tvHairstyleNameLabel);

        ivHairstylePreview = new ImageView(this);
        LinearLayout.LayoutParams hairImgLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(220));
        ivHairstylePreview.setLayoutParams(hairImgLp);
        ivHairstylePreview.setBackgroundColor(Color.parseColor(COLOR_CARD));
        ivHairstylePreview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        ivHairstylePreview.setAdjustViewBounds(true);
        hairBox.addView(ivHairstylePreview);

        tvHairstyleImageNote = new TextView(this);
        tvHairstyleImageNote.setTextColor(Color.parseColor(COLOR_MUTED));
        tvHairstyleImageNote.setTextSize(11f);
        tvHairstyleImageNote.setPadding(0, dp(6), 0, 0);
        hairBox.addView(tvHairstyleImageNote);

        lookCard.addView(hairBox);

        // 3. Details Section (Below Hairstyle)
        tvSummaryDetails = new TextView(this);
        tvSummaryDetails.setTextColor(Color.parseColor(COLOR_TEXT));
        tvSummaryDetails.setTextSize(13f);
        tvSummaryDetails.setLineSpacing(dp(3), 1f);
        lookCard.addView(tvSummaryDetails);

        tvAiTip = new TextView(this);
        tvAiTip.setTextColor(Color.parseColor(COLOR_MUTED));
        tvAiTip.setTextSize(12f);
        tvAiTip.setLineSpacing(dp(2), 1f);
        tvAiTip.setPadding(0, dp(10), 0, dp(14));
        lookCard.addView(tvAiTip);

        Button btnGenerateLook = new Button(this);
        btnGenerateLook.setText("Generate / Refresh Full Look AI");
        btnGenerateLook.setTextColor(Color.WHITE);
        btnGenerateLook.setTextSize(13f);
        btnGenerateLook.setTypeface(null, Typeface.BOLD);
        btnGenerateLook.setAllCaps(false);
        btnGenerateLook.setMinHeight(dp(44));
        btnGenerateLook.setMinimumHeight(dp(44));
        btnGenerateLook.setBackground(createPillBg(COLOR_MAROON, COLOR_MAROON, 22, 1));
        btnGenerateLook.setOnClickListener(v -> {
            loadBridalState();
            renderFullLookCard();
            renderActivityCounts();
            Toast.makeText(this, "Full Look AI updated for " + currentEvent,
                    Toast.LENGTH_SHORT).show();
        });
        lookCard.addView(btnGenerateLook);

        root.addView(lookCard);

        LinearLayout activityCard = new LinearLayout(this);
        activityCard.setOrientation(LinearLayout.VERTICAL);
        activityCard.setBackground(createPillBg(COLOR_CARD, COLOR_GOLD, 16, 1));
        activityCard.setPadding(dp(16), dp(14), dp(16), dp(16));
        LinearLayout.LayoutParams actLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actLp.topMargin = dp(14);
        activityCard.setLayoutParams(actLp);

        TextView tvActTitle = new TextView(this);
        tvActTitle.setText("Saved Lookbook & Booking Activity");
        tvActTitle.setTextColor(Color.parseColor(COLOR_MAROON));
        tvActTitle.setTextSize(16f);
        tvActTitle.setTypeface(null, Typeface.BOLD);
        activityCard.addView(tvActTitle);

        tvActivityCounts = new TextView(this);
        tvActivityCounts.setTextColor(Color.parseColor(COLOR_TEXT));
        tvActivityCounts.setTextSize(13f);
        tvActivityCounts.setLineSpacing(dp(4), 1f);
        tvActivityCounts.setPadding(0, dp(8), 0, dp(12));
        activityCard.addView(tvActivityCounts);

        Button btnOpenAtelier = new Button(this);
        btnOpenAtelier.setText("Open Bridal Atelier & Dress / Hairstyle Studio");
        btnOpenAtelier.setTextColor(Color.WHITE);
        btnOpenAtelier.setTextSize(12f);
        btnOpenAtelier.setTypeface(null, Typeface.BOLD);
        btnOpenAtelier.setAllCaps(false);
        btnOpenAtelier.setMinHeight(dp(42));
        btnOpenAtelier.setMinimumHeight(dp(42));
        btnOpenAtelier.setBackground(createPillBg(COLOR_MAROON, COLOR_MAROON, 20, 1));
        btnOpenAtelier.setOnClickListener(v ->
                startActivity(new Intent(this, BridalAtelierStudioActivity.class)));
        activityCard.addView(btnOpenAtelier);

        root.addView(activityCard);

        scrollView.addView(root);
        setContentView(scrollView);
    }

    private void renderFullLookCard() {
        String safeEvent = currentEvent != null ? currentEvent : "Barat";
        String safeDress = currentDress != null ? currentDress : "";
        String safeHair = currentHairstyle != null ? currentHairstyle : "";

        tvLookBadge.setText("FULL LOOK AI  •  " + safeEvent.toUpperCase(Locale.ROOT));

        List<String> dressCandidates = buildDressCandidates(safeEvent, safeDress);
        int dressResId = resolveImageResId(currentDressImage, dressCandidates.toArray(new String[0]));
        if (dressResId != 0) {
            ivDressPreview.setVisibility(View.VISIBLE);
            ivDressPreview.setImageResource(dressResId);
            tvDressImageNote.setText("Selected Dress: " + safeDress);
        } else {
            ivDressPreview.setVisibility(View.GONE);
            tvDressImageNote.setText("Selected Dress: " + safeDress);
        }

        tvHairstyleNameLabel.setText(safeHair);
        List<String> hairCandidates = buildHairstyleCandidates(safeEvent, safeHair);
        int hairResId = resolveImageResId(currentHairstyleImage, hairCandidates.toArray(new String[0]));
        if (hairResId != 0) {
            ivHairstylePreview.setVisibility(View.VISIBLE);
            ivHairstylePreview.setImageResource(hairResId);
            tvHairstyleImageNote.setText("Paired hairstyle shown with " + safeDress);
        } else {
            ivHairstylePreview.setVisibility(View.GONE);
            tvHairstyleImageNote.setText("Paired hairstyle: " + safeHair);
        }

        tvSummaryDetails.setText(
                "Dress: " + safeDress
                        + "\nHairstyle: " + safeHair
                        + "\nMakeup Look: " + currentMakeupLook
                        + "\nMakeup Artist: " + currentMua
                        + "\nBridal Store: " + currentStore
                        + "\nPhotographer: " + currentPhotographer
        );

        tvAiTip.setText("AI Pairing Tip: See how \"" + safeHair
                + "\" complements \"" + safeDress + "\" for " + safeEvent
                + ", and keep jewellery & dupatta drape balanced for photos.");
    }

    private List<String> buildDressCandidates(String event, String dressName) {
        List<String> list = new ArrayList<>();
        String ev = sanitizeKey(event);
        String dr = dressName.toLowerCase(Locale.ROOT);

        if (dr.contains("walima")) {
            if (dr.contains("lehenga")) {
                list.add("dress_walima_lehenga_1");
                list.add("dress_walima_gown_1");
            } else {
                list.add("dress_walima_gown_1");
                list.add("dress_walima_lehenga_1");
            }
        } else if (dr.contains("mehndi")) {
            if (dr.contains("sharara")) {
                list.add("dress_mehndi_sharara_1");
                list.add("dress_mehndi_lehenga_1");
            } else {
                list.add("dress_mehndi_lehenga_1");
                list.add("dress_mehndi_sharara_1");
            }
        } else if (dr.contains("dholki")) {
            if (dr.contains("sharara")) {
                list.add("dress_dholki_sharara_1");
                list.add("dress_dholki_anarkali_1");
            } else {
                list.add("dress_dholki_anarkali_1");
                list.add("dress_dholki_sharara_1");
            }
        } else if (dr.contains("barat")) {
            if (dr.contains("gown")) {
                list.add("dress_barat_gown_1");
                list.add("dress_barat_lehenga_1");
                list.add("dress_barat_lehenga_2");
            } else {
                list.add("dress_barat_lehenga_1");
                list.add("dress_barat_lehenga_2");
                list.add("dress_barat_gown_1");
            }
        }

        if ("walima".equals(ev)) {
            list.add("dress_walima_gown_1");
            list.add("dress_walima_lehenga_1");
        } else if ("mehndi".equals(ev)) {
            list.add("dress_mehndi_lehenga_1");
            list.add("dress_mehndi_sharara_1");
        } else if ("dholki".equals(ev)) {
            list.add("dress_dholki_anarkali_1");
            list.add("dress_dholki_sharara_1");
        } else {
            list.add("dress_barat_lehenga_1");
            list.add("dress_barat_lehenga_2");
            list.add("dress_barat_gown_1");
        }

        return list;
    }

    private List<String> buildHairstyleCandidates(String event, String hairName) {
        List<String> list = new ArrayList<>();
        String ev = sanitizeKey(event);
        String hr = hairName.toLowerCase(Locale.ROOT);

        if (hr.contains("walima")) {
            if (hr.contains("wave")) {
                list.add("hairstyle_walima_soft_waves");
                list.add("hairstyle_walima_sleek_bun");
            } else {
                list.add("hairstyle_walima_sleek_bun");
                list.add("hairstyle_walima_soft_waves");
            }
        } else if (hr.contains("mehndi")) {
            if (hr.contains("half")) {
                list.add("hairstyle_mehndi_half_up");
                list.add("hairstyle_mehndi_gajra_bun");
            } else {
                list.add("hairstyle_mehndi_gajra_bun");
                list.add("hairstyle_mehndi_half_up");
            }
        } else if (hr.contains("dholki")) {
            if (hr.contains("wave")) {
                list.add("hairstyle_dholki_waves");
                list.add("hairstyle_dholki_braid");
            } else {
                list.add("hairstyle_dholki_braid");
                list.add("hairstyle_dholki_waves");
            }
        } else if (hr.contains("barat")) {
            list.add("hairstyle_barat_sculpted_updo");
        }

        if ("walima".equals(ev)) {
            list.add("hairstyle_walima_sleek_bun");
            list.add("hairstyle_walima_soft_waves");
        } else if ("mehndi".equals(ev)) {
            list.add("hairstyle_mehndi_gajra_bun");
            list.add("hairstyle_mehndi_half_up");
        } else if ("dholki".equals(ev)) {
            list.add("hairstyle_dholki_braid");
            list.add("hairstyle_dholki_waves");
        } else {
            list.add("hairstyle_barat_sculpted_updo");
        }

        return list;
    }

    private void renderActivityCounts() {
        SharedPreferences prefs = getSharedPreferences(PREFS_BRIDAL, MODE_PRIVATE);
        int favCount = countJsonArray(prefs.getString(KEY_FAV_DRESSES, "[]"));
        int storeCount = countJsonArray(prefs.getString(KEY_SHORTLISTED_STORES, "[]"));
        int bookingCount = countJsonArray(prefs.getString(KEY_MUA_BOOKINGS, "[]"));

        Set<String> activeSelections = new HashSet<>();
        if (!"Not selected yet".equals(currentMua)) activeSelections.add(currentMua);
        if (!"Not selected yet".equals(currentStore)) activeSelections.add(currentStore);
        if (!"Not selected yet".equals(currentPhotographer)) activeSelections.add(currentPhotographer);

        tvActivityCounts.setText(
                "• Favourite Dresses Saved: " + favCount
                        + "\n• Shortlisted Bridal Stores: " + storeCount
                        + "\n• Makeup Artist Booking Requests: " + bookingCount
                        + "\n• Active Look Selections: " + activeSelections.size()
        );
    }

    private int resolveImageResId(String explicitName, String[] fallbackNames) {
        if (explicitName != null && !explicitName.trim().isEmpty()) {
            String cleanExplicit = explicitName.trim().replaceAll("\\.[a-zA-Z0-9]+$", "");
            int id = getResources().getIdentifier(cleanExplicit, "drawable", getPackageName());
            if (id != 0) return id;
        }
        if (fallbackNames != null) {
            for (String candidate : fallbackNames) {
                if (candidate != null && !candidate.isEmpty()) {
                    int id = getResources().getIdentifier(candidate, "drawable", getPackageName());
                    if (id != 0) return id;
                }
            }
        }
        return 0;
    }

    private String sanitizeKey(String text) {
        if (text == null) return "";
        return text.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_+|_+$", "");
    }

    private int countJsonArray(String rawJson) {
        try {
            return new JSONArray(rawJson).length();
        } catch (Exception ignored) {
            return 0;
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