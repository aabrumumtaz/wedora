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
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EventDesignerActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "wedora_event_designer_prefs";
    private static final String KEY_SAVED_PLANS = "saved_full_event_plans_json";

    private static final String COLOR_MAROON = "#5A1220";
    private static final String COLOR_GOLD = "#9C6B19";
    private static final String COLOR_GOLD_BORDER = "#C6973F";
    private static final String COLOR_BG = "#FAF6F0";
    private static final String COLOR_SOFT_CREAM = "#F7EFE2";
    private static final String COLOR_TEXT = "#2B2123";
    private static final String COLOR_MUTED = "#6E5C5F";

    private Spinner spEventType;
    private EditText etThemeColours, etStageBackdrop, etEntranceWalkway, etSeatingTables;
    private EditText etLighting, etFoodMenu, etEntertainment, etOutfitsMakeupPhoto;
    private EditText etGuestCount, etBudgetPkr;

    private TextView tvAiBadge, tvPreviewTitle, tvPreviewChips, tvPreviewSummary;
    private ImageView ivEventPreview;
    private LinearLayout savedPlansContainer;
    private Button btnGeneratePreview, btnPickGalleryImage, btnGenerateAiImage, btnSaveEventPlan;

    private Uri customPickedImageUri = null;
    private boolean aiImageActiveForCurrentSelection = false;
    private int currentVariantIndex = 0;
    private int lastEventPosition = 0;

    private final String[] eventOptions = {"Dholki", "Mehndi", "Barat", "Walima"};

    private final ActivityResultLauncher<String[]> galleryPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    try {
                        getContentResolver().takePersistableUriPermission(
                                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (Exception ignored) {
                    }
                    customPickedImageUri = uri;
                    aiImageActiveForCurrentSelection = false;
                    renderEventPreview();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildScreenUi();

        int initialPos = resolveInitialEventPosition();
        lastEventPosition = initialPos;
        spEventType.setSelection(initialPos, false);

        applyEventPresetDefaults(eventOptions[initialPos]);
        renderEventPreview();
        renderSavedPlansCards();
    }

    private int resolveInitialEventPosition() {
        if (getIntent() == null) return 0;
        String extra = getIntent().getStringExtra(MainActivity.EXTRA_CELEBRATION_EVENT);
        if (TextUtils.isEmpty(extra)) return 0;
        String lower = extra.trim().toLowerCase(Locale.ROOT);
        if (lower.contains("mehndi")) return 1;
        if (lower.contains("barat") || lower.contains("baraat")) return 2;
        if (lower.contains("walima") || lower.contains("valima")) return 3;
        return 0;
    }

    private String getSelectedEvent() {
        if (spEventType == null || spEventType.getSelectedItem() == null) {
            return "Dholki";
        }
        return spEventType.getSelectedItem().toString();
    }

    private String val(EditText et) {
        if (et == null || et.getText() == null) return "-";
        String s = et.getText().toString().trim();
        return s.isEmpty() ? "-" : s;
    }

    private String getTodayDateLabel() {
        return new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());
    }

    private GradientDrawable createRoundedBg(String fillHex, String strokeHex, int radiusDp, int strokeDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.parseColor(fillHex));
        gd.setCornerRadius(dp(radiusDp));
        gd.setStroke(dp(strokeDp), Color.parseColor(strokeHex));
        return gd;
    }

    private LinearLayout createSectionCard(String sectionTitle) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(createRoundedBg("#FFFFFF", COLOR_GOLD_BORDER, 14, 1));
        card.setPadding(dp(12), dp(12), dp(12), dp(12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(10);
        card.setLayoutParams(lp);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(sectionTitle);
        tvTitle.setTextColor(Color.parseColor(COLOR_MAROON));
        tvTitle.setTextSize(15f);
        tvTitle.setTypeface(null, Typeface.BOLD);
        card.addView(tvTitle);

        return card;
    }

    private TextView createFieldLabel(String label) {
        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextColor(Color.parseColor(COLOR_MUTED));
        tv.setTextSize(12f);
        tv.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(8);
        lp.bottomMargin = dp(4);
        tv.setLayoutParams(lp);
        return tv;
    }

    private EditText addLabeledInput(LinearLayout parent, String label, String hint) {
        parent.addView(createFieldLabel(label));
        EditText et = new EditText(this);
        et.setHint(hint);
        et.setTextColor(Color.parseColor(COLOR_TEXT));
        et.setHintTextColor(Color.parseColor("#9C8B8E"));
        et.setTextSize(13f);
        et.setBackground(createRoundedBg(COLOR_SOFT_CREAM, COLOR_GOLD_BORDER, 10, 1));
        et.setPadding(dp(10), dp(8), dp(10), dp(8));
        parent.addView(et);
        return et;
    }

    private void buildScreenUi() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.parseColor(COLOR_BG));
        scrollView.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(32));

        LinearLayout headerRow = new LinearLayout(this);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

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
        btnBack.setBackground(createRoundedBg(COLOR_SOFT_CREAM, COLOR_GOLD_BORDER, 10, 1));
        btnBack.setOnClickListener(v -> finish());

        TextView tvHeading = new TextView(this);
        tvHeading.setText("Full Event Designer");
        tvHeading.setTextColor(Color.parseColor(COLOR_MAROON));
        tvHeading.setTextSize(20f);
        tvHeading.setTypeface(null, Typeface.BOLD);
        tvHeading.setPadding(dp(12), 0, 0, 0);

        headerRow.addView(btnBack);
        headerRow.addView(tvHeading);
        root.addView(headerRow);

        TextView tvSub = new TextView(this);
        tvSub.setText("Design your perfect event and see how it will look");
        tvSub.setTextColor(Color.parseColor(COLOR_MUTED));
        tvSub.setTextSize(13f);
        tvSub.setPadding(0, dp(6), 0, dp(14));
        root.addView(tvSub);

        LinearLayout eventCard = createSectionCard("Event Selection");
        eventCard.addView(createFieldLabel("Select Event"));
        spEventType = new Spinner(this);
        spEventType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, eventOptions));
        spEventType.setBackgroundColor(Color.parseColor(COLOR_SOFT_CREAM));
        eventCard.addView(spEventType);
        root.addView(eventCard);

        LinearLayout lookCard = createSectionCard("Look & Feel");
        etThemeColours = addLabeledInput(lookCard, "Theme & Colours", "e.g., Yellow & Green Marigold");
        etStageBackdrop = addLabeledInput(lookCard, "Stage & Backdrop", "e.g., Floral arch, marigold backdrop & swing");
        etEntranceWalkway = addLabeledInput(lookCard, "Entrance & Walkway", "e.g., Decorated gate, petal walkway & bride entry");
        root.addView(lookCard);

        LinearLayout setupCard = createSectionCard("Setup");
        etSeatingTables = addLabeledInput(setupCard, "Seating & Tables", "e.g., Floor cushions or round banquet tables");
        etLighting = addLabeledInput(setupCard, "Lighting", "e.g., Fairy lights, chandeliers & spotlights");
        root.addView(setupCard);

        LinearLayout expCard = createSectionCard("Experience");
        etFoodMenu = addLabeledInput(expCard, "Food & Menu", "e.g., Snacks, biryani, BBQ, live counters & desserts");
        etEntertainment = addLabeledInput(expCard, "Entertainment", "e.g., Dholki, DJ, dance floor & songs");
        etOutfitsMakeupPhoto = addLabeledInput(expCard, "Outfits, Makeup & Photography", "e.g., Bridal dress, makeup artist & photography");
        root.addView(expCard);

        LinearLayout planCard = createSectionCard("Planning");
        etGuestCount = addLabeledInput(planCard, "Guest Count", "e.g., 200 guests");
        etBudgetPkr = addLabeledInput(planCard, "Budget (PKR)", "e.g., PKR 500,000");
        root.addView(planCard);

        btnGeneratePreview = new Button(this);
        btnGeneratePreview.setText("Generate Event Preview");
        btnGeneratePreview.setBackground(createRoundedBg(COLOR_MAROON, COLOR_MAROON, 12, 1));
        btnGeneratePreview.setTextColor(Color.WHITE);
        btnGeneratePreview.setAllCaps(false);
        btnGeneratePreview.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams p1 = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p1.topMargin = dp(14);
        btnGeneratePreview.setLayoutParams(p1);
        btnGeneratePreview.setOnClickListener(v -> {
            customPickedImageUri = null;
            aiImageActiveForCurrentSelection = false;
            currentVariantIndex = 0;
            renderEventPreview();
        });
        root.addView(btnGeneratePreview);

        btnGenerateAiImage = new Button(this);
        btnGenerateAiImage.setText("Generate AI Image");
        btnGenerateAiImage.setBackground(createRoundedBg(COLOR_GOLD, COLOR_GOLD, 12, 1));
        btnGenerateAiImage.setTextColor(Color.WHITE);
        btnGenerateAiImage.setAllCaps(false);
        btnGenerateAiImage.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams p2 = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p2.topMargin = dp(8);
        btnGenerateAiImage.setLayoutParams(p2);
        btnGenerateAiImage.setOnClickListener(v -> showNextAiVariant());
        root.addView(btnGenerateAiImage);

        btnPickGalleryImage = new Button(this);
        btnPickGalleryImage.setText("Choose Photo From Gallery");
        btnPickGalleryImage.setBackground(createRoundedBg("#FFFFFF", COLOR_MAROON, 12, 2));
        btnPickGalleryImage.setTextColor(Color.parseColor(COLOR_MAROON));
        btnPickGalleryImage.setAllCaps(false);
        LinearLayout.LayoutParams pPick = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pPick.topMargin = dp(8);
        btnPickGalleryImage.setLayoutParams(pPick);
        btnPickGalleryImage.setOnClickListener(v -> galleryPickerLauncher.launch(new String[]{"image/*"}));
        root.addView(btnPickGalleryImage);

        btnSaveEventPlan = new Button(this);
        btnSaveEventPlan.setText("Save Event Plan");
        btnSaveEventPlan.setBackground(createRoundedBg(COLOR_SOFT_CREAM, COLOR_GOLD_BORDER, 12, 2));
        btnSaveEventPlan.setTextColor(Color.parseColor(COLOR_MAROON));
        btnSaveEventPlan.setAllCaps(false);
        btnSaveEventPlan.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams p3 = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p3.topMargin = dp(8);
        btnSaveEventPlan.setLayoutParams(p3);
        btnSaveEventPlan.setOnClickListener(v -> saveCurrentEventPlan());
        root.addView(btnSaveEventPlan);

        LinearLayout previewCard = new LinearLayout(this);
        previewCard.setOrientation(LinearLayout.VERTICAL);
        previewCard.setBackground(createRoundedBg("#FFFFFF", COLOR_GOLD_BORDER, 16, 2));
        previewCard.setPadding(dp(14), dp(14), dp(14), dp(14));
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.topMargin = dp(12);
        previewCard.setLayoutParams(cardLp);

        LinearLayout topPreviewRow = new LinearLayout(this);
        topPreviewRow.setOrientation(LinearLayout.HORIZONTAL);
        topPreviewRow.setGravity(Gravity.CENTER_VERTICAL);

        tvPreviewTitle = new TextView(this);
        tvPreviewTitle.setText("Your Event Concept");
        tvPreviewTitle.setTextColor(Color.parseColor(COLOR_MAROON));
        tvPreviewTitle.setTextSize(16f);
        tvPreviewTitle.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tvPreviewTitle.setLayoutParams(titleLp);

        tvAiBadge = new TextView(this);
        tvAiBadge.setText("EVENT PREVIEW");
        tvAiBadge.setTextColor(Color.WHITE);
        tvAiBadge.setTextSize(10f);
        tvAiBadge.setTypeface(null, Typeface.BOLD);
        tvAiBadge.setPadding(dp(8), dp(4), dp(8), dp(4));
        tvAiBadge.setBackground(createRoundedBg(COLOR_MAROON, COLOR_MAROON, 8, 1));

        topPreviewRow.addView(tvPreviewTitle);
        topPreviewRow.addView(tvAiBadge);
        previewCard.addView(topPreviewRow);

        ivEventPreview = new ImageView(this);
        LinearLayout.LayoutParams imgLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(220));
        imgLp.topMargin = dp(10);
        imgLp.bottomMargin = dp(10);
        ivEventPreview.setLayoutParams(imgLp);
        ivEventPreview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        ivEventPreview.setAdjustViewBounds(true);
        previewCard.addView(ivEventPreview);

        tvPreviewChips = new TextView(this);
        tvPreviewChips.setTextColor(Color.parseColor(COLOR_MAROON));
        tvPreviewChips.setTextSize(12f);
        tvPreviewChips.setTypeface(null, Typeface.BOLD);
        tvPreviewChips.setBackground(createRoundedBg(COLOR_SOFT_CREAM, COLOR_GOLD_BORDER, 10, 1));
        tvPreviewChips.setPadding(dp(10), dp(8), dp(10), dp(8));
        previewCard.addView(tvPreviewChips);

        tvPreviewSummary = new TextView(this);
        tvPreviewSummary.setTextColor(Color.parseColor(COLOR_TEXT));
        tvPreviewSummary.setTextSize(12f);
        LinearLayout.LayoutParams sumLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sumLp.topMargin = dp(8);
        tvPreviewSummary.setLayoutParams(sumLp);
        previewCard.addView(tvPreviewSummary);

        root.addView(previewCard);

        TextView tvSavedHeader = new TextView(this);
        tvSavedHeader.setText("My Saved Event Plans");
        tvSavedHeader.setTextColor(Color.parseColor(COLOR_MAROON));
        tvSavedHeader.setTextSize(16f);
        tvSavedHeader.setTypeface(null, Typeface.BOLD);
        tvSavedHeader.setPadding(0, dp(20), 0, dp(8));
        root.addView(tvSavedHeader);

        savedPlansContainer = new LinearLayout(this);
        savedPlansContainer.setOrientation(LinearLayout.VERTICAL);
        root.addView(savedPlansContainer);

        scrollView.addView(root);
        setContentView(scrollView);

        spEventType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == lastEventPosition) {
                    return;
                }
                lastEventPosition = position;
                customPickedImageUri = null;
                aiImageActiveForCurrentSelection = false;
                currentVariantIndex = 0;
                applyEventPresetDefaults(eventOptions[position]);
                renderEventPreview();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void applyEventPresetDefaults(String eventName) {
        String lower = eventName.toLowerCase(Locale.ROOT);
        if (lower.contains("dholki")) {
            etThemeColours.setText("Marigold Yellow, Hot Pink & Brass Gold");
            etStageBackdrop.setText("Traditional dholki seating, fairy lights & marigold garlands");
            etEntranceWalkway.setText("Warm lantern walkway & floral welcome arch");
            etSeatingTables.setText("Floor cushions, bolsters & low brass tea tables");
            etLighting.setText("Warm fairy lights & hanging brass lanterns");
            etFoodMenu.setText("Samosay, pakoray, dhai bhallas, chai & gulab jamun");
            etEntertainment.setText("Dholki night, traditional songs & family skits");
            etOutfitsMakeupPhoto.setText("Festive gharara/kurta, soft glam makeup & candid photos");
            etGuestCount.setText("120 guests");
            etBudgetPkr.setText("PKR 250,000");
        } else if (lower.contains("mehndi")) {
            etThemeColours.setText("Yellow & Emerald Green Marigold");
            etStageBackdrop.setText("Floral marigold & jasmine backdrop with decorated swing");
            etEntranceWalkway.setText("Flower petal walkway & festive entrance gate");
            etSeatingTables.setText("Low floor seating & round guest tables with floral runners");
            etLighting.setText("Golden fairy lights, warm bulbs & string decor");
            etFoodMenu.setText("Gol gappay, chaat counter, chicken biryani, seekh kabab & kheer");
            etEntertainment.setText("Choreographed dance entries, dhol & festive playlist");
            etOutfitsMakeupPhoto.setText("Vibrant lehnga/sharara, glowing makeup & golden-hour shots");
            etGuestCount.setText("220 guests");
            etBudgetPkr.setText("PKR 550,000");
        } else if (lower.contains("walima")) {
            etThemeColours.setText("Champagne Ivory, Dusty Rose & Gold");
            etStageBackdrop.setText("Elegant floral stage with white roses & soft backdrop");
            etEntranceWalkway.setText("Clean reception walkway with floral pillars");
            etSeatingTables.setText("Round banquet tables with ivory linen & candle centrepieces");
            etLighting.setText("Soft warm chandeliers, pin-spots & ambient glow");
            etFoodMenu.setText("Mutton korma, chicken pulao, live grill, salads & shahi tukray");
            etEntertainment.setText("Soft instrumental reception music & couple portrait session");
            etOutfitsMakeupPhoto.setText("Elegant bridal pishwas/gown, soft glam & classic portraits");
            etGuestCount.setText("300 guests");
            etBudgetPkr.setText("PKR 850,000");
        } else {
            etThemeColours.setText("Royal Crimson, Burgundy & Heritage Gold");
            etStageBackdrop.setText("Grand royal stage with roses, drapes & gold accents");
            etEntranceWalkway.setText("Royal floral walkway & grand entrance");
            etSeatingTables.setText("Round banquet tables with gold-rimmed plates & centrepieces");
            etLighting.setText("Grand chandeliers, warm stage lighting & ambient spotlights");
            etFoodMenu.setText("Mutton biryani, beef/chicken karahi, live naan/BBQ & desserts");
            etEntertainment.setText("Wedding procession music, Nikkah ceremony & highlight film");
            etOutfitsMakeupPhoto.setText("Signature bridal lehnga, bridal makeup & full photo/video team");
            etGuestCount.setText("350 guests");
            etBudgetPkr.setText("PKR 1,200,000");
        }
    }

    private void showNextAiVariant() {
        String eventName = getSelectedEvent();
        customPickedImageUri = null;

        List<Integer> variants = getAvailableVariantsForEvent(eventName);
        if (variants.isEmpty()) {
            aiImageActiveForCurrentSelection = false;
            renderEventPreview();
            return;
        }

        aiImageActiveForCurrentSelection = true;
        currentVariantIndex = (currentVariantIndex + 1) % variants.size();
        renderEventPreview();
    }

    private List<Integer> getAvailableVariantsForEvent(String eventName) {
        String base = eventName.toLowerCase(Locale.ROOT);
        String[] names = {
                "img_event_" + base,
                "img_event_" + base + "_2",
                "img_event_" + base + "_3",
                "img_event_" + base + "_4"
        };
        List<Integer> found = new ArrayList<>();
        for (String name : names) {
            int resId = getResources().getIdentifier(name, "drawable", getPackageName());
            if (resId != 0) {
                found.add(resId);
            }
        }
        return found;
    }

    private int getFallbackDrawableResId() {
        int res = getResources().getIdentifier("img_event_dholki", "drawable", getPackageName());
        return res != 0 ? res : android.R.drawable.ic_menu_gallery;
    }

    private boolean loadInto(ImageView target, int drawableResId, Uri uri, int reqW, int reqH) {
        if (target == null) return false;
        if (uri != null) {
            try (InputStream is = getContentResolver().openInputStream(uri)) {
                if (is != null) {
                    BitmapFactory.Options opts = new BitmapFactory.Options();
                    opts.inJustDecodeBounds = true;
                    BitmapFactory.decodeStream(is, null, opts);
                    opts.inSampleSize = calculateInSampleSize(opts, reqW, reqH);
                    opts.inJustDecodeBounds = false;
                }
            } catch (Exception ignored) {
            }
            try (InputStream is2 = getContentResolver().openInputStream(uri)) {
                if (is2 != null) {
                    BitmapFactory.Options opts2 = new BitmapFactory.Options();
                    opts2.inJustDecodeBounds = true;
                    BitmapFactory.decodeStream(is2, null, opts2);
                    try (InputStream is3 = getContentResolver().openInputStream(uri)) {
                        if (is3 != null) {
                            BitmapFactory.Options decodeOpts = new BitmapFactory.Options();
                            decodeOpts.inSampleSize = calculateInSampleSize(opts2, reqW, reqH);
                            Bitmap bm = BitmapFactory.decodeStream(is3, null, decodeOpts);
                            if (bm != null) {
                                target.setImageBitmap(bm);
                                return true;
                            }
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        }
        if (drawableResId != 0) {
            target.setImageResource(drawableResId);
            return true;
        }
        return false;
    }

    private int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {
        int height = options.outHeight;
        int width = options.outWidth;
        int inSampleSize = 1;
        if (height > reqHeight || width > reqWidth) {
            final int halfHeight = height / 2;
            final int halfWidth = width / 2;
            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }
        return Math.max(1, inSampleSize);
    }

    private void renderEventPreview() {
        String eventName = getSelectedEvent();
        tvPreviewTitle.setText("Your " + eventName + " Concept");

        int reqW = Math.max(1, getResources().getDisplayMetrics().widthPixels);
        int reqH = Math.max(1, dp(220));

        if (customPickedImageUri != null) {
            loadInto(ivEventPreview, 0, customPickedImageUri, reqW, reqH);
            tvAiBadge.setText("EVENT PREVIEW");
            tvAiBadge.setBackground(createRoundedBg(COLOR_MAROON, COLOR_MAROON, 8, 1));
        } else {
            List<Integer> variants = getAvailableVariantsForEvent(eventName);
            int resId;
            if (!variants.isEmpty()) {
                int safeIdx = Math.max(0, Math.min(currentVariantIndex, variants.size() - 1));
                resId = variants.get(safeIdx);
            } else {
                resId = getFallbackDrawableResId();
            }
            loadInto(ivEventPreview, resId, null, reqW, reqH);

            if (aiImageActiveForCurrentSelection && !variants.isEmpty()) {
                tvAiBadge.setText("AI PREVIEW");
                tvAiBadge.setBackground(createRoundedBg(COLOR_GOLD, COLOR_GOLD, 8, 1));
            } else {
                tvAiBadge.setText("EVENT PREVIEW");
                tvAiBadge.setBackground(createRoundedBg(COLOR_MAROON, COLOR_MAROON, 8, 1));
            }
        }

        updatePreviewChipsAndSummary();
    }

    private void updatePreviewChipsAndSummary() {
        tvPreviewChips.setText("Theme: " + val(etThemeColours)
                + "  |  Guests: " + val(etGuestCount)
                + "  |  Budget: " + val(etBudgetPkr));

        tvPreviewSummary.setText("Stage: " + val(etStageBackdrop)
                + "\nEntrance: " + val(etEntranceWalkway)
                + "\nSeating: " + val(etSeatingTables) + " • Lighting: " + val(etLighting)
                + "\nMenu: " + val(etFoodMenu)
                + "\nEntertainment: " + val(etEntertainment)
                + "\nOutfits & Photo: " + val(etOutfitsMakeupPhoto));
    }

    private void saveCurrentEventPlan() {
        String eventName = getSelectedEvent();
        renderEventPreview();

        try {
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            JSONArray arr = new JSONArray(prefs.getString(KEY_SAVED_PLANS, "[]"));

            JSONObject obj = new JSONObject();
            obj.put("event", eventName);
            obj.put("theme", val(etThemeColours));
            obj.put("stage", val(etStageBackdrop));
            obj.put("entrance", val(etEntranceWalkway));
            obj.put("seating", val(etSeatingTables));
            obj.put("lighting", val(etLighting));
            obj.put("food", val(etFoodMenu));
            obj.put("entertainment", val(etEntertainment));
            obj.put("outfitsMakeupPhoto", val(etOutfitsMakeupPhoto));
            obj.put("guests", val(etGuestCount));
            obj.put("budget", val(etBudgetPkr));
            obj.put("dateTag", getTodayDateLabel());
            obj.put("variant", currentVariantIndex);
            obj.put("imageUri", customPickedImageUri != null ? customPickedImageUri.toString() : "");

            arr.put(obj);
            prefs.edit().putString(KEY_SAVED_PLANS, arr.toString()).apply();

            renderSavedPlansCards();
            Toast.makeText(this, eventName + " plan saved", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Could not save event plan", Toast.LENGTH_SHORT).show();
        }
    }

    private void renderSavedPlansCards() {
        if (savedPlansContainer == null) return;
        savedPlansContainer.removeAllViews();

        try {
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            JSONArray arr = new JSONArray(prefs.getString(KEY_SAVED_PLANS, "[]"));

            if (arr.length() == 0) {
                TextView emptyTv = new TextView(this);
                emptyTv.setText("No saved event plans yet.");
                emptyTv.setTextColor(Color.parseColor(COLOR_MUTED));
                emptyTv.setTextSize(13f);
                emptyTv.setPadding(dp(4), dp(6), dp(4), dp(12));
                savedPlansContainer.addView(emptyTv);
                return;
            }

            for (int i = arr.length() - 1; i >= 0; i--) {
                final int targetIndex = i;
                final JSONObject item = arr.optJSONObject(i);
                if (item == null) continue;

                String evName = item.optString("event", "Event");
                String budget = item.optString("budget", "PKR —");
                String guests = item.optString("guests", "Guests —");
                String dateTag = item.optString("dateTag", "");

                LinearLayout rowCard = new LinearLayout(this);
                rowCard.setOrientation(LinearLayout.HORIZONTAL);
                rowCard.setGravity(Gravity.CENTER_VERTICAL);
                rowCard.setBackground(createRoundedBg("#FFFFFF", COLOR_GOLD_BORDER, 14, 1));
                rowCard.setPadding(dp(10), dp(10), dp(10), dp(10));
                LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rLp.bottomMargin = dp(10);
                rowCard.setLayoutParams(rLp);

                ImageView thumb = new ImageView(this);
                LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(dp(64), dp(52));
                tLp.rightMargin = dp(12);
                thumb.setLayoutParams(tLp);
                thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
                loadSavedThumbnail(thumb, item);

                LinearLayout infoCol = new LinearLayout(this);
                infoCol.setOrientation(LinearLayout.VERTICAL);
                infoCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                TextView tvName = new TextView(this);
                tvName.setText(evName);
                tvName.setTextColor(Color.parseColor(COLOR_MAROON));
                tvName.setTextSize(15f);
                tvName.setTypeface(null, Typeface.BOLD);

                TextView tvMeta = new TextView(this);
                String metaText = budget + " • " + guests;
                if (!TextUtils.isEmpty(dateTag)) {
                    metaText = metaText + " • " + dateTag;
                }
                tvMeta.setText(metaText);
                tvMeta.setTextColor(Color.parseColor(COLOR_MUTED));
                tvMeta.setTextSize(12f);

                infoCol.addView(tvName);
                infoCol.addView(tvMeta);

                Button btnDelete = new Button(this);
                btnDelete.setText("Delete");
                btnDelete.setTextSize(11f);
                btnDelete.setAllCaps(false);
                btnDelete.setTextColor(Color.WHITE);
                btnDelete.setBackground(createRoundedBg(COLOR_MAROON, COLOR_MAROON, 8, 1));
                btnDelete.setMinHeight(dp(34));
                btnDelete.setMinimumHeight(dp(34));
                btnDelete.setPadding(dp(10), dp(4), dp(10), dp(4));
                btnDelete.setOnClickListener(v -> deleteSavedPlanAt(targetIndex));

                rowCard.addView(thumb);
                rowCard.addView(infoCol);
                rowCard.addView(btnDelete);

                rowCard.setOnClickListener(v -> showFullPlanDialog(item));
                savedPlansContainer.addView(rowCard);
            }
        } catch (Exception ignored) {
        }
    }

    private void loadSavedThumbnail(ImageView thumb, JSONObject item) {
        int reqW = Math.max(1, dp(128));
        int reqH = Math.max(1, dp(104));

        String uriString = item.optString("imageUri", "");
        if (!TextUtils.isEmpty(uriString)) {
            boolean ok = loadInto(thumb, 0, Uri.parse(uriString), reqW, reqH);
            if (ok) return;
        }

        String evName = item.optString("event", "Event");
        List<Integer> variants = getAvailableVariantsForEvent(evName);
        int resId;
        if (!variants.isEmpty()) {
            int idx = Math.max(0, Math.min(item.optInt("variant", 0), variants.size() - 1));
            resId = variants.get(idx);
        } else {
            resId = getFallbackDrawableResId();
        }
        loadInto(thumb, resId, null, reqW, reqH);
    }

    private void showFullPlanDialog(JSONObject item) {
        String evName = item.optString("event", "Event");
        String details = "Theme & Colours: " + item.optString("theme", "-")
                + "\nStage & Backdrop: " + item.optString("stage", "-")
                + "\nEntrance & Walkway: " + item.optString("entrance", "-")
                + "\nSeating & Tables: " + item.optString("seating", "-")
                + "\nLighting: " + item.optString("lighting", "-")
                + "\nFood & Menu: " + item.optString("food", "-")
                + "\nEntertainment: " + item.optString("entertainment", "-")
                + "\nOutfits, Makeup & Photo: " + item.optString("outfitsMakeupPhoto", "-")
                + "\nGuest Count: " + item.optString("guests", "-")
                + "\nBudget: " + item.optString("budget", "-");

        new AlertDialog.Builder(this)
                .setTitle(evName + " Plan")
                .setMessage(details)
                .setPositiveButton("Close", null)
                .show();
    }

    private void deleteSavedPlanAt(int index) {
        try {
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            JSONArray arr = new JSONArray(prefs.getString(KEY_SAVED_PLANS, "[]"));
            if (index >= 0 && index < arr.length()) {
                arr.remove(index);
                prefs.edit().putString(KEY_SAVED_PLANS, arr.toString()).apply();
                renderSavedPlansCards();
                Toast.makeText(this, "Plan deleted", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception ignored) {
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}