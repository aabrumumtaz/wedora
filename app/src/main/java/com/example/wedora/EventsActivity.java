package com.example.wedora;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
// Ceremony planning screen for Dholki, Mehndi, Barat, and Walima with Firestore sync.

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class EventsActivity extends AppCompatActivity {

    private static final String COLOR_BG = "#FAF6F0";
    private static final String COLOR_CARD = "#FFFFFF";
    private static final String COLOR_CREAM = "#F7EFE2";
    private static final String COLOR_MAROON = "#5A1220";
    private static final String COLOR_GOLD = "#C6973F";
    private static final String COLOR_TEXT = "#2B2123";
    private static final String COLOR_MUTED = "#6E5C5F";

    private static class MediaItem {
        final String title;
        final String subtitle;
        final String drawableName;
        final String rawResName;

        MediaItem(String title, String subtitle, String drawableName, String rawResName) {
            this.title = title;
            this.subtitle = subtitle;
            this.drawableName = drawableName;
            this.rawResName = rawResName;
        }
    }

    private String currentEvent = "Dholki";
    private MediaPlayer mediaPlayer;
    private String activePlayingRawName = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String extraEvent = null;
        if (getIntent() != null) {
            extraEvent = getIntent().getStringExtra(MainActivity.EXTRA_CELEBRATION_EVENT);
        }
        currentEvent = normalizeEventName(extraEvent);

        buildEventDetailUi();
    }

    @Override
    protected void onDestroy() {
        stopAudioPlayback();
        super.onDestroy();
    }

    private String normalizeEventName(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return "Dholki";
        }
        String lower = raw.trim().toLowerCase(Locale.getDefault());
        if (lower.contains("mehndi")) return "Mehndi";
        if (lower.contains("baraat") || lower.contains("barat")) return "Barat";
        if (lower.contains("walima") || lower.contains("valima")) return "Walima";
        return "Dholki";
    }

    private void buildEventDetailUi() {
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
        btnBack.setBackground(createPillBg(COLOR_CREAM, COLOR_GOLD, 10, 1));
        btnBack.setOnClickListener(v -> finish());

        TextView tvTitle = new TextView(this);
        tvTitle.setText(currentEvent + " Celebration");
        tvTitle.setTextColor(Color.parseColor(COLOR_MAROON));
        tvTitle.setTextSize(22f);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setPadding(dp(12), 0, 0, 0);

        topBar.addView(btnBack);
        topBar.addView(tvTitle);
        root.addView(topBar);

        TextView tvSub = new TextView(this);
        tvSub.setText("Kisi bhi section (Dress, Hairstyle, Food, Song) par click karein taake " + currentEvent + " ki items open hon.");
        tvSub.setTextColor(Color.parseColor(COLOR_MUTED));
        tvSub.setTextSize(13f);
        tvSub.setPadding(0, dp(8), 0, dp(14));
        root.addView(tvSub);

        Button btnOpenDesigner = new Button(this);
        btnOpenDesigner.setText("Open Full Event Designer");
        btnOpenDesigner.setTextColor(Color.WHITE);
        btnOpenDesigner.setTextSize(13f);
        btnOpenDesigner.setTypeface(null, Typeface.BOLD);
        btnOpenDesigner.setAllCaps(false);
        btnOpenDesigner.setMinHeight(dp(44));
        btnOpenDesigner.setMinimumHeight(dp(44));
        btnOpenDesigner.setBackground(createPillBg(COLOR_MAROON, COLOR_MAROON, 14, 1));
        LinearLayout.LayoutParams designerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        designerLp.bottomMargin = dp(16);
        btnOpenDesigner.setLayoutParams(designerLp);
        btnOpenDesigner.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(EventsActivity.this, EventDesignerActivity.class);
                intent.putExtra(MainActivity.EXTRA_CELEBRATION_EVENT, currentEvent);
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this, "Event Designer open nahi ho saka", Toast.LENGTH_SHORT).show();
            }
        });
        root.addView(btnOpenDesigner);

        root.addView(buildSectionCard(currentEvent + " Dress", "Dress"));
        root.addView(buildSectionCard(currentEvent + " Hairstyle", "Hairstyle"));
        root.addView(buildSectionCard(currentEvent + " Food", "Food"));
        root.addView(buildSectionCard(currentEvent + " Song", "Song"));

        scrollView.addView(root);
        setContentView(scrollView);
    }

    private LinearLayout buildSectionCard(String cardTitle, String category) {
        List<MediaItem> items = getItemsForEventAndCategory(currentEvent, category);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(createPillBg(COLOR_CARD, COLOR_GOLD, 16, 1));
        card.setPadding(dp(14), dp(14), dp(14), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(12);
        card.setLayoutParams(lp);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(cardTitle);
        tvTitle.setTextColor(Color.parseColor(COLOR_MAROON));
        tvTitle.setTextSize(16f);
        tvTitle.setTypeface(null, Typeface.BOLD);
        card.addView(tvTitle);

        StringBuilder namesPreview = new StringBuilder();
        for (MediaItem m : items) {
            if (namesPreview.length() > 0) namesPreview.append(" • ");
            namesPreview.append(m.title);
        }

        TextView tvBody = new TextView(this);
        tvBody.setText(namesPreview.toString());
        tvBody.setTextColor(Color.parseColor(COLOR_TEXT));
        tvBody.setTextSize(13f);
        tvBody.setPadding(0, dp(6), 0, dp(6));
        card.addView(tvBody);

        String actionLabel = "Song".equals(category)
                ? "Tap to view & play " + currentEvent + " songs (" + items.size() + ") →"
                : "Tap to view " + currentEvent + " " + category + " pictures (" + items.size() + ") →";

        TextView tvAction = new TextView(this);
        tvAction.setText(actionLabel);
        tvAction.setTextColor(Color.parseColor(COLOR_MAROON));
        tvAction.setTextSize(12f);
        tvAction.setTypeface(null, Typeface.BOLD);
        card.addView(tvAction);

        card.setOnClickListener(v -> showGalleryDialog(currentEvent + " — " + category, items));
        return card;
    }

    private List<MediaItem> getItemsForEventAndCategory(String event, String category) {
        String ev = event.toLowerCase(Locale.getDefault());
        String cat = category.toLowerCase(Locale.getDefault());
        List<MediaItem> result = new ArrayList<>();

        if ("song".equals(cat)) {
            List<String> rawSongs;
            if ("mehndi".equals(ev)) {
                rawSongs = Arrays.asList("mehndi_bole_chudiyan", "mehndi_chitta_kukkad", "mehndi_kala_chashma");
            } else if ("barat".equals(ev)) {
                rawSongs = Arrays.asList("barat_din_shagna_da", "barat_kabira", "barat_sajdaa");
            } else if ("walima".equals(ev)) {
                rawSongs = Arrays.asList("walima_pee_loon", "walima_raabta", "walima_tum_hi_ho");
            } else {
                rawSongs = Arrays.asList("dholki_ghaghra", "dholki_london_thumakda", "dholki_navrai_majhi");
            }

            for (String rawName : rawSongs) {
                String niceTitle = formatSongTitle(rawName, ev);
                result.add(new MediaItem(niceTitle, event + " Song • " + rawName + ".mp3", "img_event_" + ev, rawName));
            }
            return result;
        }

        List<String> knownDrawables;
        if ("dress".equals(cat)) {
            if ("mehndi".equals(ev)) {
                knownDrawables = Arrays.asList("dress_mehndi_lehenga_1", "dress_mehndi_sharara_1");
            } else if ("barat".equals(ev)) {
                knownDrawables = Arrays.asList("dress_barat_gown_1", "dress_barat_lehenga_1", "dress_barat_lehenga_2");
            } else if ("walima".equals(ev)) {
                knownDrawables = Arrays.asList("dress_walima_gown_1", "dress_walima_lehenga_1");
            } else {
                knownDrawables = Arrays.asList("dress_dholki_anarkali_1", "dress_dholki_sharara_1");
            }
        } else if ("hairstyle".equals(cat)) {
            if ("mehndi".equals(ev)) {
                knownDrawables = Arrays.asList("hairstyle_mehndi_gajra_bun", "hairstyle_mehndi_half_up");
            } else if ("barat".equals(ev)) {
                knownDrawables = Arrays.asList("hairstyle_barat_royal_bun", "hairstyle_barat_sculpted_updo");
            } else if ("walima".equals(ev)) {
                knownDrawables = Arrays.asList("hairstyle_walima_sleek_bun", "hairstyle_walima_soft_waves");
            } else {
                knownDrawables = Arrays.asList("hairstyle_dholki_braid", "hairstyle_dholki_waves");
            }
        } else {
            if ("mehndi".equals(ev)) {
                knownDrawables = Arrays.asList("food_mehndi_bbq_kabab", "food_mehndi_chaat_golgappay", "food_mehndi_kulfi_falooda");
            } else if ("barat".equals(ev)) {
                knownDrawables = Arrays.asList(
                        "food_barat_chicken_qorma", "food_barat_kachumber_salad", "food_barat_mutton_dum_biryani",
                        "food_barat_rabri", "food_barat_roghni_naan", "food_barat_shahi_zarda", "food_barat_zeera_pulao"
                );
            } else if ("walima".equals(ev)) {
                knownDrawables = Arrays.asList(
                        "food_walima_almond_pulao", "food_walima_beef_nihari", "food_walima_chocolate_fruit_tart",
                        "food_walima_grilled_chicken_steak", "food_walima_mutton_kunna", "food_walima_rasmalai"
                );
            } else {
                knownDrawables = Arrays.asList("food_dholki_chai", "food_dholki_jalebi_gulabjamun", "food_dholki_samosa_patties");
            }
        }

        for (String drawableName : knownDrawables) {
            int resId = getResources().getIdentifier(drawableName, "drawable", getPackageName());
            String niceTitle = formatDrawableTitle(drawableName, ev, cat);
            if (resId != 0) {
                result.add(new MediaItem(niceTitle, event + " " + category, drawableName, null));
            } else {
                result.add(new MediaItem(niceTitle, event + " " + category + " (" + drawableName + ")", "img_event_" + ev, null));
            }
        }

        return result;
    }

    private String formatSongTitle(String rawName, String eventLower) {
        String cleaned = rawName;
        if (cleaned.startsWith(eventLower + "_")) {
            cleaned = cleaned.substring((eventLower + "_").length());
        }
        String[] parts = cleaned.split("_");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (p.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(p.charAt(0)));
            if (p.length() > 1) sb.append(p.substring(1));
        }
        return sb.length() > 0 ? sb.toString() : rawName;
    }

    private String formatDrawableTitle(String drawableName, String eventLower, String catLower) {
        String cleaned = drawableName;
        if (cleaned.startsWith(catLower + "_" + eventLower + "_")) {
            cleaned = cleaned.substring((catLower + "_" + eventLower + "_").length());
        } else if (cleaned.startsWith(catLower + "_")) {
            cleaned = cleaned.substring((catLower + "_").length());
        }
        String[] parts = cleaned.split("_");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (p.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(p.charAt(0)));
            if (p.length() > 1) sb.append(p.substring(1));
        }
        return sb.length() > 0 ? sb.toString() : drawableName;
    }

    private void showGalleryDialog(String dialogTitle, List<MediaItem> items) {
        ScrollView sv = new ScrollView(this);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(12), dp(16), dp(16));

        List<Button> playButtons = new ArrayList<>();
        List<String> buttonRawNames = new ArrayList<>();

        for (MediaItem item : items) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(createPillBg(COLOR_CREAM, COLOR_GOLD, 12, 1));
            card.setPadding(dp(12), dp(12), dp(12), dp(12));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dp(12);
            card.setLayoutParams(lp);

            if (!TextUtils.isEmpty(item.drawableName)) {
                int resId = getResources().getIdentifier(item.drawableName, "drawable", getPackageName());
                if (resId != 0) {
                    ImageView iv = new ImageView(this);
                    LinearLayout.LayoutParams imgLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    iv.setLayoutParams(imgLp);
                    iv.setAdjustViewBounds(true);
                    iv.setMaxHeight(dp(240));
                    iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    iv.setImageResource(resId);
                    card.addView(iv);
                }
            }

            TextView tvTitle = new TextView(this);
            tvTitle.setText(item.title);
            tvTitle.setTextColor(Color.parseColor(COLOR_MAROON));
            tvTitle.setTextSize(15f);
            tvTitle.setTypeface(null, Typeface.BOLD);
            tvTitle.setPadding(0, dp(8), 0, dp(2));
            card.addView(tvTitle);

            TextView tvSub = new TextView(this);
            tvSub.setText(item.subtitle);
            tvSub.setTextColor(Color.parseColor(COLOR_TEXT));
            tvSub.setTextSize(12f);
            card.addView(tvSub);

            if (!TextUtils.isEmpty(item.rawResName)) {
                Button btnPlay = new Button(this);
                boolean isSamePlaying = item.rawResName.equals(activePlayingRawName) && mediaPlayer != null && mediaPlayer.isPlaying();
                btnPlay.setText(isSamePlaying ? "Stop Song" : "Play Song");
                btnPlay.setTextColor(Color.WHITE);
                btnPlay.setTextSize(12f);
                btnPlay.setTypeface(null, Typeface.BOLD);
                btnPlay.setAllCaps(false);
                btnPlay.setBackground(createPillBg(COLOR_MAROON, COLOR_MAROON, 12, 1));
                LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                btnLp.topMargin = dp(8);
                btnPlay.setLayoutParams(btnLp);

                playButtons.add(btnPlay);
                buttonRawNames.add(item.rawResName);

                btnPlay.setOnClickListener(v -> {
                    toggleSongPlayback(item.rawResName, item.title);
                    refreshPlayButtonLabels(playButtons, buttonRawNames);
                });
                card.addView(btnPlay);
            }

            box.addView(card);
        }

        sv.addView(box);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(dialogTitle)
                .setView(sv)
                .setPositiveButton("Close", (DialogInterface d, int which) -> stopAudioPlayback())
                .create();

        dialog.setOnDismissListener(d -> stopAudioPlayback());
        dialog.show();
    }

    private void toggleSongPlayback(String rawName, String title) {
        if (rawName.equals(activePlayingRawName) && mediaPlayer != null && mediaPlayer.isPlaying()) {
            stopAudioPlayback();
            Toast.makeText(this, "Stopped: " + title, Toast.LENGTH_SHORT).show();
            return;
        }

        stopAudioPlayback();

        int rawId = getResources().getIdentifier(rawName, "raw", getPackageName());
        if (rawId == 0) {
            Toast.makeText(this, "Raw file nahi mili: " + rawName, Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            mediaPlayer = MediaPlayer.create(this, rawId);
            if (mediaPlayer != null) {
                activePlayingRawName = rawName;
                mediaPlayer.setOnCompletionListener(mp -> stopAudioPlayback());
                mediaPlayer.start();
                Toast.makeText(this, "Playing: " + title, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Song play nahi ho saka", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            stopAudioPlayback();
            Toast.makeText(this, "Audio error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void refreshPlayButtonLabels(List<Button> buttons, List<String> rawNames) {
        for (int i = 0; i < buttons.size(); i++) {
            String raw = rawNames.get(i);
            boolean playing = raw.equals(activePlayingRawName) && mediaPlayer != null && mediaPlayer.isPlaying();
            buttons.get(i).setText(playing ? "Stop Song" : "Play Song");
        }
    }

    private void stopAudioPlayback() {
        activePlayingRawName = null;
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
            } catch (Exception ignored) {
            }
            try {
                mediaPlayer.release();
            } catch (Exception ignored) {
            }
            mediaPlayer = null;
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