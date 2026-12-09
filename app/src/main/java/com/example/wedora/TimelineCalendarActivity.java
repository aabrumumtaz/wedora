package com.example.wedora;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class TimelineCalendarActivity extends AppCompatActivity {

    private static final String PREFS_OFFLINE_TIMELINE = "wedora_offline_timeline_v2";
    private static final String KEY_TIMELINE_ENTRIES = "timeline_entries_v2_json";
    private static final String KEY_DATE_EVENT_MAP = "date_event_assignments_json";

    private static final String COLOR_BG = "#FAF6F0";
    private static final String COLOR_CARD = "#FFFFFF";
    private static final String COLOR_SOFT_CREAM = "#F7EFE2";
    private static final String COLOR_MAROON = "#5A1220";
    private static final String COLOR_GOLD = "#C6973F";
    private static final String COLOR_TEXT = "#2B2123";
    private static final String COLOR_MUTED = "#6E5C5F";

    private CalendarView calendarWedding;
    private MaterialButton btnFilterSelectedDate, btnFilterAllDates, btnAddReminder;
    private ImageButton btnBackCalendar;
    private TextView tvSelectedDateLabel, tvRemindersBanner, tvCalendarScheduleList;

    // Interactive Dress-On-Date Calendar Grid
    private TextView tvDressMonthTitle;
    private LinearLayout dressGridContainer;
    private Calendar displayedMonthCal;

    private DocumentReference userRef;
    private String selectedDateStr;
    private boolean showAllDates = true;

    private final List<String> allScheduleEntries = new ArrayList<>();
    private final List<String> selectedDateEntries = new ArrayList<>();
    private final Map<String, String> dateToEventMap = new LinkedHashMap<>();

    private final String[] availableEvents = {"Dholki", "Mehndi", "Barat", "Walima"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_timeline_calendar);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            userRef = FirebaseFirestore.getInstance().collection("users").document(user.getUid());
        }

        btnBackCalendar = findViewById(R.id.btnBackCalendar);
        calendarWedding = findViewById(R.id.calendarWedding);
        btnFilterSelectedDate = findViewById(R.id.btnFilterSelectedDate);
        btnFilterAllDates = findViewById(R.id.btnFilterAllDates);
        btnAddReminder = findViewById(R.id.btnAddReminder);
        tvSelectedDateLabel = findViewById(R.id.tvSelectedDateLabel);
        tvRemindersBanner = findViewById(R.id.tvRemindersBanner);
        tvCalendarScheduleList = findViewById(R.id.tvCalendarScheduleList);

        if (btnAddReminder != null && btnAddReminder.getParent() instanceof ViewGroup) {
            ViewGroup parentGroup = (ViewGroup) btnAddReminder.getParent();
            MaterialButton btnAiAutoPlan = new MaterialButton(this);
            btnAiAutoPlan.setText("AI Auto Plan");
            btnAiAutoPlan.setTextSize(12f);
            btnAiAutoPlan.setAllCaps(false);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            params.topMargin = dp(8);
            btnAiAutoPlan.setLayoutParams(params);
            btnAiAutoPlan.setOnClickListener(v -> showSelectEventsForAiAutoPlanDialog());
            parentGroup.addView(btnAiAutoPlan);
        }

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        selectedDateStr = sdf.format(Calendar.getInstance().getTime());
        displayedMonthCal = Calendar.getInstance();
        displayedMonthCal.set(Calendar.DAY_OF_MONTH, 1);
        tvSelectedDateLabel.setText("Date: All Schedule");

        attachDressCalendarGridAboveCalendarView();

        btnBackCalendar.setOnClickListener(v -> finish());

        calendarWedding.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            selectedDateStr = String.format(Locale.getDefault(), "%02d/%02d/%04d", dayOfMonth, month + 1, year);
            displayedMonthCal.set(Calendar.YEAR, year);
            displayedMonthCal.set(Calendar.MONTH, month);
            displayedMonthCal.set(Calendar.DAY_OF_MONTH, 1);
            showAllDates = false;
            tvSelectedDateLabel.setText("Selected Date: " + selectedDateStr);
            rebuildSelectedDateEntriesAndRender();
            renderDressCalendarGrid();
        });

        btnFilterSelectedDate.setOnClickListener(v -> {
            showAllDates = false;
            tvSelectedDateLabel.setText("Selected Date: " + selectedDateStr);
            rebuildSelectedDateEntriesAndRender();
            renderDressCalendarGrid();
        });

        btnFilterAllDates.setOnClickListener(v -> {
            showAllDates = true;
            tvSelectedDateLabel.setText("Date: All Schedule");
            rebuildSelectedDateEntriesAndRender();
            renderDressCalendarGrid();
        });

        btnAddReminder.setOnClickListener(v -> showAddReminderDialog());

        loadDateEventAssignments();
        loadScheduleDataOfflineFirst();
        syncScheduleFromFirestoreIfAvailable();
        renderDressCalendarGrid();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDateEventAssignments();
        rebuildSelectedDateEntriesAndRender();
        renderDressCalendarGrid();
    }

    private void attachDressCalendarGridAboveCalendarView() {
        if (calendarWedding == null || !(calendarWedding.getParent() instanceof ViewGroup)) {
            return;
        }
        ViewGroup parent = (ViewGroup) calendarWedding.getParent();
        int idx = parent.indexOfChild(calendarWedding);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(createPillBg(COLOR_CARD, COLOR_GOLD, 16, 1));
        card.setPadding(dp(12), dp(12), dp(12), dp(12));
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.bottomMargin = dp(12);
        card.setLayoutParams(cardLp);

        LinearLayout headerRow = new LinearLayout(this);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        Button btnPrevMonth = new Button(this);
        btnPrevMonth.setText("<");
        btnPrevMonth.setTextColor(Color.parseColor(COLOR_MAROON));
        btnPrevMonth.setTextSize(15f);
        btnPrevMonth.setTypeface(null, Typeface.BOLD);
        btnPrevMonth.setAllCaps(false);
        btnPrevMonth.setBackgroundColor(Color.TRANSPARENT);
        btnPrevMonth.setMinWidth(dp(40));
        btnPrevMonth.setMinimumWidth(dp(40));
        btnPrevMonth.setOnClickListener(v -> {
            displayedMonthCal.add(Calendar.MONTH, -1);
            renderDressCalendarGrid();
        });

        tvDressMonthTitle = new TextView(this);
        tvDressMonthTitle.setTextColor(Color.parseColor(COLOR_MAROON));
        tvDressMonthTitle.setTextSize(15f);
        tvDressMonthTitle.setTypeface(null, Typeface.BOLD);
        tvDressMonthTitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tvDressMonthTitle.setLayoutParams(titleLp);

        Button btnNextMonth = new Button(this);
        btnNextMonth.setText(">");
        btnNextMonth.setTextColor(Color.parseColor(COLOR_MAROON));
        btnNextMonth.setTextSize(15f);
        btnNextMonth.setTypeface(null, Typeface.BOLD);
        btnNextMonth.setAllCaps(false);
        btnNextMonth.setBackgroundColor(Color.TRANSPARENT);
        btnNextMonth.setMinWidth(dp(40));
        btnNextMonth.setMinimumWidth(dp(40));
        btnNextMonth.setOnClickListener(v -> {
            displayedMonthCal.add(Calendar.MONTH, 1);
            renderDressCalendarGrid();
        });

        headerRow.addView(btnPrevMonth);
        headerRow.addView(tvDressMonthTitle);
        headerRow.addView(btnNextMonth);
        card.addView(headerRow);

        TextView tvHint = new TextView(this);
        tvHint.setText("Tap any date to set Dholki, Mehndi, Barat or Walima & view its dress");
        tvHint.setTextColor(Color.parseColor(COLOR_MUTED));
        tvHint.setTextSize(11f);
        tvHint.setGravity(Gravity.CENTER);
        tvHint.setPadding(0, 0, 0, dp(8));
        card.addView(tvHint);

        String[] dayHeaders = {"S", "M", "T", "W", "T", "F", "S"};
        LinearLayout daysHeaderRow = new LinearLayout(this);
        daysHeaderRow.setOrientation(LinearLayout.HORIZONTAL);
        daysHeaderRow.setPadding(0, 0, 0, dp(6));
        for (String d : dayHeaders) {
            TextView tvDay = new TextView(this);
            tvDay.setText(d);
            tvDay.setTextColor(Color.parseColor(COLOR_MUTED));
            tvDay.setTextSize(12f);
            tvDay.setTypeface(null, Typeface.BOLD);
            tvDay.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            tvDay.setLayoutParams(dLp);
            daysHeaderRow.addView(tvDay);
        }
        card.addView(daysHeaderRow);

        dressGridContainer = new LinearLayout(this);
        dressGridContainer.setOrientation(LinearLayout.VERTICAL);
        card.addView(dressGridContainer);

        parent.addView(card, Math.max(0, idx));
        calendarWedding.setVisibility(View.GONE);
    }

    private void renderDressCalendarGrid() {
        if (dressGridContainer == null || displayedMonthCal == null) return;
        dressGridContainer.removeAllViews();

        SimpleDateFormat monthFmt = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        tvDressMonthTitle.setText(monthFmt.format(displayedMonthCal.getTime()));

        Calendar monthStart = (Calendar) displayedMonthCal.clone();
        monthStart.set(Calendar.DAY_OF_MONTH, 1);

        int firstDayOfWeek = monthStart.get(Calendar.DAY_OF_WEEK); // 1=Sun .. 7=Sat
        int leadingBlanks = firstDayOfWeek - Calendar.SUNDAY;
        int daysInMonth = monthStart.getActualMaximum(Calendar.DAY_OF_MONTH);

        int year = monthStart.get(Calendar.YEAR);
        int month = monthStart.get(Calendar.MONTH);

        int dayCounter = 1;
        for (int row = 0; row < 6; row++) {
            if (dayCounter > daysInMonth) break;

            LinearLayout weekRow = new LinearLayout(this);
            weekRow.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rowLp.bottomMargin = dp(4);
            weekRow.setLayoutParams(rowLp);

            for (int col = 0; col < 7; col++) {
                if (row == 0 && col < leadingBlanks || dayCounter > daysInMonth) {
                    View emptyCell = new View(this);
                    LinearLayout.LayoutParams emptyLp = new LinearLayout.LayoutParams(
                            0, dp(68), 1f);
                    emptyLp.rightMargin = dp(2);
                    emptyCell.setLayoutParams(emptyLp);
                    weekRow.addView(emptyCell);
                } else {
                    final int currentDay = dayCounter++;
                    final String dateStr = String.format(Locale.getDefault(), "%02d/%02d/%04d",
                            currentDay, month + 1, year);
                    String assignedEvent = findEventForDate(dateStr);
                    boolean isSelected = dateStr.equals(selectedDateStr);

                    LinearLayout cell = new LinearLayout(this);
                    cell.setOrientation(LinearLayout.VERTICAL);
                    cell.setGravity(Gravity.CENTER_HORIZONTAL);
                    cell.setPadding(dp(2), dp(3), dp(2), dp(3));

                    String fillHex = isSelected ? COLOR_SOFT_CREAM
                            : (!TextUtils.isEmpty(assignedEvent) ? "#FFFDF8" : COLOR_BG);
                    String strokeHex = isSelected ? COLOR_MAROON
                            : (!TextUtils.isEmpty(assignedEvent) ? COLOR_GOLD : "#E8DFD1");
                    int strokeWidth = isSelected ? 2 : 1;
                    cell.setBackground(createPillBg(fillHex, strokeHex, 8, strokeWidth));

                    LinearLayout.LayoutParams cellLp = new LinearLayout.LayoutParams(
                            0, dp(68), 1f);
                    cellLp.rightMargin = dp(2);
                    cell.setLayoutParams(cellLp);

                    TextView tvNum = new TextView(this);
                    tvNum.setText(String.valueOf(currentDay));
                    tvNum.setTextColor(isSelected ? Color.parseColor(COLOR_MAROON) : Color.parseColor(COLOR_TEXT));
                    tvNum.setTextSize(11f);
                    tvNum.setTypeface(null, Typeface.BOLD);
                    cell.addView(tvNum);

                    if (!TextUtils.isEmpty(assignedEvent)) {
                        int dressResId = resolveDressImageForEvent(assignedEvent);
                        if (dressResId != 0) {
                            ImageView ivDress = new ImageView(this);
                            LinearLayout.LayoutParams imgLp = new LinearLayout.LayoutParams(
                                    dp(32), dp(32));
                            imgLp.topMargin = dp(1);
                            ivDress.setLayoutParams(imgLp);
                            ivDress.setScaleType(ImageView.ScaleType.CENTER_CROP);
                            ivDress.setImageResource(dressResId);
                            cell.addView(ivDress);
                        }

                        TextView tvEvTag = new TextView(this);
                        tvEvTag.setText(assignedEvent);
                        tvEvTag.setTextColor(Color.parseColor(COLOR_MAROON));
                        tvEvTag.setTextSize(8f);
                        tvEvTag.setTypeface(null, Typeface.BOLD);
                        tvEvTag.setMaxLines(1);
                        cell.addView(tvEvTag);
                    }

                    cell.setOnClickListener(v -> {
                        selectedDateStr = dateStr;
                        showAllDates = false;
                        tvSelectedDateLabel.setText("Selected Date: " + selectedDateStr);
                        rebuildSelectedDateEntriesAndRender();
                        renderDressCalendarGrid();
                        showAssignEventToDateDialog(dateStr);
                    });

                    weekRow.addView(cell);
                }
            }

            dressGridContainer.addView(weekRow);
        }
    }

    private void showAssignEventToDateDialog(final String dateStr) {
        String currentEv = findEventForDate(dateStr);
        String header = !TextUtils.isEmpty(currentEv)
                ? "Current Event: " + currentEv
                : "No wedding event set on this date yet";

        String[] options = {
                "Dholki",
                "Mehndi",
                "Barat",
                "Walima",
                "Clear Event From Date"
        };

        new AlertDialog.Builder(this)
                .setTitle("Date: " + dateStr)
                .setMessage(header + "\nSelect an event to show its dress on this date:")
                .setItems(options, (dialog, which) -> {
                    if (which < 4) {
                        String chosen = availableEvents[which];
                        assignEventToDate(chosen, dateStr);
                        Toast.makeText(this, chosen + " set on " + dateStr, Toast.LENGTH_SHORT).show();
                    } else {
                        clearEventOnDate(dateStr);
                        Toast.makeText(this, "Cleared event on " + dateStr, Toast.LENGTH_SHORT).show();
                    }
                    rebuildSelectedDateEntriesAndRender();
                    renderDressCalendarGrid();
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void assignEventToDate(String eventName, String dateStr) {
        dateToEventMap.put(dateStr, eventName);
        saveDateEventAssignments();

        String planBlock = buildDetailedOfflineEventPlan(eventName, dateStr);
        boolean alreadyExists = false;
        for (int i = 0; i < allScheduleEntries.size(); i++) {
            String line = allScheduleEntries.get(i);
            if (line.startsWith("• [" + dateStr + "]") && line.toUpperCase(Locale.ROOT).contains(eventName.toUpperCase(Locale.ROOT))) {
                allScheduleEntries.set(i, planBlock);
                alreadyExists = true;
                break;
            }
        }
        if (!alreadyExists) {
            allScheduleEntries.add(0, planBlock);
        }
        saveScheduleEntriesOffline();
    }

    private void clearEventOnDate(String dateStr) {
        dateToEventMap.remove(dateStr);
        saveDateEventAssignments();
    }

    private String findEventForDate(String dateStr) {
        String mapped = dateToEventMap.get(dateStr);
        if (!TextUtils.isEmpty(mapped)) {
            return mapped;
        }
        String prefix = "• [" + dateStr + "]";
        for (String line : allScheduleEntries) {
            if (line.startsWith(prefix)) {
                String upper = line.toUpperCase(Locale.ROOT);
                for (String ev : availableEvents) {
                    if (upper.contains(ev.toUpperCase(Locale.ROOT))) {
                        return ev;
                    }
                }
            }
        }
        return "";
    }

    private int resolveDressImageForEvent(String eventName) {
        String lower = eventName.toLowerCase(Locale.ROOT);
        SharedPreferences bridalPrefs = getSharedPreferences(WeddingLookbookActivity.PREFS_BRIDAL, MODE_PRIVATE);
        String selectedEvent = bridalPrefs.getString(WeddingLookbookActivity.KEY_SELECTED_EVENT, "");
        String selectedDressImg = bridalPrefs.getString(WeddingLookbookActivity.KEY_SELECTED_DRESS_IMAGE, "");

        if (!TextUtils.isEmpty(selectedDressImg) && selectedEvent.equalsIgnoreCase(eventName)) {
            String cleanName = selectedDressImg.trim().replaceAll("\\.[a-zA-Z0-9]+$", "");
            int customId = getResources().getIdentifier(cleanName, "drawable", getPackageName());
            if (customId != 0) return customId;
        }

        String[] candidates;
        if (lower.contains("dholki")) {
            candidates = new String[]{"dress_dholki_anarkali_1", "dress_dholki_sharara_1"};
        } else if (lower.contains("mehndi")) {
            candidates = new String[]{"dress_mehndi_lehenga_1", "dress_mehndi_sharara_1"};
        } else if (lower.contains("walima")) {
            candidates = new String[]{"dress_walima_gown_1", "dress_walima_lehenga_1"};
        } else {
            candidates = new String[]{"dress_barat_lehenga_1", "dress_barat_gown_1", "dress_barat_lehenga_2"};
        }

        for (String name : candidates) {
            int resId = getResources().getIdentifier(name, "drawable", getPackageName());
            if (resId != 0) return resId;
        }
        return 0;
    }

    private void saveDateEventAssignments() {
        try {
            JSONObject obj = new JSONObject();
            for (Map.Entry<String, String> entry : dateToEventMap.entrySet()) {
                obj.put(entry.getKey(), entry.getValue());
            }
            getSharedPreferences(PREFS_OFFLINE_TIMELINE, MODE_PRIVATE)
                    .edit()
                    .putString(KEY_DATE_EVENT_MAP, obj.toString())
                    .apply();
        } catch (Exception ignored) {
        }
    }

    private void loadDateEventAssignments() {
        dateToEventMap.clear();
        try {
            String raw = getSharedPreferences(PREFS_OFFLINE_TIMELINE, MODE_PRIVATE)
                    .getString(KEY_DATE_EVENT_MAP, "{}");
            JSONObject obj = new JSONObject(raw);
            JSONArray keys = obj.names();
            if (keys != null) {
                for (int i = 0; i < keys.length(); i++) {
                    String k = keys.optString(i, "");
                    String v = obj.optString(k, "");
                    if (!TextUtils.isEmpty(k) && !TextUtils.isEmpty(v)) {
                        dateToEventMap.put(k, v);
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void showSelectEventsForAiAutoPlanDialog() {
        final boolean[] checkedItems = new boolean[]{false, false, false, false};

        new AlertDialog.Builder(this)
                .setTitle("Which Events Do You Want?")
                .setMultiChoiceItems(availableEvents, checkedItems, (dialog, which, isChecked) ->
                        checkedItems[which] = isChecked)
                .setPositiveButton("Next", (dialog, which) -> {
                    List<String> chosenEvents = new ArrayList<>();
                    for (int i = 0; i < availableEvents.length; i++) {
                        if (checkedItems[i]) {
                            chosenEvents.add(availableEvents[i]);
                        }
                    }
                    if (chosenEvents.isEmpty()) {
                        Toast.makeText(this, "Select at least one event (Dholki, Mehndi, Barat, or Walima)", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    showReplaceOrAppendDialog(chosenEvents);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showReplaceOrAppendDialog(List<String> chosenEvents) {
        String[] modes = {
                "Replace Current",
                "Append Extra AI Events to Current List"
        };

        new AlertDialog.Builder(this)
                .setTitle("Generate New AI Wedding Timeline")
                .setItems(modes, (dialog, which) -> {
                    boolean replaceCurrent = (which == 0);
                    generateOfflineAiTimeline(chosenEvents, replaceCurrent);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void generateOfflineAiTimeline(List<String> chosenEvents, boolean replaceCurrent) {
        List<String> generatedEntries = new ArrayList<>();
        Calendar baseCal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

        if (replaceCurrent) {
            dateToEventMap.clear();
        }

        for (int i = 0; i < chosenEvents.size(); i++) {
            String eventName = chosenEvents.get(i);
            Calendar dayCal = (Calendar) baseCal.clone();
            dayCal.add(Calendar.DAY_OF_YEAR, i);
            String dateLabel = sdf.format(dayCal.getTime());

            dateToEventMap.put(dateLabel, eventName);

            String planBlock = buildDetailedOfflineEventPlan(eventName, dateLabel);
            generatedEntries.add(planBlock);

            if (userRef != null) {
                Map<String, Object> reminder = new HashMap<>();
                reminder.put("title", eventName + " AI Plan");
                reminder.put("dateStr", dateLabel);
                reminder.put("type", "AI Auto Plan");
                userRef.collection("timeline_reminders").add(reminder);
            }
        }

        saveDateEventAssignments();

        if (replaceCurrent) {
            allScheduleEntries.clear();
            allScheduleEntries.addAll(generatedEntries);
            Toast.makeText(this, "Replaced current list with offline AI plan for " + TextUtils.join(", ", chosenEvents), Toast.LENGTH_LONG).show();
        } else {
            allScheduleEntries.addAll(0, generatedEntries);
            Toast.makeText(this, "Appended offline AI events: " + TextUtils.join(", ", chosenEvents), Toast.LENGTH_LONG).show();
        }

        saveScheduleEntriesOffline();
        showAllDates = true;
        tvSelectedDateLabel.setText("Date: All Schedule");
        rebuildSelectedDateEntriesAndRender();
        renderDressCalendarGrid();
    }

    private String buildDetailedOfflineEventPlan(String eventName, String dateLabel) {
        String lower = eventName.toLowerCase(Locale.ROOT);
        if (lower.contains("dholki")) {
            return "• [" + dateLabel + "] DHOLKI AI PLAN\n"
                    + "  - Rasams & Music: Dholki songs, family performance rehearsal & sweet treats\n"
                    + "  - Look & Prep: Light festive outfit, subtle makeup & loose hair styling\n"
                    + "  - Coverage & Decor: Warm fairy lights, floor cushions & candid group photos";
        } else if (lower.contains("mehndi")) {
            return "• [" + dateLabel + "] MEHNDI AI PLAN\n"
                    + "  - Rasams & Music: Mehndi thaal, ubtan rasam, dance entries & songs\n"
                    + "  - Look & Prep: Vibrant sharara/lehnga, fresh floral gajra & glowing makeup\n"
                    + "  - Coverage & Decor: Marigold/emerald floral backdrop & golden-hour portraits";
        } else if (lower.contains("walima")) {
            return "• [" + dateLabel + "] WALIMA AI PLAN\n"
                    + "  - Rasams & Reception: Guest welcome, dinner service & family blessings\n"
                    + "  - Look & Prep: Elegant bridal outfit, soft glam makeup & refined hair styling\n"
                    + "  - Coverage & Decor: Pastel/ivory stage floral setup & couple portrait session";
        } else {
            return "• [" + dateLabel + "] BARAT AI PLAN\n"
                    + "  - Rasams & Nikkah: Barat arrival, milni/nikkah formalities & rukhsati prep\n"
                    + "  - Look & Prep: Signature bridal dress, bridal makeup artist slot & jewelry setting\n"
                    + "  - Coverage & Decor: Royal stage decor, full photography & highlight video";
        }
    }

    private void showAddReminderDialog() {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(18);
        container.setPadding(pad, pad, pad, pad);

        final EditText etTitle = new EditText(this);
        etTitle.setHint("Task or Reminder (e.g., Dress fitting or Nikkah venue)");
        container.addView(etTitle);

        final EditText etDate = new EditText(this);
        etDate.setHint("Date (DD/MM/YYYY)");
        etDate.setText(selectedDateStr);
        container.addView(etDate);

        new AlertDialog.Builder(this)
                .setTitle("Add Timeline Reminder")
                .setView(container)
                .setPositiveButton("Save Reminder", (dialog, which) -> {
                    String title = etTitle.getText().toString().trim();
                    String dateVal = etDate.getText().toString().trim();
                    if (TextUtils.isEmpty(title)) {
                        Toast.makeText(this, "Please enter a reminder title", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (TextUtils.isEmpty(dateVal)) {
                        dateVal = selectedDateStr;
                    }

                    for (String ev : availableEvents) {
                        if (title.toLowerCase(Locale.ROOT).contains(ev.toLowerCase(Locale.ROOT))) {
                            dateToEventMap.put(dateVal, ev);
                            saveDateEventAssignments();
                            break;
                        }
                    }

                    String line = "• [" + dateVal + "] Reminder: " + title;
                    allScheduleEntries.add(0, line);
                    saveScheduleEntriesOffline();
                    rebuildSelectedDateEntriesAndRender();
                    renderDressCalendarGrid();
                    Toast.makeText(this, "Reminder saved offline", Toast.LENGTH_SHORT).show();

                    if (userRef != null) {
                        Map<String, Object> reminder = new HashMap<>();
                        reminder.put("title", title);
                        reminder.put("dateStr", dateVal);
                        reminder.put("type", "Reminder");
                        userRef.collection("timeline_reminders").add(reminder);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void saveScheduleEntriesOffline() {
        try {
            JSONArray arr = new JSONArray();
            for (String s : allScheduleEntries) {
                arr.put(s);
            }
            SharedPreferences prefs = getSharedPreferences(PREFS_OFFLINE_TIMELINE, MODE_PRIVATE);
            prefs.edit().putString(KEY_TIMELINE_ENTRIES, arr.toString()).apply();
        } catch (Exception ignored) {
        }
    }

    private void loadScheduleDataOfflineFirst() {
        allScheduleEntries.clear();
        try {
            SharedPreferences prefs = getSharedPreferences(PREFS_OFFLINE_TIMELINE, MODE_PRIVATE);
            String raw = prefs.getString(KEY_TIMELINE_ENTRIES, "[]");
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                String line = arr.optString(i, "");
                if (!line.trim().isEmpty()) {
                    allScheduleEntries.add(line);
                }
            }
        } catch (Exception ignored) {
        }
        rebuildSelectedDateEntriesAndRender();
        renderDressCalendarGrid();
    }

    private void syncScheduleFromFirestoreIfAvailable() {
        if (userRef == null) return;
        userRef.collection("events").get().addOnSuccessListener(qs -> {
            if (qs != null) {
                for (DocumentSnapshot doc : qs.getDocuments()) {
                    String name = doc.getString("name");
                    String dateStr = doc.getString("dateStr");
                    String venue = doc.getString("venue");
                    if (name != null) {
                        String d = dateStr != null && !dateStr.trim().isEmpty() ? dateStr.trim() : "Date TBD";
                        for (String ev : availableEvents) {
                            if (name.toLowerCase(Locale.ROOT).contains(ev.toLowerCase(Locale.ROOT)) && !"Date TBD".equals(d)) {
                                dateToEventMap.put(d, ev);
                                break;
                            }
                        }
                        String v = venue != null && !venue.trim().isEmpty() ? " • " + venue.trim() : "";
                        String line = "• [" + d + "] Event: " + name + v;
                        if (!allScheduleEntries.contains(line)) {
                            allScheduleEntries.add(line);
                        }
                    }
                }
            }
            userRef.collection("timeline_reminders").get().addOnSuccessListener(rQs -> {
                if (rQs != null) {
                    for (DocumentSnapshot doc : rQs.getDocuments()) {
                        String title = doc.getString("title");
                        String dateStr = doc.getString("dateStr");
                        if (title != null) {
                            String d = dateStr != null && !dateStr.trim().isEmpty() ? dateStr.trim() : selectedDateStr;
                            String line = "• [" + d + "] Reminder: " + title;
                            if (!allScheduleEntries.contains(line)) {
                                allScheduleEntries.add(line);
                            }
                        }
                    }
                }
                saveDateEventAssignments();
                saveScheduleEntriesOffline();
                rebuildSelectedDateEntriesAndRender();
                renderDressCalendarGrid();
            });
        });
    }

    private void rebuildSelectedDateEntriesAndRender() {
        selectedDateEntries.clear();
        String prefix = "• [" + selectedDateStr + "]";
        for (String line : allScheduleEntries) {
            if (line.startsWith(prefix)) {
                selectedDateEntries.add(line);
            }
        }

        String dayEvent = findEventForDate(selectedDateStr);
        String eventNote = !TextUtils.isEmpty(dayEvent) ? " (" + dayEvent + " Dress)" : "";

        if (selectedDateEntries.isEmpty()) {
            tvRemindersBanner.setText("No events or reminders on " + selectedDateStr + eventNote + ". Tap date or '+ Reminder' / 'AI Auto Plan'.");
        } else {
            StringBuilder banner = new StringBuilder();
            for (String s : selectedDateEntries) {
                banner.append(s).append("\n");
            }
            tvRemindersBanner.setText(banner.toString().trim());
        }

        List<String> targetList = showAllDates ? allScheduleEntries : selectedDateEntries;
        if (targetList.isEmpty()) {
            tvCalendarScheduleList.setText("No scheduled items found for this view.");
        } else {
            StringBuilder sb = new StringBuilder();
            for (String s : targetList) {
                sb.append(s).append("\n\n");
            }
            tvCalendarScheduleList.setText(sb.toString().trim());
        }
    }

    private GradientDrawable createPillBg(String fillHex, String strokeHex, int radiusDp, int strokeDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.parseColor(fillHex));
        gd.setCornerRadius(dp(radiusDp));
        gd.setStroke(dp(strokeDp), Color.parseColor(strokeHex));
        return gd;
    }

    private int dp(int val) {
        return Math.round(val * getResources().getDisplayMetrics().density);
    }
}