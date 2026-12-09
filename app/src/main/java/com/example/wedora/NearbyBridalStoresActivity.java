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

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class NearbyBridalStoresActivity extends AppCompatActivity {

    public static final String PREFS_LOOKBOOK = "wedora_lookbook_prefs";
    public static final String KEY_SAVED_STORES = "saved_bridal_store_ids_json";
    public static final String KEY_SELECTED_STORE = "selected_bridal_store";

    private static final String COLOR_BG = "#FAF6F0";
    private static final String COLOR_CARD = "#FFFFFF";
    private static final String COLOR_SOFT_CREAM = "#F7EFE2";
    private static final String COLOR_MAROON = "#5A1220";
    private static final String COLOR_GOLD = "#C6973F";
    private static final String COLOR_TEXT = "#2B2123";
    private static final String COLOR_MUTED = "#6E5C5F";
    private static final String COLOR_CHIP_INACTIVE = "#8C583A";

    private static class BridalStoreItem {
        final String id;
        final String name;
        final String city;
        final String address;
        final String distance;
        final String contact;
        final String priceRange;
        final String collections;
        final String stockNote;

        BridalStoreItem(String id, String name, String city, String address,
                        String distance, String contact, String priceRange,
                        String collections, String stockNote) {
            this.id = id;
            this.name = name;
            this.city = city;
            this.address = address;
            this.distance = distance;
            this.contact = contact;
            this.priceRange = priceRange;
            this.collections = collections;
            this.stockNote = stockNote;
        }
    }

    private final List<BridalStoreItem> allStores = new ArrayList<>();
    private final Set<String> savedStoreIds = new HashSet<>();
    private final Map<String, Button> cityButtons = new LinkedHashMap<>();

    private LinearLayout storesContainer;
    private TextView tvSummary;
    private String selectedCity = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        loadSavedStores();
        seedStores();
        buildUi();
        refreshStores();
    }

    private void seedStores() {
        allStores.clear();

        allStores.add(new BridalStoreItem(
                "store_zari_loom",
                "Zari & Loom Bridal Studio",
                "Lahore",
                "42-B MM Alam Road, Gulberg III, Lahore",
                "2.4 km away",
                "+92 42 35761120 • +92 300 4129901",
                "PKR 120,000 - 450,000",
                "Barat Lehengas, Walima Maxis, Custom Bridal Dupattas",
                "Stock / Inventory Note: Ready-to-wear sizes S–L in stock; custom zardozi orders take 4–6 weeks."));

        allStores.add(new BridalStoreItem(
                "store_sadaf_festive",
                "Sadaf Festive & Bridal Lounge",
                "Lahore",
                "18-C Main Boulevard, DHA Phase 5, Lahore",
                "4.8 km away",
                "+92 42 37184450 • +92 321 8402219",
                "PKR 55,000 - 210,000",
                "Dholki Anarkalis, Mehndi Shararas, Festive Ghararas",
                "Stock / Inventory Note: Fresh Dholki & Mehndi rack restocked; alteration slots open daily."));

        allStores.add(new BridalStoreItem(
                "store_qasr_libas",
                "Qasr-e-Libas Couture",
                "Islamabad",
                "Plot 11, F-7 Markaz, Islamabad",
                "3.1 km away",
                "+92 51 2650890 • +92 321 5548812",
                "PKR 140,000 - 520,000",
                "Velvet Barat Lehengas, Heritage Bridal Sets, Reception Gowns",
                "Stock / Inventory Note: Limited velvet bridal pieces available for urgent fitting; appointments advised."));

        allStores.add(new BridalStoreItem(
                "store_rangrez_house",
                "Rangrez Bridal & Festive House",
                "Islamabad",
                "Suite 6, Jinnah Avenue, Blue Area, Islamabad",
                "5.6 km away",
                "+92 51 2824410 • +92 333 5190045",
                "PKR 65,000 - 240,000",
                "Mehndi Lehengas, Gota Shararas, Nikah Formals",
                "Stock / Inventory Note: Vibrant Mehndi & Nikah ensembles in stock; custom sizing available."));

        allStores.add(new BridalStoreItem(
                "store_noor_mahal",
                "Noor Mahal Bridal Atelier",
                "Karachi",
                "Street 9, Clifton Block 4, Karachi",
                "3.7 km away",
                "+92 21 35839012 • +92 301 2296640",
                "PKR 110,000 - 420,000",
                "Brocade Trail Gowns, Barat Lehengas, Walima Evening Wear",
                "Stock / Inventory Note: Bridal consultation & sample try-ons available; ready pieces in XS–L."));

        allStores.add(new BridalStoreItem(
                "store_hina_craft",
                "Hina Craft & Festive Wear",
                "Rawalpindi",
                "Bank Road, Saddar, Rawalpindi",
                "4.2 km away",
                "+92 51 5567821 • +92 315 5104478",
                "PKR 45,000 - 165,000",
                "Dholki Shararas, Embroidered Kurtis, Family Wedding Sets",
                "Stock / Inventory Note: Good stock for Dholki & family outfits; quick hemming available."));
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
        tvTitle.setText("Nearby Bridal Stores");
        tvTitle.setTextColor(Color.parseColor(COLOR_MAROON));
        tvTitle.setTextSize(20f);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setPadding(dp(12), 0, 0, 0);

        topBar.addView(btnBack);
        topBar.addView(tvTitle);
        root.addView(topBar);

        TextView tvSubtitle = new TextView(this);
        tvSubtitle.setText("Filter bridal boutiques by city and view address, distance, contact, pricing & stock notes");
        tvSubtitle.setTextColor(Color.parseColor(COLOR_MUTED));
        tvSubtitle.setTextSize(13f);
        tvSubtitle.setPadding(0, dp(6), 0, dp(12));
        root.addView(tvSubtitle);

        TextView tvCityLabel = new TextView(this);
        tvCityLabel.setText("Select City / Location");
        tvCityLabel.setTextColor(Color.parseColor(COLOR_MAROON));
        tvCityLabel.setTextSize(14f);
        tvCityLabel.setTypeface(null, Typeface.BOLD);
        tvCityLabel.setPadding(0, 0, 0, dp(8));
        root.addView(tvCityLabel);

        HorizontalScrollView cityScroll = new HorizontalScrollView(this);
        cityScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout cityRow = new LinearLayout(this);
        cityRow.setOrientation(LinearLayout.HORIZONTAL);
        cityButtons.clear();

        String[] cities = {"All", "Lahore", "Islamabad", "Karachi", "Rawalpindi"};
        for (String city : cities) {
            Button btn = new Button(this);
            btn.setText(city);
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
                selectedCity = city;
                refreshStores();
            });
            cityButtons.put(city, btn);
            cityRow.addView(btn);
        }
        cityScroll.addView(cityRow);
        root.addView(cityScroll);

        tvSummary = new TextView(this);
        tvSummary.setTextColor(Color.parseColor(COLOR_MUTED));
        tvSummary.setTextSize(13f);
        tvSummary.setPadding(0, dp(12), 0, dp(8));
        root.addView(tvSummary);

        storesContainer = new LinearLayout(this);
        storesContainer.setOrientation(LinearLayout.VERTICAL);
        root.addView(storesContainer);

        scrollView.addView(root);
        setContentView(scrollView);
    }

    private void refreshStores() {
        for (Map.Entry<String, Button> entry : cityButtons.entrySet()) {
            boolean active = entry.getKey().equalsIgnoreCase(selectedCity);
            entry.getValue().setBackground(createPillBg(
                    active ? COLOR_MAROON : COLOR_CHIP_INACTIVE,
                    active ? COLOR_MAROON : COLOR_CHIP_INACTIVE,
                    20, 1));
        }

        List<BridalStoreItem> matched = new ArrayList<>();
        for (BridalStoreItem store : allStores) {
            if ("All".equalsIgnoreCase(selectedCity) || store.city.equalsIgnoreCase(selectedCity)) {
                matched.add(store);
            }
        }

        tvSummary.setText("Showing " + selectedCity + " Bridal Stores (" + matched.size()
                + " • Saved: " + savedStoreIds.size() + ")");

        storesContainer.removeAllViews();
        for (BridalStoreItem store : matched) {
            storesContainer.addView(buildStoreCard(store));
        }
    }

    private LinearLayout buildStoreCard(final BridalStoreItem store) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(createPillBg(COLOR_CARD, COLOR_GOLD, 16, 1));
        card.setPadding(dp(14), dp(14), dp(14), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(14);
        card.setLayoutParams(lp);

        TextView tvTopTag = new TextView(this);
        tvTopTag.setText(store.city.toUpperCase() + "  •  " + store.distance);
        tvTopTag.setTextColor(Color.parseColor(COLOR_GOLD));
        tvTopTag.setTextSize(11f);
        tvTopTag.setTypeface(null, Typeface.BOLD);
        card.addView(tvTopTag);

        TextView tvName = new TextView(this);
        tvName.setText(store.name);
        tvName.setTextColor(Color.parseColor(COLOR_MAROON));
        tvName.setTextSize(17f);
        tvName.setTypeface(null, Typeface.BOLD);
        tvName.setPadding(0, dp(3), 0, dp(4));
        card.addView(tvName);

        TextView tvAddress = new TextView(this);
        tvAddress.setText("Address: " + store.address);
        tvAddress.setTextColor(Color.parseColor(COLOR_TEXT));
        tvAddress.setTextSize(12f);
        card.addView(tvAddress);

        TextView tvContact = new TextView(this);
        tvContact.setText("Contact: " + store.contact);
        tvContact.setTextColor(Color.parseColor(COLOR_MUTED));
        tvContact.setTextSize(12f);
        tvContact.setPadding(0, dp(2), 0, dp(2));
        card.addView(tvContact);

        TextView tvPrice = new TextView(this);
        tvPrice.setText("Price Range: " + store.priceRange);
        tvPrice.setTextColor(Color.parseColor(COLOR_MAROON));
        tvPrice.setTextSize(12f);
        tvPrice.setTypeface(null, Typeface.BOLD);
        tvPrice.setPadding(0, dp(2), 0, dp(2));
        card.addView(tvPrice);

        TextView tvCollections = new TextView(this);
        tvCollections.setText("Collections: " + store.collections);
        tvCollections.setTextColor(Color.parseColor(COLOR_TEXT));
        tvCollections.setTextSize(12f);
        tvCollections.setPadding(0, dp(2), 0, dp(4));
        card.addView(tvCollections);

        TextView tvStock = new TextView(this);
        tvStock.setText(store.stockNote);
        tvStock.setTextColor(Color.parseColor(COLOR_MUTED));
        tvStock.setTextSize(12f);
        tvStock.setBackground(createPillBg(COLOR_SOFT_CREAM, COLOR_GOLD, 10, 1));
        tvStock.setPadding(dp(10), dp(8), dp(10), dp(8));
        LinearLayout.LayoutParams stockLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stockLp.topMargin = dp(4);
        stockLp.bottomMargin = dp(10);
        tvStock.setLayoutParams(stockLp);
        card.addView(tvStock);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);

        boolean isSaved = savedStoreIds.contains(store.id);
        Button btnSave = new Button(this);
        btnSave.setText(isSaved ? "♥ Shortlisted" : "♡ Shortlist Store");
        btnSave.setTextColor(isSaved ? Color.WHITE : Color.parseColor(COLOR_MAROON));
        btnSave.setTextSize(12f);
        btnSave.setTypeface(null, Typeface.BOLD);
        btnSave.setAllCaps(false);
        btnSave.setMinHeight(dp(40));
        btnSave.setMinimumHeight(dp(40));
        btnSave.setBackground(createPillBg(
                isSaved ? COLOR_MAROON : COLOR_SOFT_CREAM,
                COLOR_MAROON, 20, 1));
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        saveLp.rightMargin = dp(8);
        btnSave.setLayoutParams(saveLp);
        btnSave.setOnClickListener(v -> {
            if (savedStoreIds.contains(store.id)) {
                savedStoreIds.remove(store.id);
                Toast.makeText(this, "Removed from shortlisted stores", Toast.LENGTH_SHORT).show();
            } else {
                savedStoreIds.add(store.id);
                getSharedPreferences(PREFS_LOOKBOOK, MODE_PRIVATE)
                        .edit()
                        .putString(KEY_SELECTED_STORE, store.name)
                        .apply();
                Toast.makeText(this, "Shortlisted: " + store.name, Toast.LENGTH_SHORT).show();
            }
            saveStores();
            refreshStores();
        });

        Button btnVisit = new Button(this);
        btnVisit.setText("Visit / Fitting Note");
        btnVisit.setTextColor(Color.WHITE);
        btnVisit.setTextSize(12f);
        btnVisit.setTypeface(null, Typeface.BOLD);
        btnVisit.setAllCaps(false);
        btnVisit.setMinHeight(dp(40));
        btnVisit.setMinimumHeight(dp(40));
        btnVisit.setBackground(createPillBg(COLOR_MAROON, COLOR_MAROON, 20, 1));
        LinearLayout.LayoutParams visitLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        btnVisit.setLayoutParams(visitLp);
        btnVisit.setOnClickListener(v -> showVisitDialog(store));

        btnRow.addView(btnSave);
        btnRow.addView(btnVisit);
        card.addView(btnRow);

        return card;
    }

    private void showVisitDialog(final BridalStoreItem store) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(12), dp(20), dp(4));

        final EditText etName = new EditText(this);
        etName.setHint("Your Name (Required)");
        form.addView(etName);

        final EditText etNote = new EditText(this);
        etNote.setHint("Dress / Fitting Note (e.g. Barat Lehenga try-on)");
        form.addView(etNote);

        new AlertDialog.Builder(this)
                .setTitle("Store Visit — " + store.name)
                .setView(form)
                .setPositiveButton("Save Visit Note", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String note = etNote.getText().toString().trim();
                    if (TextUtils.isEmpty(name)) {
                        Toast.makeText(this, "Please enter your name.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    getSharedPreferences(PREFS_LOOKBOOK, MODE_PRIVATE)
                            .edit()
                            .putString(KEY_SELECTED_STORE, store.name)
                            .apply();
                    Toast.makeText(this,
                            "Visit noted for " + store.name + (TextUtils.isEmpty(note) ? "" : " (" + note + ")"),
                            Toast.LENGTH_LONG).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void loadSavedStores() {
        savedStoreIds.clear();
        try {
            SharedPreferences prefs = getSharedPreferences(PREFS_LOOKBOOK, MODE_PRIVATE);
            String raw = prefs.getString(KEY_SAVED_STORES, "[]");
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                String id = arr.optString(i, null);
                if (id != null && !id.isEmpty()) {
                    savedStoreIds.add(id);
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void saveStores() {
        try {
            JSONArray arr = new JSONArray(savedStoreIds);
            getSharedPreferences(PREFS_LOOKBOOK, MODE_PRIVATE)
                    .edit()
                    .putString(KEY_SAVED_STORES, arr.toString())
                    .apply();
        } catch (Exception ignored) {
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