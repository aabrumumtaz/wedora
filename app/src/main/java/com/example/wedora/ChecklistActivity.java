package com.example.wedora;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.SetOptions;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class ChecklistActivity extends AppCompatActivity {

    private static final String PREFS_CHECKLIST = "wedora_offline_checklist";
    private static final String KEY_TASKS_JSON = "tasks_list_json";
    private static final String KEY_ESTIMATED_ALLOCATION = "estimated_allocation_pkr";

    private RecyclerView rvChecklist;
    private TextView tvEmptyChecklist, tvChecklistSummary, tvEstimatedAllocation;
    private View btnAddTask, btnAiBudgetPlan;
    private ImageButton btnBackChecklist;

    private final List<ChecklistItem> taskList = new ArrayList<>();
    private final List<ChecklistItem> displayedTaskList = new ArrayList<>();
    private ChecklistAdapter adapter;
    private CollectionReference checklistRef;
    private long estimatedAllocationPkr = 0L;
    private String activeEventFilter = "All";
    private LinearLayout checklistFilterRow;
    private LinearLayout checklistEmptyActionBox;
    private TextView tvChecklistEmptySub;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checklist);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            checklistRef = FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(user.getUid())
                    .collection("checklist");
        }

        rvChecklist = findViewById(R.id.rvChecklist);
        tvEmptyChecklist = findViewById(R.id.tvEmptyChecklist);
        btnBackChecklist = findViewById(R.id.btnBackChecklist);

        tvChecklistSummary = findTextViewByNames(
                "tvChecklistSummary", "tvTasksSummary", "tvProgressSummary", "tvTaskProgress", "tvCompletedCount"
        );
        tvEstimatedAllocation = findTextViewByNames(
                "tvEstimatedAllocation", "tvBudgetAllocation", "tvTotalAllocation", "tvEstimatedBudget", "tvAllocationAmount"
        );
        btnAddTask = findViewById(findIdByNames("btnAddTask", "btnAddChecklist", "fabAddTask", "btnNewTask"));
        btnAiBudgetPlan = findViewById(findIdByNames("btnAiBudgetPlan", "btnAiPlan", "btnGenerateAiPlan", "btnAiBudget"));

        ChecklistAdapter.OnChecklistActionListener actionListener = new ChecklistAdapter.OnChecklistActionListener() {
            @Override
            public void onToggleCompleted(ChecklistItem item, boolean isChecked) {
                toggleTaskCompleted(item, isChecked);
            }

            @Override
            public void onDeleteItem(ChecklistItem item) {
                deleteTask(item);
            }
        };

        if (rvChecklist != null) {
            rvChecklist.setLayoutManager(new LinearLayoutManager(this));
            adapter = new ChecklistAdapter(displayedTaskList, actionListener);
            rvChecklist.setAdapter(adapter);
        }

        setupChecklistEventFilterBar();
        setupChecklistEmptyActionBox();

        if (btnBackChecklist != null) {
            btnBackChecklist.setOnClickListener(v -> finish());
        }
        if (btnAddTask != null) {
            btnAddTask.setOnClickListener(v -> showAddTaskDialog());
        }
        if (btnAiBudgetPlan != null) {
            btnAiBudgetPlan.setOnClickListener(v -> showAiBudgetPlanDialog());
        }

        readTasksOffline();
        syncTasksFromFirestore();
    }

    private void setupChecklistEmptyActionBox() {
        if (tvEmptyChecklist == null || !(tvEmptyChecklist.getParent() instanceof ViewGroup)) return;
        ViewGroup parent = (ViewGroup) tvEmptyChecklist.getParent();
        if (parent.findViewWithTag("wedora_checklist_empty_box") != null) return;

        int pad = Math.round(14 * getResources().getDisplayMetrics().density);
        checklistEmptyActionBox = new LinearLayout(this);
        checklistEmptyActionBox.setTag("wedora_checklist_empty_box");
        checklistEmptyActionBox.setOrientation(LinearLayout.VERTICAL);
        checklistEmptyActionBox.setGravity(Gravity.CENTER);
        checklistEmptyActionBox.setPadding(pad, pad, pad, pad);

        tvChecklistEmptySub = new TextView(this);
        tvChecklistEmptySub.setText("Add a bridal task or generate a plan to stay on track.");
        tvChecklistEmptySub.setTextColor(Color.parseColor("#6E5C5F"));
        tvChecklistEmptySub.setTextSize(13f);
        tvChecklistEmptySub.setGravity(Gravity.CENTER);

        MaterialButton btnQuickAdd = new MaterialButton(this);
        btnQuickAdd.setText("+ Add Task");
        btnQuickAdd.setAllCaps(false);
        btnQuickAdd.setTextColor(Color.parseColor("#FAF6F0"));
        btnQuickAdd.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#5A1220")));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Math.round(8 * getResources().getDisplayMetrics().density);
        btnQuickAdd.setLayoutParams(lp);
        btnQuickAdd.setOnClickListener(v -> showAddTaskDialog());

        checklistEmptyActionBox.addView(tvChecklistEmptySub);
        checklistEmptyActionBox.addView(btnQuickAdd);

        int idx = parent.indexOfChild(tvEmptyChecklist);
        parent.addView(checklistEmptyActionBox, idx >= 0 ? idx + 1 : parent.getChildCount());
    }

    private void setupChecklistEventFilterBar() {
        if (rvChecklist == null || !(rvChecklist.getParent() instanceof ViewGroup)) return;
        ViewGroup parent = (ViewGroup) rvChecklist.getParent();
        if (parent.findViewWithTag("wedora_checklist_filter_bar") != null) return;

        int pad = Math.round(8 * getResources().getDisplayMetrics().density);
        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setTag("wedora_checklist_filter_bar");
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout.LayoutParams hsvLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hsvLp.topMargin = pad;
        hsvLp.bottomMargin = pad;
        hsv.setLayoutParams(hsvLp);

        checklistFilterRow = new LinearLayout(this);
        checklistFilterRow.setOrientation(LinearLayout.HORIZONTAL);

        String[] filters = {"All", "Dholki", "Mehndi", "Barat", "Walima"};
        for (String f : filters) {
            MaterialButton chip = new MaterialButton(this);
            chip.setText(f);
            chip.setAllCaps(false);
            chip.setTag(f);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = pad;
            chip.setLayoutParams(lp);
            chip.setOnClickListener(v -> {
                activeEventFilter = f;
                updateChecklistFilterChips();
                refreshUi();
            });
            checklistFilterRow.addView(chip);
        }

        updateChecklistFilterChips();
        hsv.addView(checklistFilterRow);

        int idx = parent.indexOfChild(rvChecklist);
        parent.addView(hsv, idx >= 0 ? idx : 0);
    }

    private void updateChecklistFilterChips() {
        if (checklistFilterRow == null) return;
        for (int i = 0; i < checklistFilterRow.getChildCount(); i++) {
            View v = checklistFilterRow.getChildAt(i);
            if (v instanceof MaterialButton) {
                MaterialButton btn = (MaterialButton) v;
                boolean active = activeEventFilter.equalsIgnoreCase(String.valueOf(btn.getTag()));
                if (active) {
                    btn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#5A1220")));
                    btn.setTextColor(Color.parseColor("#FAF6F0"));
                } else {
                    btn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FAF6F0")));
                    btn.setTextColor(Color.parseColor("#5A1220"));
                }
            }
        }
    }

    private boolean matchesActiveEventFilter(ChecklistItem item) {
        if ("All".equalsIgnoreCase(activeEventFilter)) return true;
        String filterLower = activeEventFilter.toLowerCase(Locale.ROOT);
        String cat = getCategorySafe(item).toLowerCase(Locale.ROOT);
        String title = getTaskTitleSafe(item).toLowerCase(Locale.ROOT);
        return cat.contains(filterLower) || title.contains(filterLower);
    }

    private int findIdByNames(String... names) {
        for (String name : names) {
            int id = getResources().getIdentifier(name, "id", getPackageName());
            if (id != 0) return id;
        }
        return 0;
    }

    private TextView findTextViewByNames(String... names) {
        int id = findIdByNames(names);
        if (id != 0) {
            View v = findViewById(id);
            if (v instanceof TextView) return (TextView) v;
        }
        View root = findViewById(android.R.id.content);
        if (root != null) {
            List<TextView> all = collectTextViews(root);
            for (TextView tv : all) {
                CharSequence txt = tv.getText();
                if (txt == null) continue;
                String s = txt.toString().trim();
                if (tvEstimatedAllocation == null && s.startsWith("PKR")) {
                    return tv;
                }
                if (tvChecklistSummary == null && s.contains("tasks completed")) {
                    return tv;
                }
            }
        }
        return null;
    }

    private List<TextView> collectTextViews(View root) {
        List<TextView> out = new ArrayList<>();
        if (root instanceof TextView) {
            out.add((TextView) root);
        } else if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                out.addAll(collectTextViews(vg.getChildAt(i)));
            }
        }
        return out;
    }

    // READ
    private void readTasksOffline() {
        taskList.clear();
        SharedPreferences prefs = getSharedPreferences(PREFS_CHECKLIST, MODE_PRIVATE);
        estimatedAllocationPkr = Math.max(0L, prefs.getLong(KEY_ESTIMATED_ALLOCATION, 0L));
        try {
            JSONArray arr = new JSONArray(prefs.getString(KEY_TASKS_JSON, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.optJSONObject(i);
                if (obj == null) continue;
                String title = obj.optString("taskTitle", obj.optString("title", "")).trim();
                if (title.isEmpty()) continue;
                long cost = Math.max(0L, obj.optLong("estimatedCost", obj.optLong("amount", 0L)));
                String category = obj.optString("category", obj.optString("event", "AI Plan"));
                taskList.add(createItemSafe(
                        obj.optString("id", UUID.randomUUID().toString()),
                        title,
                        category,
                        cost,
                        obj.optBoolean("completed", false),
                        obj.optLong("createdAt", System.currentTimeMillis())
                ));
            }
        } catch (Exception ignored) {
        }
        refreshUi();
    }

    private void saveTasksOffline() {
        try {
            JSONArray arr = new JSONArray();
            for (ChecklistItem item : taskList) {
                if (item == null) continue;
                JSONObject obj = new JSONObject();
                obj.put("id", getIdSafe(item));
                obj.put("taskTitle", getTaskTitleSafe(item));
                obj.put("category", getCategorySafe(item));
                obj.put("estimatedCost", getEstimatedCostSafe(item));
                obj.put("completed", isCompletedSafe(item));
                obj.put("createdAt", getCreatedAtSafe(item));
                arr.put(obj);
            }
            getSharedPreferences(PREFS_CHECKLIST, MODE_PRIVATE)
                    .edit()
                    .putString(KEY_TASKS_JSON, arr.toString())
                    .putLong(KEY_ESTIMATED_ALLOCATION, estimatedAllocationPkr)
                    .apply();
        } catch (Exception ignored) {
        }
    }

    private void syncTasksFromFirestore() {
        if (checklistRef == null) return;
        checklistRef.orderBy("createdAt", Query.Direction.ASCENDING)
                .get()
                .addOnSuccessListener(qs -> {
                    if (qs == null) return;
                    List<ChecklistItem> remoteTasks = new ArrayList<>();
                    Set<String> seenIds = new HashSet<>();

                    for (DocumentSnapshot doc : qs.getDocuments()) {
                        String id = doc.getId();
                        if (seenIds.contains(id)) continue;
                        seenIds.add(id);

                        String title = doc.getString("taskTitle");
                        if (title == null || title.trim().isEmpty()) {
                            title = doc.getString("title");
                        }
                        if (title == null || title.trim().isEmpty()) {
                            title = doc.getString("task");
                        }
                        if (title == null || title.trim().isEmpty()) continue;

                        String category = doc.getString("category");
                        if (category == null || category.trim().isEmpty()) {
                            category = doc.getString("event");
                        }

                        Object rawCost = doc.get("estimatedCost");
                        if (!(rawCost instanceof Number)) {
                            rawCost = doc.get("amount");
                        }
                        long cost = (rawCost instanceof Number)
                                ? Math.max(0L, ((Number) rawCost).longValue())
                                : 0L;

                        Boolean comp = doc.getBoolean("completed");
                        Long createdAt = doc.getLong("createdAt");

                        remoteTasks.add(createItemSafe(
                                id,
                                title.trim(),
                                (category != null && !category.trim().isEmpty()) ? category.trim() : "AI Plan",
                                cost,
                                Boolean.TRUE.equals(comp),
                                createdAt != null ? createdAt : System.currentTimeMillis()
                        ));
                    }

                    if (!remoteTasks.isEmpty()) {
                        taskList.clear();
                        taskList.addAll(remoteTasks);
                        saveTasksOffline();
                        refreshUi();
                    }
                });
    }

    // AI BUDGET PLAN + CHECKLIST GENERATION
    private void showAiBudgetPlanDialog() {
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        long defaultVal = estimatedAllocationPkr > 0 ? estimatedAllocationPkr : 2500000L;
        input.setText(String.valueOf(defaultVal));
        input.setHint("Total budget in PKR (e.g. 2500000)");
        input.setPadding(48, 32, 48, 32);

        new AlertDialog.Builder(this)
                .setTitle("AI Budget & Checklist Plan")
                .setMessage("Apna wedding budget (PKR) enter karein taake categories ke mutabiq checklist tasks generate ho sakein:")
                .setView(input)
                .setPositiveButton("Generate Plan", (dialog, which) -> {
                    String raw = input.getText().toString().trim();
                    if (TextUtils.isEmpty(raw)) {
                        Toast.makeText(this, "Budget amount enter karein", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    long budgetAmount;
                    try {
                        budgetAmount = Long.parseLong(raw);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Valid number enter karein", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (budgetAmount <= 0L) {
                        Toast.makeText(this, "Budget 0 se zyada hona chahiye", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    applyAiBudgetChecklistPlan(budgetAmount);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void applyAiBudgetChecklistPlan(long budgetAmount) {
        estimatedAllocationPkr = budgetAmount;

        try {
            List<OfflineWedoraAiEngine.AiBudgetAllocation> plan =
                    OfflineWedoraAiEngine.generateOfflineBudgetPlan(budgetAmount);

            if (plan != null && !plan.isEmpty()) {
                for (int i = 0; i < plan.size(); i++) {
                    OfflineWedoraAiEngine.AiBudgetAllocation alloc = plan.get(i);
                    long amt = Math.max(0L, Math.round(alloc.amountPkr));
                    String taskTitle = alloc.category + " (" + alloc.percentage + "% AI Plan)";
                    String id = UUID.randomUUID().toString();
                    ChecklistItem item = createItemSafe(id, taskTitle, "AI Plan", amt, false, System.currentTimeMillis() + i);
                    taskList.add(item);

                    if (checklistRef != null) {
                        checklistRef.document(id).set(item)
                                .addOnFailureListener(e ->
                                        Toast.makeText(this, "Saved offline; cloud sync pending", Toast.LENGTH_SHORT).show());
                    }
                }
            } else {
                addFallbackChecklistTasks(budgetAmount);
            }
        } catch (Throwable t) {
            addFallbackChecklistTasks(budgetAmount);
        }

        saveTasksOffline();
        refreshUi();
        Toast.makeText(this, "AI Budget & Checklist plan generated!", Toast.LENGTH_SHORT).show();
    }

    private void addFallbackChecklistTasks(long budgetAmount) {
        String[] categories = {
                "Venue & Floral Decor",
                "Catering & Hospitality",
                "Bridal Dress & Couture",
                "Makeup Artist & Styling",
                "Photography & Cinema"
        };
        int[] pcts = {28, 25, 20, 14, 13};
        for (int i = 0; i < categories.length; i++) {
            long part = Math.round((budgetAmount * pcts[i]) / 100.0);
            String id = UUID.randomUUID().toString();
            ChecklistItem item = createItemSafe(
                    id,
                    categories[i] + " (" + pcts[i] + "% AI Plan)",
                    "AI Plan",
                    part,
                    false,
                    System.currentTimeMillis() + i
            );
            taskList.add(item);
            if (checklistRef != null) {
                checklistRef.document(id).set(item);
            }
        }
    }

    // CREATE
    private void showAddTaskDialog() {
        EditText input = new EditText(this);
        input.setHint("e.g. Finalize Mehndi decor");
        input.setPadding(48, 32, 48, 32);

        String defaultCat = "All".equalsIgnoreCase(activeEventFilter) ? "General" : activeEventFilter;

        new AlertDialog.Builder(this)
                .setTitle("Add Bridal Task (" + defaultCat + ")")
                .setView(input)
                .setPositiveButton("Add", (dialog, which) -> {
                    String title = input.getText().toString().trim();
                    if (TextUtils.isEmpty(title)) {
                        Toast.makeText(this, "Task title enter karein", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String id = UUID.randomUUID().toString();
                    ChecklistItem item = createItemSafe(id, title, defaultCat, 0L, false, System.currentTimeMillis());
                    taskList.add(item);
                    saveTasksOffline();
                    refreshUi();

                    if (checklistRef != null) {
                        checklistRef.document(id).set(item)
                                .addOnFailureListener(e ->
                                        Toast.makeText(this, "Saved offline; cloud sync pending", Toast.LENGTH_SHORT).show());
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // UPDATE
    private void toggleTaskCompleted(ChecklistItem item, boolean isChecked) {
        if (item == null) return;
        setCompletedSafe(item, isChecked);
        saveTasksOffline();
        refreshUi();

        String id = getIdSafe(item);
        if (checklistRef != null && id != null && !id.isEmpty()) {
            Map<String, Object> updates = new HashMap<>();
            updates.put("completed", isChecked);
            checklistRef.document(id).set(updates, SetOptions.merge())
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Updated offline; cloud sync pending", Toast.LENGTH_SHORT).show());
        }
    }

    // DELETE
    private void deleteTask(ChecklistItem item) {
        if (item == null) return;
        String id = getIdSafe(item);
        taskList.remove(item);
        saveTasksOffline();
        refreshUi();
        Toast.makeText(this, "Task deleted", Toast.LENGTH_SHORT).show();

        if (checklistRef != null && id != null && !id.isEmpty()) {
            checklistRef.document(id).delete()
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Deleted locally; cloud sync pending", Toast.LENGTH_SHORT).show());
        }
    }

    private void refreshUi() {
        displayedTaskList.clear();
        for (ChecklistItem item : taskList) {
            if (item != null && matchesActiveEventFilter(item)) {
                displayedTaskList.add(item);
            }
        }

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
        int done = 0;
        long sumCosts = 0L;
        for (ChecklistItem item : taskList) {
            if (item == null) continue;
            if (isCompletedSafe(item)) done++;
            sumCosts += Math.max(0L, getEstimatedCostSafe(item));
        }
        long displayAllocation = estimatedAllocationPkr > 0L ? estimatedAllocationPkr : sumCosts;
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.US);

        if (tvChecklistSummary != null) {
            tvChecklistSummary.setText(done + " of " + taskList.size() + " tasks completed");
        }
        if (tvEstimatedAllocation != null) {
            tvEstimatedAllocation.setText("PKR " + nf.format(displayAllocation));
        }
        boolean empty = displayedTaskList.isEmpty();
        if (tvEmptyChecklist != null) {
            tvEmptyChecklist.setText("All".equalsIgnoreCase(activeEventFilter)
                    ? "No bridal tasks yet."
                    : "No tasks for " + activeEventFilter + " yet.");
            tvEmptyChecklist.setVisibility(empty ? View.VISIBLE : View.GONE);
        }
        if (checklistEmptyActionBox != null) {
            checklistEmptyActionBox.setVisibility(empty ? View.VISIBLE : View.GONE);
        }
        if (rvChecklist != null) rvChecklist.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    private ChecklistItem createItemSafe(String id, String taskTitle, String category, long estimatedCost, boolean completed, long createdAt) {
        ChecklistItem item = null;
        try {
            for (Constructor<?> c : ChecklistItem.class.getConstructors()) {
                Class<?>[] p = c.getParameterTypes();
                if (p.length == 5 && p[0] == String.class && p[1] == String.class && p[2] == String.class) {
                    Object arg3 = (p[3] == boolean.class || p[3] == Boolean.class) ? completed : String.valueOf(completed);
                    Object arg4 = (p[4] == long.class || p[4] == Long.class) ? createdAt : String.valueOf(createdAt);
                    item = (ChecklistItem) c.newInstance(id, taskTitle, category, arg3, arg4);
                    break;
                }
            }
        } catch (Throwable ignored) {
        }

        if (item == null) {
            item = new ChecklistItem();
        }

        setFieldSafe(item, new String[]{"id", "taskId", "itemId"}, id);
        setFieldSafe(item, new String[]{"taskTitle", "title", "task", "name"}, taskTitle);
        setFieldSafe(item, new String[]{"category", "event", "tag"}, category);
        setFieldSafe(item, new String[]{"estimatedCost", "amount", "cost", "budget", "price"}, estimatedCost);
        setFieldSafe(item, new String[]{"completed", "done", "checked", "isCompleted"}, completed);
        setFieldSafe(item, new String[]{"createdAt", "timestamp"}, createdAt);
        return item;
    }

    private String getIdSafe(ChecklistItem item) {
        Object v = getFieldOrGetter(item,
                new String[]{"id", "taskId", "itemId"},
                new String[]{"getId", "getTaskId", "getItemId"});
        return v != null ? v.toString() : UUID.randomUUID().toString();
    }

    private String getTaskTitleSafe(ChecklistItem item) {
        try {
            return item.getTaskTitle();
        } catch (Throwable ignored) {
            Object v = getFieldOrGetter(item,
                    new String[]{"taskTitle", "title", "task", "name"},
                    new String[]{"getTitle", "getTask", "getName"});
            return v != null ? v.toString() : "Task";
        }
    }

    private String getCategorySafe(ChecklistItem item) {
        try {
            return item.getCategory();
        } catch (Throwable ignored) {
            Object v = getFieldOrGetter(item,
                    new String[]{"category", "event", "tag"},
                    new String[]{"getEvent", "getTag"});
            return v != null ? v.toString() : "AI Plan";
        }
    }

    private long getEstimatedCostSafe(ChecklistItem item) {
        try {
            return item.getEstimatedCost();
        } catch (Throwable ignored) {
            Object v = getFieldOrGetter(item,
                    new String[]{"estimatedCost", "amount", "cost", "budget", "price"},
                    new String[]{"getAmount", "getCost", "getBudget", "getPrice"});
            if (v instanceof Number) return ((Number) v).longValue();
            return 0L;
        }
    }

    private boolean isCompletedSafe(ChecklistItem item) {
        try {
            return item.isCompleted();
        } catch (Throwable ignored) {
            Object v = getFieldOrGetter(item,
                    new String[]{"completed", "done", "checked", "isCompleted"},
                    new String[]{"getCompleted", "isDone", "isChecked"});
            return v instanceof Boolean && (Boolean) v;
        }
    }

    private void setCompletedSafe(ChecklistItem item, boolean value) {
        setFieldSafe(item, new String[]{"completed", "done", "checked", "isCompleted"}, value);
    }

    private long getCreatedAtSafe(ChecklistItem item) {
        Object v = getFieldOrGetter(item,
                new String[]{"createdAt", "timestamp"},
                new String[]{"getCreatedAt", "getTimestamp"});
        return v instanceof Number ? ((Number) v).longValue() : System.currentTimeMillis();
    }

    private Object getFieldOrGetter(Object target, String[] fields, String[] getters) {
        if (target == null) return null;
        for (String g : getters) {
            try {
                Method m = target.getClass().getMethod(g);
                Object res = m.invoke(target);
                if (res != null) return res;
            } catch (Throwable ignored) {
            }
        }
        for (String fName : fields) {
            try {
                Field f = target.getClass().getDeclaredField(fName);
                f.setAccessible(true);
                return f.get(target);
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private void setFieldSafe(Object target, String[] names, Object value) {
        if (target == null) return;
        for (String name : names) {
            try {
                Field f = target.getClass().getDeclaredField(name);
                f.setAccessible(true);
                f.set(target, value);
                return;
            } catch (Throwable ignored) {
            }
        }
    }
}