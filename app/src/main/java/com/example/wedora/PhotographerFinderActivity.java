package com.example.wedora;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PhotographerFinderActivity extends AppCompatActivity {

    public static final String PREFS_LOOKBOOK = "wedora_lookbook_prefs";
    public static final String KEY_SELECTED_PHOTOGRAPHER = "selected_photographer";
    public static final String KEY_SELECTED_PHOTOGRAPHY_STYLE = "selected_photography_style";
    public static final String KEY_BOOKED_PHOTOGRAPHER_REQUESTS = "booked_photographer_requests";

    private static final String COLOR_BG = "#FAF6F0";
    private static final String COLOR_CARD = "#FFFFFF";
    private static final String COLOR_SOFT_CREAM = "#F7EFE2";
    private static final String COLOR_MAROON = "#5A1220";
    private static final String COLOR_GOLD = "#C6973F";
    private static final String COLOR_TEXT = "#2B2123";
    private static final String COLOR_MUTED = "#6E5C5F";
    private static final String COLOR_CHIP_INACTIVE = "#8C583A";

    private static class PhotographerItem {
        final String id;
        final String name;
        final String location;
        final String rating;
        final String style;
        final String portfolio;
        final String chargesPackage;
        final String reviews;
        final String contact;

        PhotographerItem(String id, String name, String location, String rating,
                         String style, String portfolio, String chargesPackage,
                         String reviews, String contact) {
            this.id = id;
            this.name = name;
            this.location = location;
            this.rating = rating;
            this.style = style;
            this.portfolio = portfolio;
            this.chargesPackage = chargesPackage;
            this.reviews = reviews;
            this.contact = contact;
        }
    }

    private final List<PhotographerItem> allPhotographers = new ArrayList<>();
    private final Map<String, Button> styleButtons = new LinkedHashMap<>();

    private LinearLayout photographersContainer;
    private TextView tvSelectionBanner;
    private String selectedStyle = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        seedPhotographers();
        buildUi();
        refreshPhotographers();
    }

    private void seedPhotographers() {
        allPhotographers.clear();

        allPhotographers.add(new PhotographerItem(
                "photo_kashif_trad",
                "Frame & Heritage Studios",
                "Lahore",
                "4.9",
                "Traditional",
                "Portfolio: 140+ Barat & Walima ceremonies • Classic family portraits & royal setups",
                "Package: PKR 95,000 - 180,000 (Full event coverage + edited album)",
                "Reviews: \"Every ritual and family group shot was captured cleanly and on time.\"",
                "+92 300 8451120 • Gulberg III, Lahore"));

        allPhotographers.add(new PhotographerItem(
                "photo_sara_candid",
                "MomentCraft Candid Photography",
                "Islamabad",
                "4.8",
                "Candid",
                "Portfolio: 110+ weddings • Natural emotions, laughter & unposed bridal moments",
                "Package: PKR 85,000 - 165,000 (Candid photography + high-res gallery)",
                "Reviews: \"Captured genuine expressions without making anyone pose awkwardly.\"",
                "+92 321 5098834 • F-7/2, Islamabad"));

        allPhotographers.add(new PhotographerItem(
                "photo_zain_cinema",
                "AetherReel Cinema & Films",
                "Lahore",
                "4.9",
                "Cinematic",
                "Portfolio: 85+ bridal highlight films • Story-driven wedding teasers & reels",
                "Package: PKR 130,000 - 250,000 (Cinematic highlight film + full ceremony edit)",
                "Reviews: \"Our Barat & Walima highlight film felt like a real movie.\"",
                "+92 333 4190028 • DHA Phase 6, Lahore"));

        allPhotographers.add(new PhotographerItem(
                "photo_mehr_video",
                "Visionary Wedding Videography",
                "Karachi",
                "4.7",
                "Videography",
                "Portfolio: 95+ multi-day weddings • Multi-cam event coverage & speech audio",
                "Package: PKR 75,000 - 145,000 (Multi-camera coverage + raw & edited video)",
                "Reviews: \"Clear audio, steady shots, and smooth delivery of full event videos.\"",
                "+92 301 2456789 • Clifton Block 5, Karachi"));

        allPhotographers.add(new PhotographerItem(
                "photo_noor_portraits",
                "Lumiere Couple Portraits",
                "Rawalpindi & Islamabad",
                "4.8",
                "Couple Portraits",
                "Portfolio: 100+ bridal & couple shoots • Golden-hour & studio editorial portraits",
                "Package: PKR 60,000 - 120,000 (Dedicated couple portrait session + retouched prints)",
                "Reviews: \"Guided us effortlessly so our bridal and couple portraits looked timeless.\"",
                "+92 315 5890123 • Chaklala Scheme III, Rawalpindi"));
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
        tvTitle.setText("Wedding Photographers");
        tvTitle.setTextColor(Color.parseColor(COLOR_MAROON));
        tvTitle.setTextSize(20f);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setPadding(dp(12), 0, 0, 0);

        topBar.addView(btnBack);
        topBar.addView(tvTitle);
        root.addView(topBar);

        TextView tvSubtitle = new TextView(this);
        tvSubtitle.setText("Browse photographers by style, view packages & reviews, save lookbook inspiration, and book");
        tvSubtitle.setTextColor(Color.parseColor(COLOR_MUTED));
        tvSubtitle.setTextSize(13f);
        tvSubtitle.setPadding(0, dp(6), 0, dp(10));
        root.addView(tvSubtitle);

        tvSelectionBanner = new TextView(this);
        tvSelectionBanner.setTextColor(Color.parseColor(COLOR_TEXT));
        tvSelectionBanner.setTextSize(12f);
        tvSelectionBanner.setBackground(createPillBg(COLOR_SOFT_CREAM, COLOR_GOLD, 12, 1));
        tvSelectionBanner.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams banLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        banLp.bottomMargin = dp(12);
        tvSelectionBanner.setLayoutParams(banLp);
        root.addView(tvSelectionBanner);

        TextView tvStyleLabel = new TextView(this);
        tvStyleLabel.setText("Select Photography Style");
        tvStyleLabel.setTextColor(Color.parseColor(COLOR_MAROON));
        tvStyleLabel.setTextSize(14f);
        tvStyleLabel.setTypeface(null, Typeface.BOLD);
        tvStyleLabel.setPadding(0, 0, 0, dp(8));
        root.addView(tvStyleLabel);

        HorizontalScrollView styleScroll = new HorizontalScrollView(this);
        styleScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout styleRow = new LinearLayout(this);
        styleRow.setOrientation(LinearLayout.HORIZONTAL);
        styleButtons.clear();

        String[] styles = {
                "All",
                "Traditional",
                "Candid",
                "Cinematic",
                "Videography",
                "Couple Portraits"
        };

        for (String st : styles) {
            Button btn = new Button(this);
            btn.setText(st);
            btn.setTextColor(Color.WHITE);
            btn.setTextSize(12f);
            btn.setTypeface(null, Typeface.BOLD);
            btn.setAllCaps(false);
            btn.setMinHeight(dp(38));
            btn.setMinimumHeight(dp(38));
            btn.setPadding(dp(14), dp(6), dp(14), dp(6));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = dp(8);
            btn.setLayoutParams(lp);
            btn.setOnClickListener(v -> {
                selectedStyle = st;
                refreshPhotographers();
            });
            styleButtons.put(st, btn);
            styleRow.addView(btn);
        }
        styleScroll.addView(styleRow);
        root.addView(styleScroll);

        photographersContainer = new LinearLayout(this);
        photographersContainer.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams listLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        listLp.topMargin = dp(14);
        photographersContainer.setLayoutParams(listLp);
        root.addView(photographersContainer);

        scrollView.addView(root);
        setContentView(scrollView);
    }

    private void refreshPhotographers() {
        for (Map.Entry<String, Button> entry : styleButtons.entrySet()) {
            boolean active = entry.getKey().equalsIgnoreCase(selectedStyle);
            entry.getValue().setBackground(createPillBg(
                    active ? COLOR_MAROON : COLOR_CHIP_INACTIVE,
                    active ? COLOR_MAROON : COLOR_CHIP_INACTIVE,
                    20, 1));
        }

        SharedPreferences prefs = getSharedPreferences(PREFS_LOOKBOOK, MODE_PRIVATE);
        String chosenPhoto = prefs.getString(KEY_SELECTED_PHOTOGRAPHER, "Not selected yet");
        String chosenStyle = prefs.getString(KEY_SELECTED_PHOTOGRAPHY_STYLE, "Not selected yet");
        tvSelectionBanner.setText("Selected Photographer: " + chosenPhoto
                + "\nPhotography Inspiration Style: " + chosenStyle);

        photographersContainer.removeAllViews();
        for (PhotographerItem item : allPhotographers) {
            if ("All".equalsIgnoreCase(selectedStyle) || item.style.equalsIgnoreCase(selectedStyle)) {
                photographersContainer.addView(buildPhotographerCard(item, chosenPhoto));
            }
        }
    }

    private LinearLayout buildPhotographerCard(final PhotographerItem item, final String chosenPhoto) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(createPillBg(COLOR_CARD, COLOR_GOLD, 16, 1));
        card.setPadding(dp(14), dp(14), dp(14), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(14);
        card.setLayoutParams(lp);

        TextView tvBadge = new TextView(this);
        tvBadge.setText(item.style.toUpperCase() + "  •  ★ " + item.rating + "  •  " + item.location);
        tvBadge.setTextColor(Color.parseColor(COLOR_GOLD));
        tvBadge.setTextSize(11f);
        tvBadge.setTypeface(null, Typeface.BOLD);
        card.addView(tvBadge);

        TextView tvName = new TextView(this);
        tvName.setText(item.name);
        tvName.setTextColor(Color.parseColor(COLOR_MAROON));
        tvName.setTextSize(17f);
        tvName.setTypeface(null, Typeface.BOLD);
        tvName.setPadding(0, dp(3), 0, dp(4));
        card.addView(tvName);

        TextView tvPortfolio = new TextView(this);
        tvPortfolio.setText(item.portfolio);
        tvPortfolio.setTextColor(Color.parseColor(COLOR_TEXT));
        tvPortfolio.setTextSize(12f);
        tvPortfolio.setPadding(0, dp(2), 0, dp(2));
        card.addView(tvPortfolio);

        TextView tvPackage = new TextView(this);
        tvPackage.setText(item.chargesPackage);
        tvPackage.setTextColor(Color.parseColor(COLOR_MAROON));
        tvPackage.setTextSize(12f);
        tvPackage.setTypeface(null, Typeface.BOLD);
        tvPackage.setPadding(0, dp(2), 0, dp(2));
        card.addView(tvPackage);

        TextView tvReviews = new TextView(this);
        tvReviews.setText(item.reviews);
        tvReviews.setTextColor(Color.parseColor(COLOR_MUTED));
        tvReviews.setTextSize(12f);
        tvReviews.setPadding(0, dp(2), 0, dp(2));
        card.addView(tvReviews);

        TextView tvContact = new TextView(this);
        tvContact.setText("Contact: " + item.contact);
        tvContact.setTextColor(Color.parseColor(COLOR_TEXT));
        tvContact.setTextSize(12f);
        tvContact.setPadding(0, dp(2), 0, dp(10));
        card.addView(tvContact);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);

        boolean isSelected = item.name.equalsIgnoreCase(chosenPhoto);
        Button btnSaveInspiration = new Button(this);
        btnSaveInspiration.setText(isSelected ? "✓ In Lookbook" : "Save Look Inspiration");
        btnSaveInspiration.setTextColor(Color.WHITE);
        btnSaveInspiration.setTextSize(12f);
        btnSaveInspiration.setTypeface(null, Typeface.BOLD);
        btnSaveInspiration.setAllCaps(false);
        btnSaveInspiration.setMinHeight(dp(40));
        btnSaveInspiration.setMinimumHeight(dp(40));
        btnSaveInspiration.setBackground(createPillBg(
                isSelected ? COLOR_CHIP_INACTIVE : COLOR_MAROON,
                isSelected ? COLOR_CHIP_INACTIVE : COLOR_MAROON,
                20, 1));
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        saveLp.rightMargin = dp(8);
        btnSaveInspiration.setLayoutParams(saveLp);
        btnSaveInspiration.setOnClickListener(v -> {
            getSharedPreferences(PREFS_LOOKBOOK, MODE_PRIVATE)
                    .edit()
                    .putString(KEY_SELECTED_PHOTOGRAPHER, item.name)
                    .putString(KEY_SELECTED_PHOTOGRAPHY_STYLE, item.style)
                    .apply();
            Toast.makeText(this, "Saved photography inspiration: " + item.name, Toast.LENGTH_SHORT).show();
            refreshPhotographers();
        });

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
        btnBook.setOnClickListener(v -> showPhotographerBookingDialog(item));

        btnRow.addView(btnSaveInspiration);
        btnRow.addView(btnBook);
        card.addView(btnRow);

        return card;
    }

    private void showPhotographerBookingDialog(final PhotographerItem item) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(12), dp(20), dp(4));

        final EditText etName = new EditText(this);
        etName.setHint("Your Name (Required)");
        form.addView(etName);

        final EditText etEventDate = new EditText(this);
        etEventDate.setHint("Event & Date (e.g. Walima - 20 Dec 2026)");
        form.addView(etEventDate);

        final EditText etPhone = new EditText(this);
        etPhone.setHint("Contact Number (Required)");
        form.addView(etPhone);

        new AlertDialog.Builder(this)
                .setTitle("Book " + item.name)
                .setView(form)
                .setPositiveButton("Send Request", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String eventInfo = etEventDate.getText().toString().trim();
                    String phone = etPhone.getText().toString().trim();

                    if (TextUtils.isEmpty(name) || TextUtils.isEmpty(eventInfo) || TextUtils.isEmpty(phone)) {
                        Toast.makeText(this, "Please fill name, event/date, and contact number.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    SharedPreferences prefs = getSharedPreferences(PREFS_LOOKBOOK, MODE_PRIVATE);
                    int count = prefs.getInt(KEY_BOOKED_PHOTOGRAPHER_REQUESTS, 0);
                    prefs.edit()
                            .putInt(KEY_BOOKED_PHOTOGRAPHER_REQUESTS, count + 1)
                            .putString(KEY_SELECTED_PHOTOGRAPHER, item.name)
                            .putString(KEY_SELECTED_PHOTOGRAPHY_STYLE, item.style)
                            .apply();

                    refreshPhotographers();
                    Toast.makeText(this,
                            "Booking request sent to " + item.name + " (" + item.style + ")",
                            Toast.LENGTH_LONG).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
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