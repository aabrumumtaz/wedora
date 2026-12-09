package com.example.wedora;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class HairstyleSelectionActivity extends AppCompatActivity {

    public static final String PREFS_LOOKBOOK = "wedora_lookbook_prefs";
    public static final String KEY_SELECTED_HAIRSTYLE = "selected_hairstyle";
    public static final String KEY_SELECTED_HAIRSTYLE_EVENT = "selected_hairstyle_event";
    public static final String KEY_SELECTED_HAIRSTYLE_IMAGE = "selected_hairstyle_image_name";

    private static final String COLOR_BG = "#FAF6F0";
    private static final String COLOR_CARD = "#FFFFFF";
    private static final String COLOR_SOFT_CREAM = "#F7EFE2";
    private static final String COLOR_MAROON = "#5A1220";
    private static final String COLOR_GOLD = "#C6973F";
    private static final String COLOR_TEXT = "#2B2123";
    private static final String COLOR_MUTED = "#6E5C5F";
    private static final String COLOR_CHIP_INACTIVE = "#8C583A";

    private static class HairstyleOption {
        final String id;
        final String title;
        final String eventName;
        final String styleSummary;
        final String accessoryTip;
        final String imageName;

        HairstyleOption(String id, String title, String eventName,
                        String styleSummary, String accessoryTip, String imageName) {
            this.id = id;
            this.title = title;
            this.eventName = eventName;
            this.styleSummary = styleSummary;
            this.accessoryTip = accessoryTip;
            this.imageName = imageName;
        }
    }

    private final List<HairstyleOption> allHairstyles = new ArrayList<>();
    private final Map<String, Button> eventButtons = new LinkedHashMap<>();

    private LinearLayout hairstylesContainer;
    private TextView tvActiveSelection;
    private String selectedEvent = "Barat";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences(PREFS_LOOKBOOK, MODE_PRIVATE);
        String savedEvent = prefs.getString("selected_dress_event", null);
        if (savedEvent != null && !savedEvent.trim().isEmpty()) {
            selectedEvent = savedEvent.trim();
        }

        seedHairstyles();
        buildUi();
        refreshList();
    }

    private void seedHairstyles() {
        allHairstyles.clear();

        allHairstyles.add(new HairstyleOption(
                "hair_dholki_braid",
                "Floral Jasmine Fishtail Braid",
                "Dholki",
                "Playful side braid with soft face-framing strands for festive dholki nights.",
                "Pair with fresh jasmine or mogra gajra and lightweight chandbalis.",
                "hairstyle_dholki_braid"));

        allHairstyles.add(new HairstyleOption(
                "hair_dholki_waves",
                "Bouncy Soft Blowout Waves",
                "Dholki",
                "Voluminous, effortless waves that stay light and dance-friendly all evening.",
                "Add a delicate gold hair pin or pearl clip on one side.",
                "hairstyle_dholki_waves"));

        allHairstyles.add(new HairstyleOption(
                "hair_mehndi_gajra_bun",
                "Festive Textured Low Bun & Gajra",
                "Mehndi",
                "Soft textured low bun wrapped with marigold and motia florals.",
                "Matches vibrant mehndi colours with jhoomer or passa on the side.",
                "hairstyle_mehndi_gajra_bun"));

        allHairstyles.add(new HairstyleOption(
                "hair_mehndi_half_up",
                "Half-Up Romantic Curls",
                "Mehndi",
                "Half-pinned soft curls with subtle crown volume for daytime or evening mehndi.",
                "Looks graceful with floral jewellery or delicate gold tikkas.",
                "hairstyle_mehndi_half_up"));

        allHairstyles.add(new HairstyleOption(
                "hair_barat_royal_bun",
                "Royal Bridal Bun & Dupatta Anchor",
                "Barat",
                "Sculpted classic bridal bun designed to securely hold heavy dupatta & matha patti.",
                "Ideal for crimson or velvet Barat lehengas with traditional jewellery.",
                "hairstyle_barat_royal_bun"));

        allHairstyles.add(new HairstyleOption(
                "hair_barat_sculpted_updo",
                "Sculpted Crown Updo with Volume",
                "Barat",
                "Regal lifted updo with smooth finish and balanced bridal silhouette.",
                "Pairs cleanly with ornate jhoomer and double dupatta draping.",
                "hairstyle_barat_sculpted_updo"));

        allHairstyles.add(new HairstyleOption(
                "hair_walima_soft_waves",
                "Hollywood Soft Waves & Side Part",
                "Walima",
                "Smooth, glossy evening waves that exude timeless Walima elegance.",
                "Complements pastel or ivory gowns and lehengas with statement earrings.",
                "hairstyle_walima_soft_waves"));

        allHairstyles.add(new HairstyleOption(
                "hair_walima_sleek_bun",
                "Sleek Chignon & Pearl Accent",
                "Walima",
                "Clean, polished low chignon for a refined and modern reception look.",
                "Great with delicate pearl pins or crystal hair accessories.",
                "hairstyle_walima_sleek_bun"));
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
        tvTitle.setText("Bridal Hairstyles");
        tvTitle.setTextColor(Color.parseColor(COLOR_MAROON));
        tvTitle.setTextSize(20f);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setPadding(dp(12), 0, 0, 0);

        topBar.addView(btnBack);
        topBar.addView(tvTitle);
        root.addView(topBar);

        tvActiveSelection = new TextView(this);
        tvActiveSelection.setTextColor(Color.parseColor(COLOR_TEXT));
        tvActiveSelection.setTextSize(12f);
        tvActiveSelection.setBackground(createPillBg(COLOR_SOFT_CREAM, COLOR_GOLD, 12, 1));
        tvActiveSelection.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams selInfoLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        selInfoLp.topMargin = dp(12);
        tvActiveSelection.setLayoutParams(selInfoLp);
        root.addView(tvActiveSelection);

        TextView tvEventLabel = new TextView(this);
        tvEventLabel.setText("Filter Hairstyles By Event");
        tvEventLabel.setTextColor(Color.parseColor(COLOR_MAROON));
        tvEventLabel.setTextSize(14f);
        tvEventLabel.setTypeface(null, Typeface.BOLD);
        tvEventLabel.setPadding(0, dp(14), 0, dp(8));
        root.addView(tvEventLabel);

        LinearLayout eventRow = new LinearLayout(this);
        eventRow.setOrientation(LinearLayout.HORIZONTAL);
        eventButtons.clear();
        String[] events = {"Dholki", "Mehndi", "Barat", "Walima"};
        for (String ev : events) {
            Button btn = new Button(this);
            btn.setText(ev);
            btn.setTextColor(Color.WHITE);
            btn.setTextSize(12f);
            btn.setTypeface(null, Typeface.BOLD);
            btn.setAllCaps(false);
            btn.setMinHeight(dp(38));
            btn.setMinimumHeight(dp(38));
            btn.setPadding(dp(10), dp(6), dp(10), dp(6));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.rightMargin = dp(6);
            btn.setLayoutParams(lp);
            btn.setOnClickListener(v -> {
                selectedEvent = ev;
                refreshList();
            });
            eventButtons.put(ev, btn);
            eventRow.addView(btn);
        }
        root.addView(eventRow);

        hairstylesContainer = new LinearLayout(this);
        hairstylesContainer.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams listLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        listLp.topMargin = dp(14);
        hairstylesContainer.setLayoutParams(listLp);
        root.addView(hairstylesContainer);

        scrollView.addView(root);
        setContentView(scrollView);
    }

    private void refreshList() {
        for (Map.Entry<String, Button> entry : eventButtons.entrySet()) {
            boolean active = entry.getKey().equalsIgnoreCase(selectedEvent);
            entry.getValue().setBackground(createPillBg(
                    active ? COLOR_MAROON : COLOR_CHIP_INACTIVE,
                    active ? COLOR_MAROON : COLOR_CHIP_INACTIVE,
                    20, 1));
        }

        SharedPreferences prefs = getSharedPreferences(PREFS_LOOKBOOK, MODE_PRIVATE);
        String currentHair = prefs.getString(KEY_SELECTED_HAIRSTYLE, "None selected yet");
        tvActiveSelection.setText("Selected Hairstyle For Full Look: " + currentHair);

        hairstylesContainer.removeAllViews();
        for (HairstyleOption option : allHairstyles) {
            if (option.eventName.equalsIgnoreCase(selectedEvent)) {
                hairstylesContainer.addView(buildHairstyleCard(option, currentHair));
            }
        }
    }

    private LinearLayout buildHairstyleCard(final HairstyleOption option, final String currentHair) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(createPillBg(COLOR_CARD, COLOR_GOLD, 16, 1));
        card.setPadding(dp(14), dp(14), dp(14), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(14);
        card.setLayoutParams(lp);

        int resId = getResources().getIdentifier(option.imageName, "drawable", getPackageName());
        if (resId != 0) {
            ImageView iv = new ImageView(this);
            LinearLayout.LayoutParams imgLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(230));
            imgLp.bottomMargin = dp(10);
            iv.setLayoutParams(imgLp);
            iv.setBackgroundColor(Color.parseColor(COLOR_SOFT_CREAM));
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            iv.setAdjustViewBounds(true);
            iv.setImageResource(resId);
            card.addView(iv);
        }

        TextView tvEv = new TextView(this);
        tvEv.setText("EVENT: " + option.eventName.toUpperCase());
        tvEv.setTextColor(Color.parseColor(COLOR_GOLD));
        tvEv.setTextSize(11f);
        tvEv.setTypeface(null, Typeface.BOLD);
        card.addView(tvEv);

        TextView tvName = new TextView(this);
        tvName.setText(option.title);
        tvName.setTextColor(Color.parseColor(COLOR_MAROON));
        tvName.setTextSize(17f);
        tvName.setTypeface(null, Typeface.BOLD);
        tvName.setPadding(0, dp(3), 0, dp(4));
        card.addView(tvName);

        TextView tvDesc = new TextView(this);
        tvDesc.setText(option.styleSummary);
        tvDesc.setTextColor(Color.parseColor(COLOR_TEXT));
        tvDesc.setTextSize(13f);
        card.addView(tvDesc);

        TextView tvTip = new TextView(this);
        tvTip.setText("Styling Tip: " + option.accessoryTip);
        tvTip.setTextColor(Color.parseColor(COLOR_MUTED));
        tvTip.setTextSize(12f);
        tvTip.setPadding(0, dp(4), 0, dp(10));
        card.addView(tvTip);

        boolean isSelected = option.title.equalsIgnoreCase(currentHair);
        Button btnSelect = new Button(this);
        btnSelect.setText(isSelected ? "✓ Selected For Full Look" : "Select For Full Look");
        btnSelect.setTextColor(Color.WHITE);
        btnSelect.setTextSize(12f);
        btnSelect.setTypeface(null, Typeface.BOLD);
        btnSelect.setAllCaps(false);
        btnSelect.setMinHeight(dp(40));
        btnSelect.setMinimumHeight(dp(40));
        btnSelect.setBackground(createPillBg(
                isSelected ? COLOR_CHIP_INACTIVE : COLOR_MAROON,
                isSelected ? COLOR_CHIP_INACTIVE : COLOR_MAROON,
                20, 1));
        btnSelect.setOnClickListener(v -> {
            getSharedPreferences(PREFS_LOOKBOOK, MODE_PRIVATE)
                    .edit()
                    .putString(KEY_SELECTED_HAIRSTYLE, option.title)
                    .putString(KEY_SELECTED_HAIRSTYLE_EVENT, option.eventName)
                    .putString(KEY_SELECTED_HAIRSTYLE_IMAGE, option.imageName)
                    .apply();
            Toast.makeText(this, "Selected Hairstyle: " + option.title, Toast.LENGTH_SHORT).show();
            refreshList();
        });
        card.addView(btnSelect);

        return card;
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