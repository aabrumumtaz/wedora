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
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class EventFoodMenuActivity extends AppCompatActivity {

    public static final String PREFS_FOOD = "wedora_food_menu_prefs";
    public static final String KEY_CUSTOM_FOOD_JSON = "custom_food_items_json";
    public static final String KEY_SELECTED_FOOD_IDS = "selected_food_dish_ids_json";

    private static final String COLOR_BG = "#FAF6F0";
    private static final String COLOR_CARD = "#FFFFFF";
    private static final String COLOR_SOFT_CREAM = "#F7EFE2";
    private static final String COLOR_MAROON = "#5A1220";
    private static final String COLOR_GOLD = "#C6973F";
    private static final String COLOR_TEXT = "#2B2123";
    private static final String COLOR_MUTED = "#6E5C5F";
    private static final String COLOR_CHIP_INACTIVE = "#8C583A";

    private static class FoodDish {
        final String id;
        final String eventName;
        final String course;
        final String name;
        final String notes;
        final String imageName;
        final boolean isCustom;

        FoodDish(String id, String eventName, String course, String name,
                 String notes, String imageName, boolean isCustom) {
            this.id = id;
            this.eventName = eventName;
            this.course = course;
            this.name = name;
            this.notes = notes;
            this.imageName = imageName;
            this.isCustom = isCustom;
        }
    }

    private final List<FoodDish> defaultDishes = new ArrayList<>();
    private final List<FoodDish> customDishes = new ArrayList<>();
    private final Set<String> selectedDishIds = new HashSet<>();
    private final Map<String, Button> eventButtons = new LinkedHashMap<>();

    private LinearLayout dishesContainer;
    private TextView tvCountSummary;
    private String selectedEvent = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        seedDefaultDishes();
        loadCustomDishes();
        loadSelectedDishIds();
        buildUi();
        refreshMenuList();
    }

    private void seedDefaultDishes() {
        defaultDishes.clear();

        defaultDishes.add(new FoodDish("fd_dholki_1", "Dholki", "Snacks & Chai",
                "Masala Chai & Doodh Patti", "Served hot with cardamom & ginger",
                "food_dholki_chai", false));
        defaultDishes.add(new FoodDish("fd_dholki_2", "Dholki", "Snacks & Chai",
                "Chicken Patties & Crispy Samosas", "Evening tea-time platters for guests",
                "food_dholki_samosa_patties", false));
        defaultDishes.add(new FoodDish("fd_dholki_3", "Dholki", "Dessert",
                "Gulab Jamun & Warm Jalebi", "Festive sweet platter for dholki night",
                "food_dholki_jalebi_gulabjamun", false));

        defaultDishes.add(new FoodDish("fd_mehndi_1", "Mehndi", "Starters & Chaat",
                "Dahi Bhalla & Gol Gappay Station", "Live tangy chaat corner with mint & tamarind chutneys",
                "food_mehndi_chaat_golgappay", false));
        defaultDishes.add(new FoodDish("fd_mehndi_2", "Mehndi", "Main Course",
                "Chicken Tikka Skewers & Seekh Kabab", "Charcoal-grilled platters with mint raita",
                "food_mehndi_bbq_kabab", false));
        defaultDishes.add(new FoodDish("fd_mehndi_3", "Mehndi", "Dessert",
                "Badam Kulfi & Falooda", "Chilled festive dessert counter",
                "food_mehndi_kulfi_falooda", false));

        defaultDishes.add(new FoodDish("fd_barat_1", "Barat", "Main Course",
                "Mutton Dum Biryani", "Aromatic saffron basmati rice layered with spiced mutton",
                "food_barat_mutton_dum_biryani", false));
        defaultDishes.add(new FoodDish("fd_barat_2", "Barat", "Main Course",
                "Chicken Qorma", "Rich traditional gravy with warm spices & fried onions",
                "food_barat_chicken_qorma", false));
        defaultDishes.add(new FoodDish("fd_barat_3", "Barat", "Breads",
                "Roghni Naan", "Soft sesame-topped tandoori naan",
                "food_barat_roghni_naan", false));
        defaultDishes.add(new FoodDish("fd_barat_4", "Barat", "Rice & Sides",
                "Zeera Pulao", "Fragrant cumin-infused rice",
                "food_barat_zeera_pulao", false));
        defaultDishes.add(new FoodDish("fd_barat_5", "Barat", "Salads & Sides",
                "Kachumber Salad", "Fresh diced cucumber, tomato, onion & lemon dressing",
                "food_barat_kachumber_salad", false));
        defaultDishes.add(new FoodDish("fd_barat_6", "Barat", "Dessert",
                "Shahi Zarda", "Sweet saffron rice with nuts and khoya",
                "food_barat_shahi_zarda", false));
        defaultDishes.add(new FoodDish("fd_barat_7", "Barat", "Dessert",
                "Rabri", "Slow-simmered thickened sweet milk dessert",
                "food_barat_rabri", false));

        defaultDishes.add(new FoodDish("fd_walima_1", "Walima", "Main Course",
                "Grilled Chicken Steak", "Juicy grilled chicken served with savoury sauce",
                "food_walima_grilled_chicken_steak", false));
        defaultDishes.add(new FoodDish("fd_walima_2", "Walima", "Rice & Main",
                "Almond Pulao", "Fragrant rice garnished with toasted almonds",
                "food_walima_almond_pulao", false));
        defaultDishes.add(new FoodDish("fd_walima_3", "Walima", "Main Course",
                "Beef Nihari", "Slow-cooked rich beef delicacy for evening reception",
                "food_walima_beef_nihari", false));
        defaultDishes.add(new FoodDish("fd_walima_4", "Walima", "Main Course",
                "Mutton Kunna", "Traditional slow-simmered mutton specialty",
                "food_walima_mutton_kunna", false));
        defaultDishes.add(new FoodDish("fd_walima_5", "Walima", "Dessert",
                "Rasmalai", "Soft cottage cheese discs in sweet cardamom milk",
                "food_walima_rasmalai", false));
        defaultDishes.add(new FoodDish("fd_walima_6", "Walima", "Dessert",
                "Chocolate Fruit Tart", "Crisp tart shell filled with chocolate & fresh fruit",
                "food_walima_chocolate_fruit_tart", false));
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
        btnBack.setBackground(makeChipDrawable(Color.parseColor(COLOR_SOFT_CREAM), Color.parseColor(COLOR_GOLD), dp(10)));
        btnBack.setOnClickListener(v -> finish());

        TextView tvTitle = new TextView(this);
        tvTitle.setText("Event Food Menu");
        tvTitle.setTextColor(Color.parseColor(COLOR_MAROON));
        tvTitle.setTextSize(22f);
        tvTitle.setTypeface(Typeface.SERIF, Typeface.BOLD);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleLp.leftMargin = dp(10);
        tvTitle.setLayoutParams(titleLp);

        Button btnAddDish = new Button(this);
        btnAddDish.setText("+ Dish");
        btnAddDish.setTextColor(Color.parseColor(COLOR_BG));
        btnAddDish.setTextSize(13f);
        btnAddDish.setTypeface(null, Typeface.BOLD);
        btnAddDish.setAllCaps(false);
        btnAddDish.setBackground(makeChipDrawable(Color.parseColor(COLOR_MAROON), Color.parseColor(COLOR_GOLD), dp(12)));
        btnAddDish.setOnClickListener(v -> showAddDishDialog());

        topBar.addView(btnBack);
        topBar.addView(tvTitle);
        topBar.addView(btnAddDish);
        root.addView(topBar);

        tvCountSummary = new TextView(this);
        tvCountSummary.setTextColor(Color.parseColor(COLOR_MUTED));
        tvCountSummary.setTextSize(13f);
        LinearLayout.LayoutParams sumLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sumLp.topMargin = dp(8);
        tvCountSummary.setLayoutParams(sumLp);
        root.addView(tvCountSummary);

        LinearLayout filterRow = new LinearLayout(this);
        filterRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams filterLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        filterLp.topMargin = dp(12);
        filterRow.setLayoutParams(filterLp);

        String[] events = {"All", "Dholki", "Mehndi", "Barat", "Walima"};
        eventButtons.clear();
        for (int i = 0; i < events.length; i++) {
            String ev = events[i];
            Button btn = new Button(this);
            btn.setText(ev);
            btn.setTextSize(12f);
            btn.setTypeface(null, Typeface.BOLD);
            btn.setAllCaps(false);
            btn.setMinWidth(0);
            btn.setMinimumWidth(0);
            btn.setPadding(dp(10), dp(6), dp(10), dp(6));
            LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i < events.length - 1) bLp.rightMargin = dp(6);
            btn.setLayoutParams(bLp);
            btn.setOnClickListener(v -> {
                selectedEvent = ev;
                updateEventChipStyles();
                refreshMenuList();
            });
            filterRow.addView(btn);
            eventButtons.put(ev, btn);
        }
        root.addView(filterRow);
        updateEventChipStyles();

        dishesContainer = new LinearLayout(this);
        dishesContainer.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams listLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        listLp.topMargin = dp(14);
        dishesContainer.setLayoutParams(listLp);
        root.addView(dishesContainer);

        scrollView.addView(root);
        setContentView(scrollView);
    }

    private void updateEventChipStyles() {
        for (Map.Entry<String, Button> entry : eventButtons.entrySet()) {
            boolean active = entry.getKey().equalsIgnoreCase(selectedEvent);
            Button btn = entry.getValue();
            if (active) {
                btn.setTextColor(Color.parseColor(COLOR_BG));
                btn.setBackground(makeChipDrawable(Color.parseColor(COLOR_MAROON), Color.parseColor(COLOR_GOLD), dp(12)));
            } else {
                btn.setTextColor(Color.parseColor(COLOR_CHIP_INACTIVE));
                btn.setBackground(makeChipDrawable(Color.parseColor(COLOR_SOFT_CREAM), Color.parseColor(COLOR_GOLD), dp(12)));
            }
        }
    }

    private void refreshMenuList() {
        if (dishesContainer == null) return;
        dishesContainer.removeAllViews();

        List<FoodDish> all = new ArrayList<>();
        all.addAll(customDishes);
        all.addAll(defaultDishes);

        List<FoodDish> filtered = new ArrayList<>();
        int selectedInFilter = 0;
        for (FoodDish d : all) {
            if ("All".equalsIgnoreCase(selectedEvent) || d.eventName.equalsIgnoreCase(selectedEvent)) {
                filtered.add(d);
                if (selectedDishIds.contains(d.id)) {
                    selectedInFilter++;
                }
            }
        }

        if (tvCountSummary != null) {
            String label = "All".equalsIgnoreCase(selectedEvent) ? "All Events" : selectedEvent;
            tvCountSummary.setText(label + " • " + selectedInFilter + " of " + filtered.size() + " dishes selected");
        }

        if (filtered.isEmpty()) {
            TextView tvEmpty = new TextView(this);
            tvEmpty.setText("No dishes in this filter yet. Tap + Dish to add one.");
            tvEmpty.setTextColor(Color.parseColor(COLOR_MUTED));
            tvEmpty.setTextSize(14f);
            tvEmpty.setPadding(dp(8), dp(24), dp(8), dp(24));
            dishesContainer.addView(tvEmpty);
            return;
        }

        for (FoodDish dish : filtered) {
            dishesContainer.addView(createDishCard(dish));
        }
    }

    private LinearLayout createDishCard(FoodDish dish) {
        boolean isSelected = selectedDishIds.contains(dish.id);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(12), dp(12), dp(12), dp(12));
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.bottomMargin = dp(10);
        card.setLayoutParams(cardLp);
        card.setBackground(makeChipDrawable(
                isSelected ? Color.parseColor(COLOR_SOFT_CREAM) : Color.parseColor(COLOR_CARD),
                isSelected ? Color.parseColor(COLOR_MAROON) : Color.parseColor(COLOR_GOLD),
                dp(14)
        ));

        ImageView iv = new ImageView(this);
        iv.setLayoutParams(new LinearLayout.LayoutParams(dp(54), dp(54)));
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        int resId = getResources().getIdentifier(dish.imageName, "drawable", getPackageName());
        if (resId != 0) {
            iv.setImageResource(resId);
        } else {
            iv.setBackgroundColor(Color.parseColor(COLOR_SOFT_CREAM));
            iv.setImageResource(android.R.drawable.ic_menu_sort_by_size);
        }

        LinearLayout infoCol = new LinearLayout(this);
        infoCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        infoLp.leftMargin = dp(12);
        infoLp.rightMargin = dp(8);
        infoCol.setLayoutParams(infoLp);

        TextView tvName = new TextView(this);
        tvName.setText(dish.name);
        tvName.setTextColor(Color.parseColor(COLOR_MAROON));
        tvName.setTextSize(15f);
        tvName.setTypeface(null, Typeface.BOLD);

        TextView tvMeta = new TextView(this);
        tvMeta.setText(dish.eventName + " • " + dish.course);
        tvMeta.setTextColor(Color.parseColor(COLOR_CHIP_INACTIVE));
        tvMeta.setTextSize(12f);
        tvMeta.setTypeface(null, Typeface.BOLD);

        TextView tvNotes = new TextView(this);
        tvNotes.setText(dish.notes);
        tvNotes.setTextColor(Color.parseColor(COLOR_TEXT));
        tvNotes.setTextSize(12f);

        infoCol.addView(tvName);
        infoCol.addView(tvMeta);
        if (!TextUtils.isEmpty(dish.notes)) {
            infoCol.addView(tvNotes);
        }

        Button btnSelect = new Button(this);
        btnSelect.setText(isSelected ? "Selected" : "Select");
        btnSelect.setTextSize(12f);
        btnSelect.setAllCaps(false);
        btnSelect.setTextColor(isSelected ? Color.parseColor(COLOR_BG) : Color.parseColor(COLOR_MAROON));
        btnSelect.setBackground(makeChipDrawable(
                isSelected ? Color.parseColor(COLOR_MAROON) : Color.parseColor(COLOR_SOFT_CREAM),
                Color.parseColor(COLOR_GOLD),
                dp(10)
        ));
        btnSelect.setOnClickListener(v -> {
            if (selectedDishIds.contains(dish.id)) {
                selectedDishIds.remove(dish.id);
            } else {
                selectedDishIds.add(dish.id);
            }
            saveSelectedDishIds();
            refreshMenuList();
        });

        card.addView(iv);
        card.addView(infoCol);
        card.addView(btnSelect);
        return card;
    }

    private void showAddDishDialog() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(16);
        box.setPadding(pad, pad, pad, pad);

        final EditText etDishName = new EditText(this);
        etDishName.setHint("Dish name (e.g., Chicken Handi)");
        box.addView(etDishName);

        final EditText etNotes = new EditText(this);
        etNotes.setHint("Notes / course (optional)");
        box.addView(etNotes);

        String targetEvent = "All".equalsIgnoreCase(selectedEvent) ? "Mehndi" : selectedEvent;

        new AlertDialog.Builder(this)
                .setTitle("Add Dish to " + targetEvent)
                .setView(box)
                .setPositiveButton("Add", (dialog, which) -> {
                    String name = etDishName.getText().toString().trim();
                    if (TextUtils.isEmpty(name)) {
                        Toast.makeText(this, "Enter dish name", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String notes = etNotes.getText().toString().trim();
                    if (TextUtils.isEmpty(notes)) notes = "Custom wedding dish";
                    String id = "fd_custom_" + System.currentTimeMillis();
                    FoodDish custom = new FoodDish(id, targetEvent, "Custom", name, notes, "", true);
                    customDishes.add(0, custom);
                    selectedDishIds.add(id);
                    saveCustomDishes();
                    saveSelectedDishIds();
                    refreshMenuList();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void loadCustomDishes() {
        customDishes.clear();
        try {
            SharedPreferences prefs = getSharedPreferences(PREFS_FOOD, MODE_PRIVATE);
            JSONArray arr = new JSONArray(prefs.getString(KEY_CUSTOM_FOOD_JSON, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                customDishes.add(new FoodDish(
                        o.optString("id", "fd_custom_" + i),
                        o.optString("eventName", "Mehndi"),
                        o.optString("course", "Custom"),
                        o.optString("name", "Dish"),
                        o.optString("notes", ""),
                        o.optString("imageName", ""),
                        true
                ));
            }
        } catch (Exception ignored) {
        }
    }

    private void saveCustomDishes() {
        try {
            JSONArray arr = new JSONArray();
            for (FoodDish d : customDishes) {
                JSONObject o = new JSONObject();
                o.put("id", d.id);
                o.put("eventName", d.eventName);
                o.put("course", d.course);
                o.put("name", d.name);
                o.put("notes", d.notes);
                o.put("imageName", d.imageName);
                arr.put(o);
            }
            getSharedPreferences(PREFS_FOOD, MODE_PRIVATE)
                    .edit()
                    .putString(KEY_CUSTOM_FOOD_JSON, arr.toString())
                    .apply();
        } catch (Exception ignored) {
        }
    }

    private void loadSelectedDishIds() {
        selectedDishIds.clear();
        try {
            SharedPreferences prefs = getSharedPreferences(PREFS_FOOD, MODE_PRIVATE);
            JSONArray arr = new JSONArray(prefs.getString(KEY_SELECTED_FOOD_IDS, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                String id = arr.optString(i, "");
                if (!TextUtils.isEmpty(id)) selectedDishIds.add(id);
            }
        } catch (Exception ignored) {
        }
    }

    private void saveSelectedDishIds() {
        try {
            JSONArray arr = new JSONArray(new ArrayList<>(selectedDishIds));
            getSharedPreferences(PREFS_FOOD, MODE_PRIVATE)
                    .edit()
                    .putString(KEY_SELECTED_FOOD_IDS, arr.toString())
                    .apply();
        } catch (Exception ignored) {
        }
    }

    private GradientDrawable makeChipDrawable(int bgColor, int strokeColor, int radiusPx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(bgColor);
        gd.setStroke(Math.max(1, dp(1)), strokeColor);
        gd.setCornerRadius(radiusPx);
        return gd;
    }

    private int dp(int val) {
        return Math.round(val * getResources().getDisplayMetrics().density);
    }
}