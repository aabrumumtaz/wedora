package com.example.wedora;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.OpenableColumns;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class OfflineAudioPlaylistActivity extends AppCompatActivity {

    public static final String PREFS_AUDIO = "wedora_offline_playlist_prefs";
    public static final String KEY_CUSTOM_SONGS_JSON = "custom_songs_json";

    private static final String COLOR_BG = "#FAF6F0";
    private static final String COLOR_CARD = "#FFFFFF";
    private static final String COLOR_SOFT_CREAM = "#F7EFE2";
    private static final String COLOR_MAROON = "#5A1220";
    private static final String COLOR_GOLD = "#C6973F";
    private static final String COLOR_MUTED = "#6E5C5F";
    private static final String COLOR_CHIP_INACTIVE = "#8C583A";

    private static final String[] EVENTS = {"Dholki", "Mehndi", "Barat", "Walima"};
    private static final int SEEK_STEP_MS = 10_000;

    private static class SongTrack {
        final String id;
        final String eventName;
        final String title;
        final String artistOrMood;
        final String rawResName;
        final String audioUriString;
        final boolean isCustom;

        SongTrack(String id, String eventName, String title,
                  String artistOrMood, String rawResName, String audioUriString, boolean isCustom) {
            this.id = id;
            this.eventName = eventName;
            this.title = title;
            this.artistOrMood = artistOrMood;
            this.rawResName = rawResName;
            this.audioUriString = audioUriString;
            this.isCustom = isCustom;
        }
    }

    private final List<SongTrack> defaultSongs = new ArrayList<>();
    private final List<SongTrack> customSongs = new ArrayList<>();
    private final Map<String, Button> eventButtons = new LinkedHashMap<>();

    private LinearLayout songsContainer;
    private TextView tvProgressInfo;
    private SeekBar seekBarAudio;
    private boolean isUserSeeking = false;

    private String selectedEvent = "Dholki";
    private String activeTrackTitle = "No song playing";
    private MediaPlayer mediaPlayer;

    private final Handler progressHandler = new Handler(Looper.getMainLooper());
    private final Runnable progressRunnable = new Runnable() {
        @Override
        public void run() {
            updatePlaybackProgressUi();
            progressHandler.postDelayed(this, 400);
        }
    };

    // Pending dialog references when picking audio from phone storage
    private EditText pendingTitleInput;
    private EditText pendingMoodInput;
    private TextView pendingFileLabel;
    private String pendingPickedUri = "";
    private String pendingPickedFileName = "";
    private String[] pendingChosenEvent;

    private final ActivityResultLauncher<String[]> audioPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    try {
                        getContentResolver().takePersistableUriPermission(
                                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (Exception ignored) {
                    }
                    pendingPickedUri = uri.toString();
                    pendingPickedFileName = resolveDisplayName(uri);

                    if (pendingTitleInput != null && TextUtils.isEmpty(pendingTitleInput.getText().toString().trim())) {
                        String cleanTitle = pendingPickedFileName.replaceAll("\\.[^.]+$", "").replace('_', ' ');
                        pendingTitleInput.setText(cleanTitle);
                    }
                    if (pendingFileLabel != null) {
                        pendingFileLabel.setText("Selected File: " + pendingPickedFileName);
                    }
                    Toast.makeText(this, "Audio selected: " + pendingPickedFileName, Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        seedDefaultSongs();
        loadCustomSongs();
        buildUi();
        refreshSongs();
    }

    @Override
    protected void onStart() {
        super.onStart();
        progressHandler.post(progressRunnable);
    }

    @Override
    protected void onStop() {
        progressHandler.removeCallbacks(progressRunnable);
        releaseMediaPlayer();
        super.onStop();
    }

    private void seedDefaultSongs() {
        defaultSongs.clear();

        // Dholki (3 songs)
        defaultSongs.add(new SongTrack("s_dholki_1", "Dholki", "Navrai Majhi",
                "English Vinglish • Festive dholki dance track", "dholki_navrai_majhi", "", false));
        defaultSongs.add(new SongTrack("s_dholki_2", "Dholki", "Ghaghra",
                "Yeh Jawaani Hai Deewani • Energetic dholki beat", "dholki_ghaghra", "", false));
        defaultSongs.add(new SongTrack("s_dholki_3", "Dholki", "London Thumakda",
                "Queen • Upbeat sangeet & dholki celebration", "dholki_london_thumakda", "", false));

        // Mehndi (3 songs)
        defaultSongs.add(new SongTrack("s_mehndi_1", "Mehndi", "Bole Chudiyan",
                "Kabhi Khushi Kabhie Gham • Classic mehndi celebration song", "mehndi_bole_chudiyan", "", false));
        defaultSongs.add(new SongTrack("s_mehndi_2", "Mehndi", "Chitta Kukkad",
                "Lovely • Lively mehndi & dance floor track", "mehndi_chitta_kukkad", "", false));
        defaultSongs.add(new SongTrack("s_mehndi_3", "Mehndi", "Kala Chashma",
                "Baar Baar Dekho • High-energy mehndi party track", "mehndi_kala_chashma", "", false));

        // Barat (3 songs)
        defaultSongs.add(new SongTrack("s_barat_1", "Barat", "Din Shagna Da",
                "Phillauri • Graceful Barat & bridal moment song", "barat_din_shagna_da", "", false));
        defaultSongs.add(new SongTrack("s_barat_2", "Barat", "Sajdaa",
                "My Name Is Khan • Soulful wedding melody", "barat_sajdaa", "", false));
        defaultSongs.add(new SongTrack("s_barat_3", "Barat", "Kabira",
                "Yeh Jawaani Hai Deewani • Emotional & memorable wedding song", "barat_kabira", "", false));

        // Walima (3 songs)
        defaultSongs.add(new SongTrack("s_walima_1", "Walima", "Tum Hi Ho",
                "Aashiqui 2 • Romantic Walima evening song", "walima_tum_hi_ho", "", false));
        defaultSongs.add(new SongTrack("s_walima_2", "Walima", "Raabta",
                "Agent Vinod • Soft & elegant reception track", "walima_raabta", "", false));
        defaultSongs.add(new SongTrack("s_walima_3", "Walima", "Pee Loon",
                "Once Upon A Time In Mumbaai • Calm romantic reception ambience", "walima_pee_loon", "", false));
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
        tvTitle.setText("Songs & Playlist");
        tvTitle.setTextColor(Color.parseColor(COLOR_MAROON));
        tvTitle.setTextSize(20f);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setPadding(dp(12), 0, 0, 0);

        topBar.addView(btnBack);
        topBar.addView(tvTitle);
        root.addView(topBar);

        TextView tvSubtitle = new TextView(this);
        tvSubtitle.setText("Event-wise songs with phone storage audio, progress bar & seek controls");
        tvSubtitle.setTextColor(Color.parseColor(COLOR_MUTED));
        tvSubtitle.setTextSize(13f);
        tvSubtitle.setPadding(0, dp(6), 0, dp(10));
        root.addView(tvSubtitle);

        // Player Card with Song Name, Progress & Forward/Backward Controls
        LinearLayout playerCard = new LinearLayout(this);
        playerCard.setOrientation(LinearLayout.VERTICAL);
        playerCard.setBackground(createPillBg(COLOR_SOFT_CREAM, COLOR_GOLD, 14, 1));
        playerCard.setPadding(dp(12), dp(12), dp(12), dp(12));
        LinearLayout.LayoutParams plLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        plLp.bottomMargin = dp(12);
        playerCard.setLayoutParams(plLp);

        tvProgressInfo = new TextView(this);
        tvProgressInfo.setText(activeTrackTitle + "  •  00:00 / 00:00 (0%)");
        tvProgressInfo.setTextColor(Color.parseColor(COLOR_MAROON));
        tvProgressInfo.setTextSize(12f);
        tvProgressInfo.setTypeface(null, Typeface.BOLD);
        tvProgressInfo.setPadding(0, 0, 0, dp(6));
        playerCard.addView(tvProgressInfo);

        seekBarAudio = new SeekBar(this);
        seekBarAudio.setMax(1000);
        seekBarAudio.setProgress(0);
        seekBarAudio.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && mediaPlayer != null && mediaPlayer.getDuration() > 0) {
                    int targetMs = (int) ((progress / 1000.0f) * mediaPlayer.getDuration());
                    mediaPlayer.seekTo(targetMs);
                    updatePlaybackProgressUi();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                isUserSeeking = true;
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                isUserSeeking = false;
                if (mediaPlayer != null && mediaPlayer.getDuration() > 0) {
                    int targetMs = (int) ((seekBar.getProgress() / 1000.0f) * mediaPlayer.getDuration());
                    mediaPlayer.seekTo(targetMs);
                }
                updatePlaybackProgressUi();
            }
        });
        playerCard.addView(seekBarAudio);

        LinearLayout controlsRow = new LinearLayout(this);
        controlsRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams ctrlLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ctrlLp.topMargin = dp(8);
        controlsRow.setLayoutParams(ctrlLp);

        Button btnBack10 = new Button(this);
        btnBack10.setText("⏪ -10s");
        btnBack10.setTextColor(Color.WHITE);
        btnBack10.setTextSize(11f);
        btnBack10.setTypeface(null, Typeface.BOLD);
        btnBack10.setAllCaps(false);
        btnBack10.setMinHeight(dp(36));
        btnBack10.setMinimumHeight(dp(36));
        btnBack10.setBackground(createPillBg(COLOR_CHIP_INACTIVE, COLOR_CHIP_INACTIVE, 18, 1));
        LinearLayout.LayoutParams b10Lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        b10Lp.rightMargin = dp(6);
        btnBack10.setLayoutParams(b10Lp);
        btnBack10.setOnClickListener(v -> seekBy(-SEEK_STEP_MS));

        Button btnFwd10 = new Button(this);
        btnFwd10.setText("+10s ⏩");
        btnFwd10.setTextColor(Color.WHITE);
        btnFwd10.setTextSize(11f);
        btnFwd10.setTypeface(null, Typeface.BOLD);
        btnFwd10.setAllCaps(false);
        btnFwd10.setMinHeight(dp(36));
        btnFwd10.setMinimumHeight(dp(36));
        btnFwd10.setBackground(createPillBg(COLOR_CHIP_INACTIVE, COLOR_CHIP_INACTIVE, 18, 1));
        LinearLayout.LayoutParams f10Lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        f10Lp.rightMargin = dp(6);
        btnFwd10.setLayoutParams(f10Lp);
        btnFwd10.setOnClickListener(v -> seekBy(SEEK_STEP_MS));

        Button btnStop = new Button(this);
        btnStop.setText("Stop");
        btnStop.setTextColor(Color.WHITE);
        btnStop.setTextSize(11f);
        btnStop.setTypeface(null, Typeface.BOLD);
        btnStop.setAllCaps(false);
        btnStop.setMinHeight(dp(36));
        btnStop.setMinimumHeight(dp(36));
        btnStop.setBackground(createPillBg(COLOR_MAROON, COLOR_MAROON, 18, 1));
        LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        btnStop.setLayoutParams(stLp);
        btnStop.setOnClickListener(v -> {
            releaseMediaPlayer();
            seekBarAudio.setProgress(0);
            tvProgressInfo.setText(activeTrackTitle + "  •  00:00 / 00:00 (0%)");
            Toast.makeText(this, "Audio playback stopped", Toast.LENGTH_SHORT).show();
        });

        controlsRow.addView(btnBack10);
        controlsRow.addView(btnFwd10);
        controlsRow.addView(btnStop);
        playerCard.addView(controlsRow);

        root.addView(playerCard);

        LinearLayout eventRow = new LinearLayout(this);
        eventRow.setOrientation(LinearLayout.HORIZONTAL);
        eventButtons.clear();
        for (String ev : EVENTS) {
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
                refreshSongs();
            });
            eventButtons.put(ev, btn);
            eventRow.addView(btn);
        }
        root.addView(eventRow);

        Button btnAddSong = new Button(this);
        btnAddSong.setText("Add New Song To List");
        btnAddSong.setTextColor(Color.WHITE);
        btnAddSong.setTextSize(12f);
        btnAddSong.setTypeface(null, Typeface.BOLD);
        btnAddSong.setAllCaps(false);
        btnAddSong.setMinHeight(dp(42));
        btnAddSong.setMinimumHeight(dp(42));
        btnAddSong.setBackground(createPillBg(COLOR_MAROON, COLOR_MAROON, 20, 1));
        LinearLayout.LayoutParams addLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        addLp.topMargin = dp(12);
        btnAddSong.setLayoutParams(addLp);
        btnAddSong.setOnClickListener(v -> showAddSongDialog());
        root.addView(btnAddSong);

        songsContainer = new LinearLayout(this);
        songsContainer.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams listLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        listLp.topMargin = dp(12);
        songsContainer.setLayoutParams(listLp);
        root.addView(songsContainer);

        scrollView.addView(root);
        setContentView(scrollView);
    }

    private void refreshSongs() {
        for (Map.Entry<String, Button> entry : eventButtons.entrySet()) {
            boolean active = entry.getKey().equalsIgnoreCase(selectedEvent);
            entry.getValue().setBackground(createPillBg(
                    active ? COLOR_MAROON : COLOR_CHIP_INACTIVE,
                    active ? COLOR_MAROON : COLOR_CHIP_INACTIVE,
                    20, 1));
        }

        List<SongTrack> combined = new ArrayList<>();
        for (SongTrack t : customSongs) {
            if (t.eventName.equalsIgnoreCase(selectedEvent)) {
                combined.add(t);
            }
        }
        for (SongTrack t : defaultSongs) {
            if (t.eventName.equalsIgnoreCase(selectedEvent)) {
                combined.add(t);
            }
        }

        songsContainer.removeAllViews();
        for (final SongTrack track : combined) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(createPillBg(COLOR_CARD, COLOR_GOLD, 14, 1));
            card.setPadding(dp(14), dp(12), dp(14), dp(12));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dp(12);
            card.setLayoutParams(lp);

            TextView tvEv = new TextView(this);
            String sourceTag = !TextUtils.isEmpty(track.audioUriString) ? "PHONE STORAGE AUDIO" : "OFFLINE PLAYLIST";
            tvEv.setText(track.eventName.toUpperCase(Locale.ROOT) + "  •  " + sourceTag);
            tvEv.setTextColor(Color.parseColor(COLOR_GOLD));
            tvEv.setTextSize(11f);
            tvEv.setTypeface(null, Typeface.BOLD);
            card.addView(tvEv);

            TextView tvTitle = new TextView(this);
            tvTitle.setText(track.title);
            tvTitle.setTextColor(Color.parseColor(COLOR_MAROON));
            tvTitle.setTextSize(16f);
            tvTitle.setTypeface(null, Typeface.BOLD);
            tvTitle.setPadding(0, dp(3), 0, dp(3));
            card.addView(tvTitle);

            TextView tvMood = new TextView(this);
            tvMood.setText(track.artistOrMood);
            tvMood.setTextColor(Color.parseColor(COLOR_MUTED));
            tvMood.setTextSize(12f);
            card.addView(tvMood);

            LinearLayout btnRow = new LinearLayout(this);
            btnRow.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rowLp.topMargin = dp(8);
            btnRow.setLayoutParams(rowLp);

            Button btnPlay = new Button(this);
            btnPlay.setText("Play Track");
            btnPlay.setTextColor(Color.WHITE);
            btnPlay.setTextSize(12f);
            btnPlay.setTypeface(null, Typeface.BOLD);
            btnPlay.setAllCaps(false);
            btnPlay.setMinHeight(dp(36));
            btnPlay.setMinimumHeight(dp(36));
            btnPlay.setBackground(createPillBg(COLOR_MAROON, COLOR_MAROON, 18, 1));
            LinearLayout.LayoutParams playLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            btnPlay.setLayoutParams(playLp);
            btnPlay.setOnClickListener(v -> playTrack(track));
            btnRow.addView(btnPlay);

            if (track.isCustom) {
                Button btnDel = new Button(this);
                btnDel.setText("Remove");
                btnDel.setTextColor(Color.parseColor(COLOR_MAROON));
                btnDel.setTextSize(12f);
                btnDel.setTypeface(null, Typeface.BOLD);
                btnDel.setAllCaps(false);
                btnDel.setMinHeight(dp(36));
                btnDel.setMinimumHeight(dp(36));
                btnDel.setBackground(createPillBg(COLOR_SOFT_CREAM, COLOR_MAROON, 18, 1));
                LinearLayout.LayoutParams delLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                delLp.leftMargin = dp(8);
                btnDel.setLayoutParams(delLp);
                btnDel.setOnClickListener(v -> {
                    customSongs.remove(track);
                    saveCustomSongs();
                    refreshSongs();
                    Toast.makeText(this, "Removed " + track.title, Toast.LENGTH_SHORT).show();
                });
                btnRow.addView(btnDel);
            }

            card.addView(btnRow);
            songsContainer.addView(card);
        }
    }

    private void playTrack(SongTrack track) {
        releaseMediaPlayer();
        activeTrackTitle = track.title;
        seekBarAudio.setProgress(0);
        tvProgressInfo.setText(activeTrackTitle + "  •  00:00 / 00:00 (0%)");

        // 1. Try custom phone storage audio URI first
        if (!TextUtils.isEmpty(track.audioUriString)) {
            try {
                Uri uri = Uri.parse(track.audioUriString);
                MediaPlayer mp = new MediaPlayer();
                mp.setDataSource(this, uri);
                mp.prepare();
                mp.start();
                attachCompletionListener(mp);
                mediaPlayer = mp;
                updatePlaybackProgressUi();
                return;
            } catch (Exception e) {
                Toast.makeText(this, "Could not play storage file; checking local raw...", Toast.LENGTH_SHORT).show();
            }
        }

        // 2. Try res/raw resource
        int rawId = 0;
        if (track.rawResName != null && !track.rawResName.trim().isEmpty()) {
            rawId = getResources().getIdentifier(track.rawResName.trim(), "raw", getPackageName());
        }

        if (rawId != 0) {
            try {
                mediaPlayer = MediaPlayer.create(this, rawId);
                if (mediaPlayer != null) {
                    mediaPlayer.start();
                    attachCompletionListener(mediaPlayer);
                    updatePlaybackProgressUi();
                    return;
                }
            } catch (Exception ignored) {
            }
        }

        Toast.makeText(this,
                "No audio file linked for " + track.title + ". Add audio from phone storage or res/raw.",
                Toast.LENGTH_LONG).show();
    }

    private void attachCompletionListener(MediaPlayer mp) {
        mp.setOnCompletionListener(finishedMp -> {
            seekBarAudio.setProgress(1000);
            tvProgressInfo.setText(activeTrackTitle + "  •  100%");
        });
    }

    private void seekBy(int deltaMs) {
        if (mediaPlayer == null || mediaPlayer.getDuration() <= 0) {
            Toast.makeText(this, "Play a song first to seek forward or backward", Toast.LENGTH_SHORT).show();
            return;
        }
        int current = mediaPlayer.getCurrentPosition();
        int duration = mediaPlayer.getDuration();
        int target = Math.max(0, Math.min(duration, current + deltaMs));
        mediaPlayer.seekTo(target);
        updatePlaybackProgressUi();
    }

    private void updatePlaybackProgressUi() {
        if (mediaPlayer == null) return;
        try {
            int duration = mediaPlayer.getDuration();
            int pos = mediaPlayer.getCurrentPosition();
            if (duration > 0) {
                int pct = (int) Math.max(0, Math.min(100, (pos * 100L) / duration));
                if (!isUserSeeking) {
                    int barPos = (int) Math.max(0, Math.min(1000, (pos * 1000L) / duration));
                    seekBarAudio.setProgress(barPos);
                }
                tvProgressInfo.setText(activeTrackTitle + "  •  " + formatMs(pos) + " / " + formatMs(duration) + " (" + pct + "%)");
            }
        } catch (Exception ignored) {
        }
    }

    private String formatMs(int ms) {
        int totalSec = Math.max(0, ms / 1000);
        int min = totalSec / 60;
        int sec = totalSec % 60;
        return String.format(Locale.getDefault(), "%02d:%02d", min, sec);
    }

    private void releaseMediaPlayer() {
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
                mediaPlayer.release();
            } catch (Exception ignored) {
            }
            mediaPlayer = null;
        }
    }

    private void showAddSongDialog() {
        pendingPickedUri = "";
        pendingPickedFileName = "";
        pendingChosenEvent = new String[]{selectedEvent};

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(12), dp(20), dp(4));

        final TextView tvEventLabel = new TextView(this);
        tvEventLabel.setText("Playlist Event: " + pendingChosenEvent[0]);
        tvEventLabel.setTextColor(Color.parseColor(COLOR_MAROON));
        tvEventLabel.setTypeface(null, Typeface.BOLD);
        tvEventLabel.setPadding(0, 0, 0, dp(8));
        form.addView(tvEventLabel);

        pendingTitleInput = new EditText(this);
        pendingTitleInput.setHint("Song Title (Required)");
        form.addView(pendingTitleInput);

        pendingMoodInput = new EditText(this);
        pendingMoodInput.setHint("Artist / Mood Note (Optional)");
        form.addView(pendingMoodInput);

        Button btnPickAudio = new Button(this);
        btnPickAudio.setText("Pick Audio From Phone Storage");
        btnPickAudio.setTextColor(Color.WHITE);
        btnPickAudio.setTextSize(12f);
        btnPickAudio.setAllCaps(false);
        btnPickAudio.setBackground(createPillBg(COLOR_MAROON, COLOR_MAROON, 16, 1));
        LinearLayout.LayoutParams pickLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pickLp.topMargin = dp(8);
        btnPickAudio.setLayoutParams(pickLp);
        btnPickAudio.setOnClickListener(v ->
                audioPickerLauncher.launch(new String[]{"audio/*"}));
        form.addView(btnPickAudio);

        pendingFileLabel = new TextView(this);
        pendingFileLabel.setText("No storage audio file selected yet");
        pendingFileLabel.setTextColor(Color.parseColor(COLOR_MUTED));
        pendingFileLabel.setTextSize(12f);
        pendingFileLabel.setPadding(0, dp(6), 0, 0);
        form.addView(pendingFileLabel);

        new AlertDialog.Builder(this)
                .setTitle("Add New Song To List")
                .setView(form)
                .setNeutralButton("Change Event", (dialog, which) ->
                        new AlertDialog.Builder(this)
                                .setTitle("Select Playlist Event")
                                .setItems(EVENTS, (evDialog, idx) -> {
                                    pendingChosenEvent[0] = EVENTS[idx];
                                    selectedEvent = EVENTS[idx];
                                    refreshSongs();
                                    Toast.makeText(this, "Event set to: " + pendingChosenEvent[0], Toast.LENGTH_SHORT).show();
                                })
                                .show())
                .setPositiveButton("Add Song", (dialog, which) -> {
                    String title = pendingTitleInput != null ? pendingTitleInput.getText().toString().trim() : "";
                    String mood = pendingMoodInput != null ? pendingMoodInput.getText().toString().trim() : "";
                    if (TextUtils.isEmpty(title)) {
                        Toast.makeText(this, "Please enter a song title.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (TextUtils.isEmpty(mood)) {
                        mood = !TextUtils.isEmpty(pendingPickedFileName)
                                ? "Phone storage track • " + pendingPickedFileName
                                : "Custom playlist track for " + pendingChosenEvent[0];
                    }

                    customSongs.add(0, new SongTrack(
                            "song_" + System.currentTimeMillis(),
                            pendingChosenEvent[0],
                            title,
                            mood,
                            "",
                            pendingPickedUri,
                            true));
                    saveCustomSongs();
                    selectedEvent = pendingChosenEvent[0];
                    refreshSongs();
                    Toast.makeText(this, "Added new song to " + pendingChosenEvent[0] + ": " + title, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private String resolveDisplayName(Uri uri) {
        Cursor cursor = null;
        try {
            cursor = getContentResolver().query(uri, null, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (idx >= 0) {
                    String name = cursor.getString(idx);
                    if (!TextUtils.isEmpty(name)) return name;
                }
            }
        } catch (Exception ignored) {
        } finally {
            if (cursor != null) cursor.close();
        }
        String last = uri.getLastPathSegment();
        return !TextUtils.isEmpty(last) ? last : "audio_track";
    }

    private void loadCustomSongs() {
        customSongs.clear();
        try {
            SharedPreferences prefs = getSharedPreferences(PREFS_AUDIO, MODE_PRIVATE);
            String raw = prefs.getString(KEY_CUSTOM_SONGS_JSON, "[]");
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.optJSONObject(i);
                if (obj != null) {
                    customSongs.add(new SongTrack(
                            obj.optString("id", "s_" + i),
                            obj.optString("event", "Dholki"),
                            obj.optString("title", ""),
                            obj.optString("mood", ""),
                            obj.optString("rawRes", ""),
                            obj.optString("audioUri", ""),
                            true));
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void saveCustomSongs() {
        try {
            JSONArray arr = new JSONArray();
            for (SongTrack t : customSongs) {
                JSONObject obj = new JSONObject();
                obj.put("id", t.id);
                obj.put("event", t.eventName);
                obj.put("title", t.title);
                obj.put("mood", t.artistOrMood);
                obj.put("rawRes", t.rawResName);
                obj.put("audioUri", t.audioUriString);
                arr.put(obj);
            }
            getSharedPreferences(PREFS_AUDIO, MODE_PRIVATE)
                    .edit()
                    .putString(KEY_CUSTOM_SONGS_JSON, arr.toString())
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