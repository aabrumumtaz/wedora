package com.example.wedora;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class AiConciergeActivity extends AppCompatActivity {

    private static final String PREFS_OFFLINE_NOTES = "wedora_offline_ai_notes";
    private static final String KEY_NOTES_JSON = "saved_notes_json";

    private TextInputEditText etAiQuestion;
    private MaterialButton btnAskAi, btnSaveAiNote, btnPromptMehndi, btnPromptBaraat, btnPromptWalima, btnPromptInvite;
    private TextView tvResponseTopic, tvAiResponseText;
    private RecyclerView rvSavedAiNotes;
    private ImageButton btnBackAi;

    private String currentTopic = "ROYAL CONCIERGE RECOMMENDATION";
    private String currentAdvice = "Select a prompt above or ask Wedora AI anything about bridal dresses, makeup artist, photographer, or Pakistani rasams (works 100% offline).";

    private AiNoteAdapter adapter;
    private final List<AiAdviceNote> noteList = new ArrayList<>();
    private CollectionReference notesRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_concierge);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            notesRef = FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(user.getUid())
                    .collection("ai_notes");
        }

        etAiQuestion = findViewById(R.id.etAiQuestion);
        btnAskAi = findViewById(R.id.btnAskAi);
        btnSaveAiNote = findViewById(R.id.btnSaveAiNote);
        btnPromptMehndi = findViewById(R.id.btnPromptMehndi);
        btnPromptBaraat = findViewById(R.id.btnPromptBaraat);
        btnPromptWalima = findViewById(R.id.btnPromptWalima);
        btnPromptInvite = findViewById(R.id.btnPromptInvite);
        tvResponseTopic = findViewById(R.id.tvResponseTopic);
        tvAiResponseText = findViewById(R.id.tvAiResponseText);
        rvSavedAiNotes = findViewById(R.id.rvSavedAiNotes);
        btnBackAi = findViewById(R.id.btnBackAi);

        rvSavedAiNotes.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AiNoteAdapter(noteList, this::deleteNote);
        rvSavedAiNotes.setAdapter(adapter);

        loadOfflineNotesFromPrefs();

        btnBackAi.setOnClickListener(v -> finish());

        btnPromptMehndi.setOnClickListener(v -> applyAdvice(
                "MEHNDI PALETTE & STYLING",
                OfflineWedoraAiEngine.generateRoyalAdvice("Mehndi", "Emerald, Marigold & Antique Gold", "")
        ));

        btnPromptBaraat.setOnClickListener(v -> applyAdvice(
                "BARAAT & NIKKAH RASAMS",
                OfflineWedoraAiEngine.generateRoyalAdvice("Barat", "Deep Burgundy, Crimson & Zardozi Gold", "")
        ));

        btnPromptWalima.setOnClickListener(v -> applyAdvice(
                "WALIMA EDITORIAL THEME",
                OfflineWedoraAiEngine.generateRoyalAdvice("Walima", "Champagne Ivory & Dusty Rose", "")
        ));

        btnPromptInvite.setOnClickListener(v -> applyAdvice(
                "ROYAL INVITATION WORDING",
                "\"With the blessings of Almighty Allah, [Bride/Groom Family] warmly invite you to grace the auspicious wedding celebrations of [Name 1] & [Name 2]. Your presence and prayers will complete our joy.\""
        ));

        btnAskAi.setOnClickListener(v -> {
            String query = etAiQuestion.getText() != null ? etAiQuestion.getText().toString().trim() : "";
            if (TextUtils.isEmpty(query)) {
                etAiQuestion.setError("Apna sawal ya topic likhein");
                return;
            }
            generateCustomOfflineAdvice(query);
        });

        btnSaveAiNote.setOnClickListener(v -> saveCurrentAdviceOfflineAndSync());

        setupCopyAndShareControls();

        listenToSavedNotes();
    }

    private void applyAdvice(String topic, String advice) {
        currentTopic = topic;
        currentAdvice = advice;
        tvResponseTopic.setText(currentTopic);
        tvAiResponseText.setText(currentAdvice);
    }

    private void setupCopyAndShareControls() {
        View xmlCopyBtn = null;
        View xmlShareBtn = null;
        try {
            int copyId = getResources().getIdentifier("btnCopyAiAdvice", "id", getPackageName());
            int shareId = getResources().getIdentifier("btnShareAiAdvice", "id", getPackageName());
            if (copyId != 0) xmlCopyBtn = findViewById(copyId);
            if (shareId != 0) xmlShareBtn = findViewById(shareId);
        } catch (Exception ignored) {
        }

        if (xmlCopyBtn != null && xmlShareBtn != null) {
            xmlCopyBtn.setOnClickListener(v -> copyCurrentAdviceToClipboard());
            xmlShareBtn.setOnClickListener(v -> shareCurrentAdviceText());
            return;
        }

        // Agar XML mein buttons add nahi kiye gaye to btnSaveAiNote ke neeche safe row attach kar dega
        if (btnSaveAiNote != null && btnSaveAiNote.getParent() instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup) btnSaveAiNote.getParent();
            if (parent.findViewWithTag("wedora_copy_share_row") != null) return;

            LinearLayout row = new LinearLayout(this);
            row.setTag("wedora_copy_share_row");
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.END);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rowLp.topMargin = dp(8);
            row.setLayoutParams(rowLp);

            MaterialButton copyBtn = new MaterialButton(this);
            copyBtn.setText("Copy");
            copyBtn.setAllCaps(false);
            copyBtn.setTextColor(Color.parseColor("#5A1220"));
            copyBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FAF6F0")));
            copyBtn.setStrokeColor(ColorStateList.valueOf(Color.parseColor("#C6973F")));
            copyBtn.setStrokeWidth(dp(1));
            LinearLayout.LayoutParams copyLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            copyLp.rightMargin = dp(8);
            copyBtn.setLayoutParams(copyLp);
            copyBtn.setOnClickListener(v -> copyCurrentAdviceToClipboard());

            MaterialButton shareBtn = new MaterialButton(this);
            shareBtn.setText("Share");
            shareBtn.setAllCaps(false);
            shareBtn.setTextColor(Color.parseColor("#FAF6F0"));
            shareBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#5A1220")));
            shareBtn.setOnClickListener(v -> shareCurrentAdviceText());

            row.addView(copyBtn);
            row.addView(shareBtn);

            int idx = parent.indexOfChild(btnSaveAiNote);
            parent.addView(row, idx >= 0 ? idx + 1 : parent.getChildCount());
        }
    }

    private void copyCurrentAdviceToClipboard() {
        String text = buildAdviceShareText();
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText("Wedora AI Advice", text));
            Toast.makeText(this, "Advice copied!", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareCurrentAdviceText() {
        String text = buildAdviceShareText();
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, currentTopic);
        intent.putExtra(Intent.EXTRA_TEXT, text);
        try {
            startActivity(Intent.createChooser(intent, "Share via"));
        } catch (Exception e) {
            Toast.makeText(this, "No sharing app found", Toast.LENGTH_SHORT).show();
        }
    }

    private String buildAdviceShareText() {
        String topic = (tvResponseTopic != null && tvResponseTopic.getText() != null && tvResponseTopic.getText().length() > 0)
                ? tvResponseTopic.getText().toString().trim()
                : currentTopic;
        String advice = (tvAiResponseText != null && tvAiResponseText.getText() != null && tvAiResponseText.getText().length() > 0)
                ? tvAiResponseText.getText().toString().trim()
                : currentAdvice;
        return topic + "\n\n" + advice;
    }

    private int dp(int val) {
        return Math.round(val * getResources().getDisplayMetrics().density);
    }

    private void generateCustomOfflineAdvice(String query) {
        String cleanQuery = query.trim();
        String lower = cleanQuery.toLowerCase(Locale.ROOT);
        String topic = "WEDORA AI: " + cleanQuery.toUpperCase(Locale.ROOT);
        String advice;

        if (lower.contains("plate") || lower.contains("thaal") || lower.contains("tray") || lower.contains("rangoli")) {
            advice = "MEHNDI PLATE / THAAL DESIGN GUIDE\n\n"
                    + "• Base Choice: Use a round brass, cane, or clear acrylic plate/thaal so the design stands out cleanly.\n"
                    + "• Floral Border: Arrange fresh marigold (gainda), motiya/jasmine, or baby's breath around the outer rim.\n"
                    + "• Neat Placement: Place the henna bowl/cones neatly on one side, add small tea-light diyas or gold accents, and leave clean space in the middle for crisp photos.\n"
                    + "• Styling Tip: Match flower tones with the bride's outfit so the plate looks cohesive and uncluttered.";
        } else if (lower.contains("mehndi") && (lower.contains("function") || lower.contains("event") || lower.contains("decor") || lower.contains("design") || lower.contains("setup") || lower.contains("rasam") || lower.contains("ubtan"))) {
            advice = "MEHNDI FUNCTION DESIGN GUIDE\n\n"
                    + "• Theme & Colours: Marigold yellow, emerald/parrot green, and warm gold or hot-pink accents.\n"
                    + "• Stage & Focal Area: Set up a decorated jhoola (swing) or floral backdrop with warm fairy lights and cushions.\n"
                    + "• Event Flow: Keep the music/dance/dholki spot separate from food and seating so guests have room to move.\n"
                    + "• Food & Vibe: Add chaat/gol-gappay, warm snacks, chai, and an energetic festive playlist.";
        } else if (lower.contains("dholki")) {
            advice = "DHOLKI FUNCTION DESIGN GUIDE\n\n"
                    + "• Seating Setup: Use floor cushions, bolsters, and low brass or wooden tea tables for an intimate family gathering.\n"
                    + "• Decor: Add marigold strings, warm fairy lights, and colourful dupattas for a cozy look.\n"
                    + "• Program & Food: Plan dholak, traditional songs, family games, and tea/snacks like samosay, pakoray, and gulab jamun.";
        } else if (lower.contains("barat")) {
            advice = "BARAAT FUNCTION DESIGN GUIDE\n\n"
                    + "• Theme & Mood: Classic crimson, maroon, burgundy, or champagne gold with formal lighting.\n"
                    + "• Entrance & Stage: Create a neat welcome walkway/arch and a well-lit stage with balanced seating.\n"
                    + "• Schedule Flow: Keep welcome, Nikkah/stage moments, photos, and dinner timing well-paced for guests.";
        } else if (lower.contains("walima")) {
            advice = "WALIMA FUNCTION DESIGN GUIDE\n\n"
                    + "• Theme & Mood: Soft ivory, champagne, dusty rose, or sage with warm, refined lighting.\n"
                    + "• Table & Stage Look: Keep floral arrangements clean, balanced, and elegant without heavy visual clutter.\n"
                    + "• Vibe & Menu: Pair calm reception music with a well-organized dinner and dessert spread.";
        } else if (lower.contains("dress") || lower.contains("lehenga") || lower.contains("lehnga") || lower.contains("sharara") || lower.contains("gharara") || lower.contains("makeup") || lower.contains("hair") || lower.contains("palette") || lower.contains("color") || lower.contains("colour") || lower.contains("bridal")) {
            advice = "OUTFIT, MAKEUP & PALETTE GUIDE FOR \"" + cleanQuery + "\"\n\n"
                    + "• Colour Balance: Choose 1 main shade, 1 supporting tone, and 1 metallic accent (gold, antique brass, or silver).\n"
                    + "• Fabric & Comfort: Pick breathable, easy-to-carry fabrics suited to the event timings and venue.\n"
                    + "• Makeup & Hair: Keep base smooth for both natural and flash photography, and coordinate hair/dupatta styling early.";
        } else if (lower.contains("photo") || lower.contains("video") || lower.contains("camera") || lower.contains("reel") || lower.contains("album")) {
            advice = "PHOTOGRAPHY & COVERAGE GUIDE FOR \"" + cleanQuery + "\"\n\n"
                    + "• Key Shots: Cover detail shots, family moments, ceremony highlights, and candid couple portraits.\n"
                    + "• Lighting Check: Ensure stage and walkway lighting is bright and even so faces look clear in photos and video.\n"
                    + "• Shot List: Share a short list of must-have family and ritual shots with the team ahead of time.";
        } else if (lower.contains("budget") || lower.contains("cost") || lower.contains("price") || lower.contains("vendor") || lower.contains("venue") || lower.contains("checklist")) {
            advice = "PLANNING & BUDGET GUIDE FOR \"" + cleanQuery + "\"\n\n"
                    + "• Priorities First: Book key venue and core vendor slots early before spending on smaller extras.\n"
                    + "• Buffer: Keep a 10–15% contingency buffer for unexpected guest count or decor adjustments.\n"
                    + "• Organize: Track items in Budget & Spend, Bridal Checklist, and Venues & Vendors.";
        } else {
            advice = "CUSTOM GUIDE FOR \"" + cleanQuery + "\"\n\n"
                    + "• Concept: Decide the exact look and mood (festive, traditional, modern, or minimal) for \"" + cleanQuery + "\".\n"
                    + "• Key Elements: List the main items, colours, and props you need so the setup stays clean and purposeful.\n"
                    + "• Steps: Prepare materials early, test the arrangement/layout beforehand, and keep timings clear on event day.";
        }

        applyAdvice(topic, advice);
    }

    private void saveCurrentAdviceOfflineAndSync() {
        String id = UUID.randomUUID().toString();
        AiAdviceNote note = new AiAdviceNote(id, currentTopic, currentAdvice, System.currentTimeMillis());

        noteList.add(0, note);
        adapter.notifyDataSetChanged();
        persistOfflineNotesToPrefs();
        Toast.makeText(this, "Advice saved offline!", Toast.LENGTH_SHORT).show();

        if (notesRef != null) {
            notesRef.document(id).set(note);
        }
    }

    private void persistOfflineNotesToPrefs() {
        try {
            JSONArray arr = new JSONArray();
            for (AiAdviceNote n : noteList) {
                if (n == null) continue;
                JSONObject obj = new JSONObject();

                String idVal = extractFieldOrGetter(
                        n,
                        new String[]{"getNoteId", "getId"},
                        new String[]{"noteId", "id"},
                        UUID.randomUUID().toString()
                );
                String topicVal = extractFieldOrGetter(
                        n,
                        new String[]{"getTopic", "getTitle", "getCategory"},
                        new String[]{"topic", "title", "category"},
                        "ROYAL ADVICE"
                );
                String adviceVal = extractFieldOrGetter(
                        n,
                        new String[]{"getAdvice", "getContent", "getBody", "getDescription", "getText"},
                        new String[]{"advice", "content", "body", "description", "text"},
                        n.toString()
                );
                long createdVal = System.currentTimeMillis();
                try {
                    createdVal = n.getCreatedAt();
                } catch (Exception ignored) {
                }

                obj.put("noteId", idVal);
                obj.put("topic", topicVal);
                obj.put("advice", adviceVal);
                obj.put("createdAt", createdVal);
                arr.put(obj);
            }
            SharedPreferences prefs = getSharedPreferences(PREFS_OFFLINE_NOTES, MODE_PRIVATE);
            prefs.edit().putString(KEY_NOTES_JSON, arr.toString()).apply();
        } catch (Exception ignored) {
        }
    }

    private String extractFieldOrGetter(Object target, String[] methodNames, String[] fieldNames, String fallback) {
        if (target == null) return fallback;
        for (String mName : methodNames) {
            try {
                Object res = target.getClass().getMethod(mName).invoke(target);
                if (res != null && !res.toString().trim().isEmpty()) {
                    return res.toString();
                }
            } catch (Exception ignored) {
            }
        }
        for (String fName : fieldNames) {
            try {
                Field field = target.getClass().getDeclaredField(fName);
                field.setAccessible(true);
                Object res = field.get(target);
                if (res != null && !res.toString().trim().isEmpty()) {
                    return res.toString();
                }
            } catch (Exception ignored) {
            }
        }
        return fallback;
    }

    private void loadOfflineNotesFromPrefs() {
        try {
            SharedPreferences prefs = getSharedPreferences(PREFS_OFFLINE_NOTES, MODE_PRIVATE);
            String raw = prefs.getString(KEY_NOTES_JSON, "[]");
            JSONArray arr = new JSONArray(raw);
            noteList.clear();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                AiAdviceNote note = new AiAdviceNote(
                        obj.optString("noteId"),
                        obj.optString("topic"),
                        obj.optString("advice"),
                        obj.optLong("createdAt", System.currentTimeMillis())
                );
                noteList.add(note);
            }
            adapter.notifyDataSetChanged();
        } catch (Exception ignored) {
        }
    }

    private void listenToSavedNotes() {
        if (notesRef == null) return;
        notesRef.orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null || value.isEmpty()) return;
                    noteList.clear();
                    for (DocumentSnapshot doc : value.getDocuments()) {
                        AiAdviceNote note = doc.toObject(AiAdviceNote.class);
                        if (note != null) {
                            note.setNoteId(doc.getId());
                            noteList.add(note);
                        }
                    }
                    persistOfflineNotesToPrefs();
                    adapter.notifyDataSetChanged();
                });
    }

    private void deleteNote(AiAdviceNote note) {
        if (note.getNoteId() == null) return;
        noteList.remove(note);
        adapter.notifyDataSetChanged();
        persistOfflineNotesToPrefs();
        Toast.makeText(this, "Note deleted", Toast.LENGTH_SHORT).show();

        if (notesRef != null) {
            notesRef.document(note.getNoteId()).delete();
        }
    }
}