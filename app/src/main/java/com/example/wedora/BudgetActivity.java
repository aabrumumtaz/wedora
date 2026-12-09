package com.example.wedora;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.SetOptions;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class BudgetActivity extends AppCompatActivity {

    private static final String PREFS_OFFLINE_BUDGET = "wedora_offline_budget";
    private static final String KEY_TOTAL_BUDGET = "total_budget_pkr";
    private static final String KEY_EXPENSES_JSON = "expenses_list_json";

    private RecyclerView rvExpenses;
    private TextView tvEmptyExpenses, tvBudgetTotalLabel, tvBudgetRemainingLabel, tvBudgetSpentLabel, tvCategoryBreakdown;
    private MaterialButton btnSetTotalBudget, btnAddExpense;
    private ImageButton btnBackBudget;

    private ExpenseAdapter adapter;
    private final List<ExpenseItem> expenseList = new ArrayList<>();
    private DocumentReference budgetDocRef;
    private CollectionReference expensesRef;

    private long totalBudget = 2500000L;
    private long totalSpent = 0L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            DocumentReference userDoc = FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(user.getUid());

            budgetDocRef = userDoc.collection("budget_meta").document("summary");
            expensesRef = userDoc.collection("expenses");
        }

        rvExpenses = findViewById(R.id.rvExpenses);
        tvEmptyExpenses = findViewById(R.id.tvEmptyExpenses);
        tvBudgetTotalLabel = findViewById(R.id.tvBudgetTotalLabel);
        tvBudgetRemainingLabel = findViewById(R.id.tvBudgetRemainingLabel);
        tvBudgetSpentLabel = findViewById(R.id.tvBudgetSpentLabel);
        tvCategoryBreakdown = findViewById(R.id.tvCategoryBreakdown);
        btnSetTotalBudget = findViewById(R.id.btnSetTotalBudget);
        btnAddExpense = findViewById(R.id.btnAddExpense);
        btnBackBudget = findViewById(R.id.btnBackBudget);

        rvExpenses.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ExpenseAdapter(expenseList, this::deleteExpense);
        rvExpenses.setAdapter(adapter);

        btnBackBudget.setOnClickListener(v -> finish());
        btnSetTotalBudget.setOnClickListener(v -> showSetBudgetDialog());
        btnAddExpense.setOnClickListener(v -> showAddExpenseDialog());

        loadBudgetAndExpensesOffline();
        syncFromFirestoreIfAvailable();
    }

    // =====================================================================
    //  STEP 2: READ (OFFLINE + FIRESTORE SYNC)
    // =====================================================================

    private void loadBudgetAndExpensesOffline() {
        SharedPreferences prefs = getSharedPreferences(PREFS_OFFLINE_BUDGET, MODE_PRIVATE);
        long saved = prefs.getLong(KEY_TOTAL_BUDGET, 2500000L);
        totalBudget = saved > 0 ? saved : 2500000L;

        try {
            String raw = prefs.getString(KEY_EXPENSES_JSON, "[]");
            JSONArray arr = new JSONArray(raw);
            expenseList.clear();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.optJSONObject(i);
                if (obj == null) continue;
                ExpenseItem item = createExpenseSafe(
                        obj.optString("expenseId", UUID.randomUUID().toString()),
                        obj.optString("title", "Expense"),
                        Math.max(0L, obj.optLong("amount", 0L)),
                        obj.optString("category", "Other"),
                        obj.optString("event", "General"),
                        obj.optString("date", "Today"),
                        obj.optLong("createdAt", System.currentTimeMillis())
                );
                expenseList.add(item);
            }
        } catch (Exception ignored) {
        }

        recalculateAll();
    }

    private void saveBudgetAndExpensesOffline() {
        try {
            JSONArray arr = new JSONArray();
            for (ExpenseItem item : expenseList) {
                if (item == null) continue;
                JSONObject obj = new JSONObject();
                obj.put("expenseId", getExpenseIdSafe(item));
                obj.put("title", getTitleSafe(item));
                obj.put("amount", getAmountSafe(item));
                obj.put("category", getCategorySafe(item));
                obj.put("event", getEventSafe(item));
                obj.put("date", getDateSafe(item));
                obj.put("createdAt", getCreatedAtSafe(item));
                arr.put(obj);
            }
            SharedPreferences prefs = getSharedPreferences(PREFS_OFFLINE_BUDGET, MODE_PRIVATE);
            prefs.edit()
                    .putLong(KEY_TOTAL_BUDGET, totalBudget)
                    .putString(KEY_EXPENSES_JSON, arr.toString())
                    .apply();
        } catch (Exception ignored) {
        }
    }

    private void syncFromFirestoreIfAvailable() {
        if (budgetDocRef != null) {
            budgetDocRef.get().addOnSuccessListener(snapshot -> {
                if (snapshot != null && snapshot.exists()) {
                    Long savedBudget = snapshot.getLong("totalBudget");
                    if (savedBudget != null && savedBudget > 0) {
                        totalBudget = savedBudget;
                        saveBudgetAndExpensesOffline();
                        recalculateAll();
                    }
                }
            });
        }

        if (expensesRef != null) {
            expensesRef.orderBy("createdAt", Query.Direction.DESCENDING)
                    .get()
                    .addOnSuccessListener(qs -> {
                        if (qs == null) return;
                        List<ExpenseItem> syncedList = new ArrayList<>();
                        Set<String> seenIds = new HashSet<>();

                        for (DocumentSnapshot doc : qs.getDocuments()) {
                            String id = doc.getId();
                            if (seenIds.contains(id)) continue;
                            seenIds.add(id);

                            String title = doc.getString("title");
                            if (title == null || title.trim().isEmpty()) continue;

                            Object rawAmt = doc.get("amount");
                            long safeAmt = (rawAmt instanceof Number)
                                    ? Math.max(0L, ((Number) rawAmt).longValue())
                                    : 0L;

                            String category = doc.getString("category");
                            String event = doc.getString("event");
                            String date = doc.getString("date");
                            Long createdAt = doc.getLong("createdAt");

                            syncedList.add(createExpenseSafe(
                                    id,
                                    title.trim(),
                                    safeAmt,
                                    category != null && !category.trim().isEmpty() ? category.trim() : "Other",
                                    event != null && !event.trim().isEmpty() ? event.trim() : "General",
                                    date != null && !date.trim().isEmpty() ? date.trim() : "Today",
                                    createdAt != null ? createdAt : System.currentTimeMillis()
                            ));
                        }

                        if (!syncedList.isEmpty()) {
                            expenseList.clear();
                            expenseList.addAll(syncedList);
                            saveBudgetAndExpensesOffline();
                            recalculateAll();
                        }
                    });
        }
    }

    private void recalculateAll() {
        long spentSum = 0L;
        Map<String, Long> categoryTotals = new HashMap<>();

        for (ExpenseItem item : expenseList) {
            long amt = Math.max(0L, getAmountSafe(item));
            spentSum += amt;
            String cat = getCategorySafe(item);
            if (cat == null || cat.trim().isEmpty()) {
                cat = "Other";
            }
            long prev = categoryTotals.containsKey(cat) ? categoryTotals.get(cat) : 0L;
            categoryTotals.put(cat, prev + amt);
        }

        totalSpent = spentSum;
        adapter.notifyDataSetChanged();
        boolean isEmpty = expenseList.isEmpty();
        if (tvEmptyExpenses != null) tvEmptyExpenses.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        if (rvExpenses != null) rvExpenses.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        refreshSummaryUi(categoryTotals);
    }

    private void refreshSummaryUi(Map<String, Long> categoryTotals) {
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.US);
        long remaining = totalBudget - totalSpent;
        int usedPct = totalBudget > 0
                ? (int) Math.max(0, Math.round((totalSpent * 100.0) / totalBudget))
                : 0;

        tvBudgetTotalLabel.setText("Total Budget: PKR " + nf.format(totalBudget));
        tvBudgetSpentLabel.setText("Total Spent: PKR " + nf.format(totalSpent) + " (" + usedPct + "%)");
        if (remaining < 0) {
            tvBudgetRemainingLabel.setText("Over Budget By: PKR " + nf.format(Math.abs(remaining)));
        } else {
            tvBudgetRemainingLabel.setText("Remaining: PKR " + nf.format(remaining));
        }

        if (categoryTotals == null || categoryTotals.isEmpty()) {
            tvCategoryBreakdown.setText("Categories: No expenses logged yet");
            return;
        }

        List<String> keys = new ArrayList<>(categoryTotals.keySet());
        Collections.sort(keys);
        StringBuilder sb = new StringBuilder("Categories: ");
        for (int i = 0; i < keys.size(); i++) {
            String k = keys.get(i);
            long val = categoryTotals.get(k);
            sb.append(k).append(" (").append(nf.format(val)).append(")");
            if (i < keys.size() - 1) sb.append(" • ");
        }
        tvCategoryBreakdown.setText(sb.toString());
    }

    // =====================================================================
    //  STEP 1: CREATE + VALIDATION + ERROR HANDLING
    // =====================================================================

    private void showSetBudgetDialog() {
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setText(String.valueOf(totalBudget));
        input.setPadding(48, 32, 48, 32);

        new AlertDialog.Builder(this)
                .setTitle("Total Wedding Budget (PKR)")
                .setMessage("Budget save karein ya '✨ AI Auto-Split' se Bridal Dresses, Makeup Artist & Photographer allocations add karein:")
                .setView(input)
                .setPositiveButton("Save Budget", (dialog, which) -> {
                    String raw = input.getText().toString().trim();
                    if (TextUtils.isEmpty(raw)) {
                        Toast.makeText(this, "Budget enter karein", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                        long parsed = Long.parseLong(raw);
                        if (parsed <= 0L) {
                            Toast.makeText(this, "Budget 0 se zyada enter karein", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        totalBudget = parsed;
                        saveBudgetAndExpensesOffline();
                        recalculateAll();
                        Toast.makeText(this, "Total budget saved!", Toast.LENGTH_SHORT).show();

                        if (budgetDocRef != null) {
                            Map<String, Object> data = new HashMap<>();
                            data.put("totalBudget", totalBudget);
                            budgetDocRef.set(data, SetOptions.merge())
                                    .addOnFailureListener(e ->
                                            Toast.makeText(this, "Saved offline; cloud sync pending", Toast.LENGTH_SHORT).show());
                        }
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Valid number enter karein", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNeutralButton("✨ AI Auto-Split", (dialog, which) -> {
                    String raw = input.getText().toString().trim();
                    if (!TextUtils.isEmpty(raw)) {
                        try {
                            long parsed = Long.parseLong(raw);
                            if (parsed > 0L) totalBudget = parsed;
                        } catch (NumberFormatException ignored) {
                        }
                    }
                    applyOfflineAiBudgetSplit(totalBudget);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void applyOfflineAiBudgetSplit(long budgetAmount) {
        List<OfflineWedoraAiEngine.AiBudgetAllocation> plan =
                OfflineWedoraAiEngine.generateOfflineBudgetPlan(budgetAmount);

        for (int i = plan.size() - 1; i >= 0; i--) {
            OfflineWedoraAiEngine.AiBudgetAllocation alloc = plan.get(i);
            long amt = Math.max(0L, Math.round(alloc.amountPkr));
            String id = UUID.randomUUID().toString();
            ExpenseItem item = createExpenseSafe(
                    id,
                    alloc.category + " (" + alloc.percentage + "% AI Plan)",
                    amt,
                    alloc.category,
                    "All Events",
                    "AI Planned",
                    System.currentTimeMillis() + i
            );
            expenseList.add(0, item);
            if (expensesRef != null) {
                expensesRef.document(id).set(item)
                        .addOnFailureListener(e ->
                                Toast.makeText(this, "Saved offline; cloud sync pending", Toast.LENGTH_SHORT).show());
            }
        }

        saveBudgetAndExpensesOffline();
        recalculateAll();
        Toast.makeText(this, "✨ Offline AI Budget plan applied!", Toast.LENGTH_LONG).show();
    }

    private void showAddExpenseDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_expense, null);
        EditText etTitle = view.findViewById(R.id.etExpenseTitle);
        EditText etAmount = view.findViewById(R.id.etExpenseAmount);
        EditText etCategory = view.findViewById(R.id.etExpenseCategory);
        EditText etEvent = view.findViewById(R.id.etExpenseEvent);
        EditText etDate = view.findViewById(R.id.etExpenseDate);

        new AlertDialog.Builder(this)
                .setTitle("Add Wedding Expense")
                .setView(view)
                .setPositiveButton("Save Expense", (dialog, which) -> {
                    if (etTitle == null || etAmount == null) return;

                    String title = etTitle.getText().toString().trim();
                    String amountStr = etAmount.getText().toString().trim();
                    String category = etCategory != null ? etCategory.getText().toString().trim() : "";
                    String event = etEvent != null ? etEvent.getText().toString().trim() : "";
                    String date = etDate != null ? etDate.getText().toString().trim() : "";

                    if (TextUtils.isEmpty(title)) {
                        Toast.makeText(this, "Expense title enter karein", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (TextUtils.isEmpty(amountStr)) {
                        Toast.makeText(this, "Amount enter karein", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    long amount;
                    try {
                        amount = Long.parseLong(amountStr);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Valid amount enter karein", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (amount <= 0L) {
                        Toast.makeText(this, "Amount 0 se zyada honi chahiye", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String id = UUID.randomUUID().toString();
                    ExpenseItem item = createExpenseSafe(
                            id,
                            title,
                            amount,
                            category.isEmpty() ? "Other" : category,
                            event.isEmpty() ? "General" : event,
                            date.isEmpty() ? "Today" : date,
                            System.currentTimeMillis()
                    );

                    expenseList.add(0, item);
                    saveBudgetAndExpensesOffline();
                    recalculateAll();
                    Toast.makeText(this, "Expense saved!", Toast.LENGTH_SHORT).show();

                    if (expensesRef != null) {
                        expensesRef.document(id).set(item)
                                .addOnFailureListener(e ->
                                        Toast.makeText(this, "Saved offline; cloud sync pending", Toast.LENGTH_SHORT).show());
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // =====================================================================
    //  STEP 3: UPDATE (EDIT EXISTING EXPENSE)
    // =====================================================================

    private void showEditExpenseDialog(ExpenseItem existingItem, int position) {
        if (existingItem == null || position < 0 || position >= expenseList.size()) return;

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_expense, null);
        EditText etTitle = view.findViewById(R.id.etExpenseTitle);
        EditText etAmount = view.findViewById(R.id.etExpenseAmount);
        EditText etCategory = view.findViewById(R.id.etExpenseCategory);
        EditText etEvent = view.findViewById(R.id.etExpenseEvent);
        EditText etDate = view.findViewById(R.id.etExpenseDate);

        if (etTitle != null) etTitle.setText(getTitleSafe(existingItem));
        if (etAmount != null) etAmount.setText(String.valueOf(getAmountSafe(existingItem)));
        if (etCategory != null) etCategory.setText(getCategorySafe(existingItem));
        if (etEvent != null) etEvent.setText(getEventSafe(existingItem));
        if (etDate != null) etDate.setText(getDateSafe(existingItem));

        new AlertDialog.Builder(this)
                .setTitle("Edit Wedding Expense")
                .setView(view)
                .setPositiveButton("Update Expense", (dialog, which) -> {
                    if (etTitle == null || etAmount == null) return;

                    String title = etTitle.getText().toString().trim();
                    String amountStr = etAmount.getText().toString().trim();
                    String category = etCategory != null ? etCategory.getText().toString().trim() : "";
                    String event = etEvent != null ? etEvent.getText().toString().trim() : "";
                    String date = etDate != null ? etDate.getText().toString().trim() : "";

                    if (TextUtils.isEmpty(title)) {
                        Toast.makeText(this, "Expense title enter karein", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (TextUtils.isEmpty(amountStr)) {
                        Toast.makeText(this, "Amount enter karein", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    long amount;
                    try {
                        amount = Long.parseLong(amountStr);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Valid amount enter karein", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (amount <= 0L) {
                        Toast.makeText(this, "Amount 0 se zyada honi chahiye", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String id = getExpenseIdSafe(existingItem);
                    long createdAt = getCreatedAtSafe(existingItem);

                    ExpenseItem updatedItem = createExpenseSafe(
                            id,
                            title,
                            amount,
                            category.isEmpty() ? "Other" : category,
                            event.isEmpty() ? "General" : event,
                            date.isEmpty() ? "Today" : date,
                            createdAt
                    );

                    expenseList.set(position, updatedItem);
                    saveBudgetAndExpensesOffline();
                    recalculateAll();
                    Toast.makeText(this, "Expense updated!", Toast.LENGTH_SHORT).show();

                    if (expensesRef != null && id != null && !id.isEmpty()) {
                        expensesRef.document(id).set(updatedItem, SetOptions.merge())
                                .addOnFailureListener(e ->
                                        Toast.makeText(this, "Updated offline; cloud sync pending", Toast.LENGTH_SHORT).show());
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // =====================================================================
    //  STEP 4: DELETE
    // =====================================================================

    private void deleteExpense(ExpenseItem item) {
        if (item == null) return;
        String id = getExpenseIdSafe(item);
        expenseList.remove(item);
        saveBudgetAndExpensesOffline();
        recalculateAll();
        Toast.makeText(this, "Expense deleted", Toast.LENGTH_SHORT).show();

        if (expensesRef != null && id != null && !id.isEmpty()) {
            expensesRef.document(id).delete()
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Deleted locally; cloud sync pending", Toast.LENGTH_SHORT).show());
        }
    }

    private ExpenseItem createExpenseSafe(String id, String title, long amount, String category, String event, String date, long createdAt) {
        try {
            return new ExpenseItem(id, title, amount, category, event, date, createdAt);
        } catch (Throwable ignored) {
            ExpenseItem item = new ExpenseItem();
            setFieldSafe(item, new String[]{"expenseId", "id"}, id);
            setFieldSafe(item, new String[]{"title", "name"}, title);
            setFieldSafe(item, new String[]{"amount", "cost"}, amount);
            setFieldSafe(item, new String[]{"category"}, category);
            setFieldSafe(item, new String[]{"event"}, event);
            setFieldSafe(item, new String[]{"date"}, date);
            setFieldSafe(item, new String[]{"createdAt", "timestamp"}, createdAt);
            return item;
        }
    }

    private String getExpenseIdSafe(ExpenseItem item) {
        String v = invokeStringGetter(item, new String[]{"getExpenseId", "getId"});
        if (v != null) return v;
        Object f = getFieldValueSafe(item, new String[]{"expenseId", "id"});
        return f != null ? f.toString() : UUID.randomUUID().toString();
    }

    private String getTitleSafe(ExpenseItem item) {
        String v = invokeStringGetter(item, new String[]{"getTitle", "getName"});
        if (v != null) return v;
        Object f = getFieldValueSafe(item, new String[]{"title", "name"});
        return f != null ? f.toString() : "Expense";
    }

    private long getAmountSafe(ExpenseItem item) {
        try {
            return item.getAmount();
        } catch (Throwable ignored) {
            Object f = getFieldValueSafe(item, new String[]{"amount", "cost"});
            if (f instanceof Number) return ((Number) f).longValue();
            return 0L;
        }
    }

    private String getCategorySafe(ExpenseItem item) {
        String v = invokeStringGetter(item, new String[]{"getCategory"});
        if (v != null) return v;
        Object f = getFieldValueSafe(item, new String[]{"category"});
        return f != null ? f.toString() : "Other";
    }

    private String getEventSafe(ExpenseItem item) {
        String v = invokeStringGetter(item, new String[]{"getEvent"});
        if (v != null) return v;
        Object f = getFieldValueSafe(item, new String[]{"event"});
        return f != null ? f.toString() : "General";
    }

    private String getDateSafe(ExpenseItem item) {
        String v = invokeStringGetter(item, new String[]{"getDate"});
        if (v != null) return v;
        Object f = getFieldValueSafe(item, new String[]{"date"});
        return f != null ? f.toString() : "Today";
    }

    private long getCreatedAtSafe(ExpenseItem item) {
        try {
            return item.getCreatedAt();
        } catch (Throwable ignored) {
            Object f = getFieldValueSafe(item, new String[]{"createdAt", "timestamp"});
            if (f instanceof Number) return ((Number) f).longValue();
            return System.currentTimeMillis();
        }
    }

    private String invokeStringGetter(Object target, String[] names) {
        if (target == null) return null;
        for (String name : names) {
            try {
                Method m = target.getClass().getMethod(name);
                Object res = m.invoke(target);
                if (res != null) return res.toString();
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private Object getFieldValueSafe(Object target, String[] names) {
        if (target == null) return null;
        for (String name : names) {
            try {
                Field f = target.getClass().getDeclaredField(name);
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