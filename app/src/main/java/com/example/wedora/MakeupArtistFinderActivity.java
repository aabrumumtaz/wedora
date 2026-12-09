package com.example.wedora;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MakeupArtistFinderActivity extends AppCompatActivity {

    public static final String PREFS_LOOKBOOK = "wedora_lookbook_prefs";
    public static final String KEY_SELECTED_MAKEUP = "selected_makeup";
    public static final String KEY_SELECTED_MAKEUP_CATEGORY = "selected_makeup_category";
    public static final String KEY_SELECTED_ARTIST = "selected_artist";
    public static final String KEY_BOOKED_ARTIST_REQUESTS = "booked_artist_requests";

    private static final String COLOR_MAROON = "#5A1220";
    private static final String COLOR_GOLD_BORDER = "#C6973F";
    private static final String COLOR_BG = "#FAF6F0";
    private static final String COLOR_SOFT_CREAM = "#F7EFE2";
    private static final String COLOR_TEXT = "#2B2123";
    private static final String COLOR_MUTED = "#6E5C5F";
    private static final String COLOR_CHIP_INACTIVE = "#8C583A";

    private static class MakeupLookPreset {
        final String name;
        final String category;
        final String summary;

        MakeupLookPreset(String name, String category, String summary) {
            this.name = name;
            this.category = category;
            this.summary = summary;
        }
    }

    private static class MakeupArtistItem {
        final String name;
        final String city;
        final String rating;
        final String category;
        final String specialty;
        final String portfolio;
        final String chargesPackage;
        final String reviewsSummary;
        final String contact;

        MakeupArtistItem(String name, String city, String rating, String category,
                         String specialty, String portfolio, String chargesPackage,
                         String reviewsSummary, String contact) {
            this.name = name;
            this.city = city;
            this.rating = rating;
            this.category = category;
            this.specialty = specialty;
            this.portfolio = portfolio;
            this.chargesPackage = chargesPackage;
            this.reviewsSummary = reviewsSummary;
            this.contact = contact;
        }
    }

    private ImageView ivMakeupPreview;
    private TextView tvAiResult;
    private TextView tvSelectedMakeupBanner;
    private LinearLayout makeupLooksContainer;
    private LinearLayout artistsContainer;
    private MakeupStyleClassifier classifier;

    private final List<MakeupLookPreset> allLooks = new ArrayList<>();
    private final List<MakeupArtistItem> allArtists = new ArrayList<>();
    private final Map<String, Button> categoryButtons = new LinkedHashMap<>();

    private String activeCategory = "All";
    private String detectedStyleLabel = "Heavy_Bridal";
    private int detectedConfidence = 0;

    private final ActivityResultLauncher<String[]> pickMakeupPhotoLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    try {
                        getContentResolver().takePersistableUriPermission(
                                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (Exception ignored) {
                    }
                    handlePickedPhoto(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            classifier = new MakeupStyleClassifier(this);
        } catch (Exception e) {
            classifier = null;
        }

        seedMakeupLooks();
        seedMakeupArtists();
        buildUi();
        selectCategory("All");
        refreshSelectionBanner();
    }

    @Override
    protected void onDestroy() {
        if (classifier != null) {
            try {
                classifier.close();
            } catch (Exception ignored) {
            }
            classifier = null;
        }
        super.onDestroy();
    }

    private void seedMakeupLooks() {
        allLooks.clear();
        allLooks.add(new MakeupLookPreset(
                "Dholki Luminous Dewy Glam",
                "Dholki",
                "Soft peach & rose flush, luminous skin, fluttery lashes & warm lip tint."));
        allLooks.add(new MakeupLookPreset(
                "Mehndi Marigold & Gold Shimmer",
                "Mehndi",
                "Warm bronze-gold lids, kohl-defined eyes & glowing festive cheekbones."));
        allLooks.add(new MakeupLookPreset(
                "Barat Royal Crimson Bridal Glam",
                "Barat Bridal",
                "Long-wear velvet-matte complexion, sculpted contours, classic liner & rich berry/crimson lip."));
        allLooks.add(new MakeupLookPreset(
                "Walima Soft Champagne & Pearl Radiance",
                "Walima",
                "Glass-skin finish, champagne shimmer eyes, soft rose blush & satin nude-pink lip."));
    }

    private void seedMakeupArtists() {
        allArtists.clear();
        allArtists.add(new MakeupArtistItem(
                "Hina Tariq Bridal Studio",
                "Lahore",
                "4.9",
                "Barat Bridal",
                "Traditional crimson bridal glam, HD base & dupatta setting",
                "Portfolio: 120+ Barat & Walima brides • Featured crimson & gold lookbooks",
                "Package: PKR 85,000 - 140,000 (Includes lashes, hair styling & dupatta setting)",
                "Reviews: \"Dupatta setting stayed intact all night; base looked natural in flash.\"",
                "+92 300 4128910 • Gulberg / DHA Lahore"));

        allArtists.add(new MakeupArtistItem(
                "Zoya Kamal Makeup Lounge",
                "Islamabad",
                "4.8",
                "Barat Bridal",
                "Royal heavy bridal look, sculpted contours & long-wear finish",
                "Portfolio: 95+ luxury weddings • Sculpted bridal & formal evening glam",
                "Package: PKR 90,000 - 150,000 (Bridal glam + styling + touch-up kit)",
                "Reviews: \"Very calm team, punctual on Barat morning, zero cakey finish.\"",
                "+92 321 5540921 • F-7 Markaz, Islamabad"));

        allArtists.add(new MakeupArtistItem(
                "Meher Glow & Henna Artists",
                "Lahore",
                "4.8",
                "Mehndi",
                "Vibrant marigold & gold shimmer look with fresh floral styling",
                "Portfolio: 80+ Mehndi & Ubtan looks • Gold shimmer & floral hair pairing",
                "Package: PKR 45,000 - 75,000 (Mehndi glam + gajra/hair styling)",
                "Reviews: \"Loved the warm golden eye look and how well it matched my mehndi outfit.\"",
                "+92 333 4891204 • Model Town, Lahore"));

        allArtists.add(new MakeupArtistItem(
                "Sana Festive Glam",
                "Karachi",
                "4.7",
                "Mehndi",
                "Dewy festive glow, kohl eyes & playful bridal hair styling",
                "Portfolio: 70+ festive & mehndi events • Radiant skin & kohl eye gallery",
                "Package: PKR 40,000 - 70,000 (Festive makeup + hair styling)",
                "Reviews: \"Fresh dewy skin look that held up great in humidity.\"",
                "+92 301 2298745 • Clifton Block 2, Karachi"));

        allArtists.add(new MakeupArtistItem(
                "Noor Dholki & Party Stylists",
                "Rawalpindi",
                "4.7",
                "Dholki",
                "Soft luminous glam, warm tones & quick event-ready styling",
                "Portfolio: 110+ Dholki, Nikah & family events • Quick & glowing looks",
                "Package: PKR 25,000 - 45,000 (Event glam + blowout/braid styling)",
                "Reviews: \"Fast, friendly, and gave a soft glowing look for dholki night.\"",
                "+92 315 5109832 • Chaklala / Saddar, Rawalpindi"));

        allArtists.add(new MakeupArtistItem(
                "Areeba Soft Glam Atelier",
                "Lahore",
                "4.9",
                "Walima",
                "Soft rose & champagne bridal elegance with natural radiance",
                "Portfolio: 105+ Walima & reception brides • Pastel & champagne lookbook",
                "Package: PKR 70,000 - 115,000 (Walima bridal look + waves/bun styling)",
                "Reviews: \"Dreamy soft glam for Walima; looked so fresh in daylight and evening photos.\"",
                "+92 302 8475610 • MM Alam Road, Lahore"));

        allArtists.add(new MakeupArtistItem(
                "Rida Couture Makeup",
                "Islamabad",
                "4.8",
                "Walima",
                "Minimalist luxury bridal glam & soft waves for evening reception",
                "Portfolio: 65+ reception & Nikah looks • Clean luxury finish",
                "Package: PKR 65,000 - 110,000 (Reception makeup + hair styling)",
                "Reviews: \"Elegant, refined makeup without feeling heavy.\"",
                "+92 345 9012348 • E-7, Islamabad"));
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
        btnBack.setBackground(createPillBg(COLOR_SOFT_CREAM, COLOR_GOLD_BORDER, 10, 1));
        btnBack.setOnClickListener(v -> finish());

        TextView tvTitle = new TextView(this);
        tvTitle.setText("Makeup & Artist Finder");
        tvTitle.setTextColor(Color.parseColor(COLOR_MAROON));
        tvTitle.setTextSize(20f);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setPadding(dp(12), 0, 0, 0);

        topBar.addView(btnBack);
        topBar.addView(tvTitle);
        root.addView(topBar);

        TextView tvSubtitle = new TextView(this);
        tvSubtitle.setText("Scan makeup with TFLite, pick your look, and browse or book makeup artists");
        tvSubtitle.setTextColor(Color.parseColor(COLOR_MUTED));
        tvSubtitle.setTextSize(13f);
        tvSubtitle.setPadding(0, dp(6), 0, dp(10));
        root.addView(tvSubtitle);

        tvSelectedMakeupBanner = new TextView(this);
        tvSelectedMakeupBanner.setTextColor(Color.parseColor(COLOR_TEXT));
        tvSelectedMakeupBanner.setTextSize(12f);
        tvSelectedMakeupBanner.setBackground(createPillBg(COLOR_SOFT_CREAM, COLOR_GOLD_BORDER, 12, 1));
        tvSelectedMakeupBanner.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams banLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        banLp.bottomMargin = dp(12);
        tvSelectedMakeupBanner.setLayoutParams(banLp);
        root.addView(tvSelectedMakeupBanner);

        LinearLayout scannerCard = new LinearLayout(this);
        scannerCard.setOrientation(LinearLayout.VERTICAL);
        scannerCard.setBackground(createPillBg("#FFFFFF", COLOR_GOLD_BORDER, 16, 1));
        scannerCard.setPadding(dp(14), dp(14), dp(14), dp(14));

        ivMakeupPreview = new ImageView(this);
        LinearLayout.LayoutParams imgLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(240));
        imgLp.bottomMargin = dp(12);
        ivMakeupPreview.setLayoutParams(imgLp);
        ivMakeupPreview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        ivMakeupPreview.setAdjustViewBounds(true);
        ivMakeupPreview.setBackgroundColor(Color.parseColor(COLOR_SOFT_CREAM));
        ivMakeupPreview.setImageResource(android.R.drawable.ic_menu_gallery);
        scannerCard.addView(ivMakeupPreview);

        Button btnPickPhoto = new Button(this);
        btnPickPhoto.setText("Select Makeup Photo & Match Style");
        btnPickPhoto.setTextColor(Color.WHITE);
        btnPickPhoto.setAllCaps(false);
        btnPickPhoto.setTypeface(null, Typeface.BOLD);
        btnPickPhoto.setBackground(createPillBg(COLOR_MAROON, COLOR_MAROON, 24, 1));
        LinearLayout.LayoutParams pickLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(46));
        btnPickPhoto.setLayoutParams(pickLp);
        btnPickPhoto.setOnClickListener(v -> pickMakeupPhotoLauncher.launch(new String[]{"image/*"}));
        scannerCard.addView(btnPickPhoto);

        tvAiResult = new TextView(this);
        tvAiResult.setText("Pick a makeup look photo to detect style and recommend artists.");
        tvAiResult.setTextColor(Color.parseColor(COLOR_TEXT));
        tvAiResult.setTextSize(13f);
        LinearLayout.LayoutParams resLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        resLp.topMargin = dp(10);
        tvAiResult.setLayoutParams(resLp);
        scannerCard.addView(tvAiResult);

        Button btnUseScannedStyle = new Button(this);
        btnUseScannedStyle.setText("Save Scanned Style For Full Look");
        btnUseScannedStyle.setTextColor(Color.parseColor(COLOR_MAROON));
        btnUseScannedStyle.setTextSize(12f);
        btnUseScannedStyle.setAllCaps(false);
        btnUseScannedStyle.setTypeface(null, Typeface.BOLD);
        btnUseScannedStyle.setBackground(createPillBg(COLOR_SOFT_CREAM, COLOR_MAROON, 20, 1));
        LinearLayout.LayoutParams scanSaveLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        scanSaveLp.topMargin = dp(8);
        btnUseScannedStyle.setLayoutParams(scanSaveLp);
        btnUseScannedStyle.setOnClickListener(v -> {
            String labelToSave = detectedStyleLabel + " (" + detectedConfidence + "% AI Match)";
            saveSelectedMakeup(labelToSave, activeCategory);
        });
        scannerCard.addView(btnUseScannedStyle);

        root.addView(scannerCard);

        TextView tvLooksHeading = new TextView(this);
        tvLooksHeading.setText("Choose Makeup Look For Full Look");
        tvLooksHeading.setTextColor(Color.parseColor(COLOR_MAROON));
        tvLooksHeading.setTextSize(16f);
        tvLooksHeading.setTypeface(null, Typeface.BOLD);
        tvLooksHeading.setPadding(0, dp(18), 0, dp(8));
        root.addView(tvLooksHeading);

        makeupLooksContainer = new LinearLayout(this);
        makeupLooksContainer.setOrientation(LinearLayout.VERTICAL);
        root.addView(makeupLooksContainer);

        TextView tvFilterLabel = new TextView(this);
        tvFilterLabel.setText("Makeup Artists — Filter by Category");
        tvFilterLabel.setTextColor(Color.parseColor(COLOR_MAROON));
        tvFilterLabel.setTextSize(16f);
        tvFilterLabel.setTypeface(null, Typeface.BOLD);
        tvFilterLabel.setPadding(0, dp(16), 0, dp(10));
        root.addView(tvFilterLabel);

        categoryButtons.clear();

        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        row1.setGravity(Gravity.CENTER_VERTICAL);
        row1.addView(makeCategoryButton("All"));
        row1.addView(makeCategoryButton("Dholki"));
        row1.addView(makeCategoryButton("Mehndi"));
        root.addView(row1);

        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        row2.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams r2Lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        r2Lp.topMargin = dp(8);
        row2.setLayoutParams(r2Lp);
        row2.addView(makeCategoryButton("Barat Bridal"));
        row2.addView(makeCategoryButton("Walima"));
        root.addView(row2);

        artistsContainer = new LinearLayout(this);
        artistsContainer.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams listLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        listLp.topMargin = dp(14);
        artistsContainer.setLayoutParams(listLp);
        root.addView(artistsContainer);

        scrollView.addView(root);
        setContentView(scrollView);
    }

    private Button makeCategoryButton(final String categoryName) {
        Button btn = new Button(this);
        btn.setText(categoryName);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(13f);
        btn.setTypeface(null, Typeface.BOLD);
        btn.setAllCaps(false);
        btn.setMinHeight(dp(42));
        btn.setMinimumHeight(dp(42));
        btn.setPadding(dp(14), dp(8), dp(14), dp(8));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.rightMargin = dp(8);
        btn.setLayoutParams(lp);

        btn.setOnClickListener(v -> selectCategory(categoryName));
        categoryButtons.put(categoryName, btn);
        return btn;
    }

    private void selectCategory(String categoryName) {
        activeCategory = categoryName;

        for (Map.Entry<String, Button> entry : categoryButtons.entrySet()) {
            String key = entry.getKey();
            Button btn = entry.getValue();
            boolean isSelected = key.equalsIgnoreCase(categoryName);
            if (isSelected) {
                btn.setBackground(createPillBg(COLOR_MAROON, COLOR_MAROON, 22, 1));
                btn.setTextColor(Color.WHITE);
            } else {
                btn.setBackground(createPillBg(COLOR_CHIP_INACTIVE, COLOR_CHIP_INACTIVE, 22, 1));
                btn.setTextColor(Color.parseColor("#FFF8EE"));
            }
        }

        renderMakeupLooks();
        renderFilteredArtists();
    }

    private void saveSelectedMakeup(String makeupTitle, String category) {
        getSharedPreferences(PREFS_LOOKBOOK, MODE_PRIVATE)
                .edit()
                .putString(KEY_SELECTED_MAKEUP, makeupTitle)
                .putString(KEY_SELECTED_MAKEUP_CATEGORY, category)
                .apply();
        Toast.makeText(this, "Selected Makeup For Full Look: " + makeupTitle, Toast.LENGTH_SHORT).show();
        refreshSelectionBanner();
        renderMakeupLooks();
    }

    private void saveSelectedArtist(String artistName) {
        getSharedPreferences(PREFS_LOOKBOOK, MODE_PRIVATE)
                .edit()
                .putString(KEY_SELECTED_ARTIST, artistName)
                .apply();
        Toast.makeText(this, "Selected Artist: " + artistName, Toast.LENGTH_SHORT).show();
        refreshSelectionBanner();
        renderFilteredArtists();
    }

    private void refreshSelectionBanner() {
        if (tvSelectedMakeupBanner == null) return;
        SharedPreferences prefs = getSharedPreferences(PREFS_LOOKBOOK, MODE_PRIVATE);
        String makeup = prefs.getString(KEY_SELECTED_MAKEUP, "Not selected yet");
        String artist = prefs.getString(KEY_SELECTED_ARTIST, "Not selected yet");
        tvSelectedMakeupBanner.setText("Selected Makeup: " + makeup + "\nSelected Artist: " + artist);
    }

    private void renderMakeupLooks() {
        if (makeupLooksContainer == null) return;
        makeupLooksContainer.removeAllViews();

        SharedPreferences prefs = getSharedPreferences(PREFS_LOOKBOOK, MODE_PRIVATE);
        String currentMakeup = prefs.getString(KEY_SELECTED_MAKEUP, "");

        for (MakeupLookPreset look : allLooks) {
            if (!"All".equalsIgnoreCase(activeCategory) && !look.category.equalsIgnoreCase(activeCategory)) {
                continue;
            }

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(createPillBg("#FFFFFF", COLOR_GOLD_BORDER, 14, 1));
            card.setPadding(dp(12), dp(12), dp(12), dp(12));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dp(10);
            card.setLayoutParams(lp);

            TextView tvCat = new TextView(this);
            tvCat.setText(look.category.toUpperCase(Locale.ROOT));
            tvCat.setTextColor(Color.parseColor(COLOR_GOLD_BORDER));
            tvCat.setTextSize(11f);
            tvCat.setTypeface(null, Typeface.BOLD);
            card.addView(tvCat);

            TextView tvName = new TextView(this);
            tvName.setText(look.name);
            tvName.setTextColor(Color.parseColor(COLOR_MAROON));
            tvName.setTextSize(15f);
            tvName.setTypeface(null, Typeface.BOLD);
            card.addView(tvName);

            TextView tvSum = new TextView(this);
            tvSum.setText(look.summary);
            tvSum.setTextColor(Color.parseColor(COLOR_MUTED));
            tvSum.setTextSize(12f);
            tvSum.setPadding(0, dp(3), 0, dp(8));
            card.addView(tvSum);

            boolean selected = look.name.equalsIgnoreCase(currentMakeup);
            Button btnPick = new Button(this);
            btnPick.setText(selected ? "✓ Selected For Full Look" : "Select Makeup For Full Look");
            btnPick.setTextColor(Color.WHITE);
            btnPick.setTextSize(12f);
            btnPick.setTypeface(null, Typeface.BOLD);
            btnPick.setAllCaps(false);
            btnPick.setMinHeight(dp(38));
            btnPick.setMinimumHeight(dp(38));
            btnPick.setBackground(createPillBg(
                    selected ? COLOR_CHIP_INACTIVE : COLOR_MAROON,
                    selected ? COLOR_CHIP_INACTIVE : COLOR_MAROON,
                    18, 1));
            btnPick.setOnClickListener(v -> saveSelectedMakeup(look.name, look.category));
            card.addView(btnPick);

            makeupLooksContainer.addView(card);
        }
    }

    private void handlePickedPhoto(Uri uri) {
        try {
            int reqW = Math.max(1, getResources().getDisplayMetrics().widthPixels);
            int reqH = Math.max(1, dp(240));
            Bitmap bmp = decodeSampledUri(uri, reqW, reqH);
            if (bmp == null) {
                Toast.makeText(this, "Could not load selected image", Toast.LENGTH_SHORT).show();
                return;
            }
            ivMakeupPreview.setImageBitmap(bmp);

            if (classifier == null) {
                tvAiResult.setText("TFLite classifier unavailable. Select a category below to browse makeup artists.");
                return;
            }

            MakeupStyleClassifier.PredictionResult result = classifier.classify(bmp);
            String label = (result != null && result.styleLabel != null && !result.styleLabel.trim().isEmpty())
                    ? result.styleLabel.trim()
                    : "Heavy_Bridal";
            int confPct = result != null ? result.confidencePercent : 0;
            detectedStyleLabel = label;
            detectedConfidence = confPct;
            String recommendedCategory = mapStyleToCategory(label);

            StringBuilder scoresText = new StringBuilder();
            if (result != null && result.allScores != null && !result.allScores.isEmpty()) {
                for (Map.Entry<String, Integer> entry : result.allScores.entrySet()) {
                    if (scoresText.length() > 0) scoresText.append(" • ");
                    scoresText.append(entry.getKey()).append(": ").append(entry.getValue()).append("%");
                }
            }

            String summary = "Matched Style: " + label + " (" + confPct + "%)"
                    + "\nRecommended Category: " + recommendedCategory;
            if (scoresText.length() > 0) {
                summary += "\nModel Scores: " + scoresText;
            }
            tvAiResult.setText(summary);

            selectCategory(recommendedCategory);
        } catch (Exception e) {
            Toast.makeText(this, "Error scanning photo: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private String mapStyleToCategory(String rawLabel) {
        String lower = rawLabel.toLowerCase(Locale.ROOT);
        if (lower.contains("dholki")) {
            return "Dholki";
        }
        if (lower.contains("mehndi") || lower.contains("festive") || lower.contains("vibrant")) {
            return "Mehndi";
        }
        if (lower.contains("soft") || lower.contains("glam") || lower.contains("walima") || lower.contains("subtle")) {
            return "Walima";
        }
        return "Barat Bridal";
    }

    private void renderFilteredArtists() {
        if (artistsContainer == null) return;
        artistsContainer.removeAllViews();

        SharedPreferences prefs = getSharedPreferences(PREFS_LOOKBOOK, MODE_PRIVATE);
        String selectedArtist = prefs.getString(KEY_SELECTED_ARTIST, "");

        List<MakeupArtistItem> filtered = new ArrayList<>();
        for (MakeupArtistItem artist : allArtists) {
            if ("All".equalsIgnoreCase(activeCategory)
                    || artist.category.equalsIgnoreCase(activeCategory)) {
                filtered.add(artist);
            }
        }

        if (filtered.isEmpty()) {
            TextView emptyTv = new TextView(this);
            emptyTv.setText("No makeup artists found for " + activeCategory + ".");
            emptyTv.setTextColor(Color.parseColor(COLOR_MUTED));
            emptyTv.setTextSize(13f);
            artistsContainer.addView(emptyTv);
            return;
        }

        for (final MakeupArtistItem artist : filtered) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(createPillBg("#FFFFFF", COLOR_GOLD_BORDER, 16, 1));
            card.setPadding(dp(14), dp(14), dp(14), dp(14));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dp(12);
            card.setLayoutParams(lp);

            TextView tvBadge = new TextView(this);
            tvBadge.setText("MAKEUP ARTIST  •  ★ " + artist.rating + "  •  " + artist.city);
            tvBadge.setTextColor(Color.parseColor(COLOR_MAROON));
            tvBadge.setTextSize(11f);
            tvBadge.setTypeface(null, Typeface.BOLD);
            card.addView(tvBadge);

            TextView tvName = new TextView(this);
            tvName.setText(artist.name);
            tvName.setTextColor(Color.parseColor(COLOR_MAROON));
            tvName.setTextSize(17f);
            tvName.setTypeface(null, Typeface.BOLD);
            tvName.setPadding(0, dp(4), 0, dp(2));
            card.addView(tvName);

            TextView tvCat = new TextView(this);
            tvCat.setText("Category: " + artist.category);
            tvCat.setTextColor(Color.parseColor(COLOR_TEXT));
            tvCat.setTextSize(13f);
            tvCat.setTypeface(null, Typeface.BOLD);
            card.addView(tvCat);

            TextView tvSpec = new TextView(this);
            tvSpec.setText(artist.specialty);
            tvSpec.setTextColor(Color.parseColor(COLOR_MUTED));
            tvSpec.setTextSize(12f);
            tvSpec.setPadding(0, dp(3), 0, dp(3));
            card.addView(tvSpec);

            TextView tvPortfolio = new TextView(this);
            tvPortfolio.setText(artist.portfolio);
            tvPortfolio.setTextColor(Color.parseColor(COLOR_TEXT));
            tvPortfolio.setTextSize(12f);
            tvPortfolio.setPadding(0, dp(2), 0, dp(2));
            card.addView(tvPortfolio);

            TextView tvCharges = new TextView(this);
            tvCharges.setText(artist.chargesPackage);
            tvCharges.setTextColor(Color.parseColor(COLOR_MAROON));
            tvCharges.setTextSize(12f);
            tvCharges.setTypeface(null, Typeface.BOLD);
            tvCharges.setPadding(0, dp(2), 0, dp(2));
            card.addView(tvCharges);

            TextView tvReviews = new TextView(this);
            tvReviews.setText(artist.reviewsSummary);
            tvReviews.setTextColor(Color.parseColor(COLOR_MUTED));
            tvReviews.setTextSize(12f);
            tvReviews.setPadding(0, dp(2), 0, dp(2));
            card.addView(tvReviews);

            TextView tvContact = new TextView(this);
            tvContact.setText("Contact & Location: " + artist.contact);
            tvContact.setTextColor(Color.parseColor(COLOR_TEXT));
            tvContact.setTextSize(12f);
            tvContact.setPadding(0, dp(2), 0, dp(10));
            card.addView(tvContact);

            LinearLayout btnRow = new LinearLayout(this);
            btnRow.setOrientation(LinearLayout.HORIZONTAL);

            boolean isArtistChosen = artist.name.equalsIgnoreCase(selectedArtist);
            Button btnSelectArtist = new Button(this);
            btnSelectArtist.setText(isArtistChosen ? "✓ Artist Selected" : "Select Artist");
            btnSelectArtist.setTextColor(Color.WHITE);
            btnSelectArtist.setTextSize(12f);
            btnSelectArtist.setTypeface(null, Typeface.BOLD);
            btnSelectArtist.setAllCaps(false);
            btnSelectArtist.setMinHeight(dp(40));
            btnSelectArtist.setMinimumHeight(dp(40));
            btnSelectArtist.setBackground(createPillBg(
                    isArtistChosen ? COLOR_CHIP_INACTIVE : COLOR_MAROON,
                    isArtistChosen ? COLOR_CHIP_INACTIVE : COLOR_MAROON,
                    20, 1));
            LinearLayout.LayoutParams selLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            selLp.rightMargin = dp(8);
            btnSelectArtist.setLayoutParams(selLp);
            btnSelectArtist.setOnClickListener(v -> saveSelectedArtist(artist.name));

            Button btnBook = new Button(this);
            btnBook.setText("Request Booking");
            btnBook.setTextColor(Color.parseColor(COLOR_MAROON));
            btnBook.setTextSize(12f);
            btnBook.setTypeface(null, Typeface.BOLD);
            btnBook.setAllCaps(false);
            btnBook.setMinHeight(dp(40));
            btnBook.setMinimumHeight(dp(40));
            btnBook.setBackground(createPillBg(COLOR_SOFT_CREAM, COLOR_MAROON, 20, 1));
            LinearLayout.LayoutParams bookLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            btnBook.setLayoutParams(bookLp);
            btnBook.setOnClickListener(v -> showBookingRequestDialog(artist));

            btnRow.addView(btnSelectArtist);
            btnRow.addView(btnBook);
            card.addView(btnRow);

            artistsContainer.addView(card);
        }
    }

    private void showBookingRequestDialog(final MakeupArtistItem artist) {
        LinearLayout dialogForm = new LinearLayout(this);
        dialogForm.setOrientation(LinearLayout.VERTICAL);
        dialogForm.setPadding(dp(20), dp(12), dp(20), dp(4));

        final EditText etBrideName = new EditText(this);
        etBrideName.setHint("Your Name (Required)");
        dialogForm.addView(etBrideName);

        final EditText etEventDate = new EditText(this);
        etEventDate.setHint("Event & Date (e.g. Barat - 15 Dec 2026)");
        dialogForm.addView(etEventDate);

        final EditText etPhone = new EditText(this);
        etPhone.setHint("Contact Number (e.g. 0300-1234567)");
        dialogForm.addView(etPhone);

        new AlertDialog.Builder(this)
                .setTitle("Book " + artist.name)
                .setView(dialogForm)
                .setPositiveButton("Send Request", (dialog, which) -> {
                    String name = etBrideName.getText().toString().trim();
                    String eventInfo = etEventDate.getText().toString().trim();
                    String phone = etPhone.getText().toString().trim();

                    if (TextUtils.isEmpty(name) || TextUtils.isEmpty(eventInfo) || TextUtils.isEmpty(phone)) {
                        Toast.makeText(this, "Please fill name, event/date, and contact number.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    SharedPreferences prefs = getSharedPreferences(PREFS_LOOKBOOK, MODE_PRIVATE);
                    int prevCount = prefs.getInt(KEY_BOOKED_ARTIST_REQUESTS, 0);
                    prefs.edit()
                            .putInt(KEY_BOOKED_ARTIST_REQUESTS, prevCount + 1)
                            .putString(KEY_SELECTED_ARTIST, artist.name)
                            .apply();

                    refreshSelectionBanner();
                    renderFilteredArtists();
                    Toast.makeText(this,
                            "Booking request sent to " + artist.name + " for " + eventInfo,
                            Toast.LENGTH_LONG).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private Bitmap decodeSampledUri(Uri uri, int reqW, int reqH) {
        try {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inJustDecodeBounds = true;
            try (InputStream s1 = getContentResolver().openInputStream(uri)) {
                if (s1 == null) return null;
                BitmapFactory.decodeStream(s1, null, opts);
            }
            int sample = 1;
            int h = opts.outHeight;
            int w = opts.outWidth;
            while ((h / sample) > reqH * 2 || (w / sample) > reqW * 2) {
                sample *= 2;
            }
            opts.inSampleSize = Math.max(1, sample);
            opts.inJustDecodeBounds = false;
            try (InputStream s2 = getContentResolver().openInputStream(uri)) {
                if (s2 == null) return null;
                return BitmapFactory.decodeStream(s2, null, opts);
            }
        } catch (Exception e) {
            return null;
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