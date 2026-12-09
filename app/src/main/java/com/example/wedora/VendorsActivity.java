package com.example.wedora;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class VendorsActivity extends AppCompatActivity {

    private static final String PREFS_OFFLINE_VENDORS = "wedora_offline_vendors";
    private static final String KEY_VENDORS_JSON = "vendors_list_json";

    private static class OfflineVendor {
        String id;
        String name;
        String category;
        String contactOrNotes;
        String bookingStatus;
        long createdAt;

        OfflineVendor(String id, String name, String category, String contactOrNotes, String bookingStatus, long createdAt) {
            this.id = id;
            this.name = name;
            this.category = category;
            this.contactOrNotes = contactOrNotes;
            this.bookingStatus = bookingStatus;
            this.createdAt = createdAt;
        }
    }

    private ImageButton btnBackVendors;
    private MaterialButton btnAiMatchVendors, btnAddVendor;
    private TextView tvEmptyVendors;
    private RecyclerView rvVendors;
    private LinearLayout emptyStateActionBox;

    private final List<OfflineVendor> vendorList = new ArrayList<>();
    private OfflineVendorAdapter adapter;
    private CollectionReference vendorsRef;

    private final String[] categories = {
            "Bridal Dresses",
            "Makeup Artist",
            "Photographer",
            "Venue & Marquee",
            "Decor & Floral",
            "Catering"
    };

    private final String[] statuses = {
            "Shortlisted",
            "Confirmed",
            "Booked"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vendors);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            vendorsRef = FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(user.getUid())
                    .collection("vendors");
        }

        btnBackVendors = findViewById(R.id.btnBackVendors);
        btnAiMatchVendors = findViewById(R.id.btnAiMatchVendors);
        btnAddVendor = findViewById(R.id.btnAddVendor);
        tvEmptyVendors = findViewById(R.id.tvEmptyVendors);
        rvVendors = findViewById(R.id.rvVendors);

        rvVendors.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OfflineVendorAdapter();
        rvVendors.setAdapter(adapter);

        setupEmptyStateActionBox();
        loadVendorsOffline();
        syncVendorsFromFirestoreIfAvailable();

        btnBackVendors.setOnClickListener(v -> finish());
        btnAddVendor.setOnClickListener(v -> showAddVendorDialog());
        btnAiMatchVendors.setOnClickListener(v -> showOfflineAiVendorDialog());
    }

    private void setupEmptyStateActionBox() {
        if (tvEmptyVendors == null || !(tvEmptyVendors.getParent() instanceof ViewGroup)) return;
        ViewGroup parent = (ViewGroup) tvEmptyVendors.getParent();
        if (parent.findViewWithTag("wedora_vendors_empty_box") != null) return;

        emptyStateActionBox = new LinearLayout(this);
        emptyStateActionBox.setTag("wedora_vendors_empty_box");
        emptyStateActionBox.setOrientation(LinearLayout.VERTICAL);
        emptyStateActionBox.setGravity(Gravity.CENTER);
        emptyStateActionBox.setPadding(dp(20), dp(20), dp(20), dp(20));

        TextView tvSub = new TextView(this);
        tvSub.setText("No venues or vendors shortlisted yet. Add your own or try AI Vendor Match.");
        tvSub.setTextColor(Color.parseColor("#6E5C5F"));
        tvSub.setTextSize(13f);
        tvSub.setGravity(Gravity.CENTER);

        MaterialButton btnAction = new MaterialButton(this);
        btnAction.setText("+ Add Vendor");
        btnAction.setAllCaps(false);
        btnAction.setTextColor(Color.parseColor("#FAF6F0"));
        btnAction.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#5A1220")));
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btnLp.topMargin = dp(10);
        btnAction.setLayoutParams(btnLp);
        btnAction.setOnClickListener(v -> showAddVendorDialog());

        emptyStateActionBox.addView(tvSub);
        emptyStateActionBox.addView(btnAction);

        int idx = parent.indexOfChild(tvEmptyVendors);
        parent.addView(emptyStateActionBox, idx >= 0 ? idx + 1 : parent.getChildCount());
    }

    private void showOfflineAiVendorDialog() {
        final EditText etCity = new EditText(this);
        etCity.setHint("Enter your city (e.g., Lahore, Islamabad, Karachi)");
        int pad = dp(16);
        etCity.setPadding(pad, pad, pad, pad);

        new AlertDialog.Builder(this)
                .setTitle("AI Vendor Match by City")
                .setMessage("Enter your city to get nearby Bridal Dresses, Makeup Artist, and Photographer suggestions offline:")
                .setView(etCity)
                .setPositiveButton("Find AI Vendors", (dialog, which) -> {
                    String city = etCity.getText() != null ? etCity.getText().toString().trim() : "";
                    if (TextUtils.isEmpty(city)) {
                        city = "Lahore";
                    }

                    clearPreviousAiMatches();

                    List<OfflineWedoraAiEngine.AiVendorSuggestion> suggestions =
                            OfflineWedoraAiEngine.generateOfflineVendorsByCity(city);

                    int addedCount = 0;
                    for (int i = suggestions.size() - 1; i >= 0; i--) {
                        OfflineWedoraAiEngine.AiVendorSuggestion s = suggestions.get(i);
                        OfflineVendor item = new OfflineVendor(
                                UUID.randomUUID().toString(),
                                s.name,
                                s.category,
                                s.specialty + " • Est. " + s.estimatedPrice,
                                "Shortlisted",
                                System.currentTimeMillis() + addedCount
                        );
                        vendorList.add(0, item);
                        saveVendorToFirestoreBackground(item);
                        addedCount++;
                    }

                    saveVendorsOffline();
                    refreshEmptyAndListState();

                    Toast.makeText(this,
                            "Showing " + addedCount + " AI vendor matches for " + city,
                            Toast.LENGTH_LONG).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void clearPreviousAiMatches() {
        List<OfflineVendor> remaining = new ArrayList<>();
        for (OfflineVendor v : vendorList) {
            if (isAiGeneratedVendor(v)) {
                if (vendorsRef != null && v.id != null) {
                    vendorsRef.document(v.id).delete();
                }
            } else {
                remaining.add(v);
            }
        }
        vendorList.clear();
        vendorList.addAll(remaining);
    }

    private boolean isAiGeneratedVendor(OfflineVendor v) {
        if (v == null) return false;
        String notes = v.contactOrNotes != null ? v.contactOrNotes : "";
        return notes.contains(" • Est. ");
    }

    private void showAddVendorDialog() {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(18);
        container.setPadding(pad, pad, pad, pad);

        final EditText etName = new EditText(this);
        etName.setHint("Vendor or Studio Name (e.g., Atelier Meher)");
        container.addView(etName);

        final Spinner spCategory = new Spinner(this);
        spCategory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories));
        LinearLayout.LayoutParams spParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        spParams.topMargin = dp(10);
        spCategory.setLayoutParams(spParams);
        container.addView(spCategory);

        final EditText etNotes = new EditText(this);
        etNotes.setHint("Package, Style, or Contact Notes");
        LinearLayout.LayoutParams notesParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        notesParams.topMargin = dp(10);
        etNotes.setLayoutParams(notesParams);
        container.addView(etNotes);

        final Spinner spStatus = new Spinner(this);
        spStatus.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, statuses));
        LinearLayout.LayoutParams stParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stParams.topMargin = dp(10);
        spStatus.setLayoutParams(stParams);
        container.addView(spStatus);

        new AlertDialog.Builder(this)
                .setTitle("Add Venue or Vendor")
                .setView(container)
                .setPositiveButton("Save Vendor", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    if (TextUtils.isEmpty(name)) {
                        Toast.makeText(this, "Please enter a vendor name", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String cat = categories[spCategory.getSelectedItemPosition()];
                    String notes = etNotes.getText().toString().trim();
                    if (TextUtils.isEmpty(notes)) {
                        notes = "Wedding vendor entry";
                    }
                    String status = statuses[spStatus.getSelectedItemPosition()];

                    OfflineVendor newVendor = new OfflineVendor(
                            UUID.randomUUID().toString(),
                            name,
                            cat,
                            notes,
                            status,
                            System.currentTimeMillis()
                    );

                    vendorList.add(0, newVendor);
                    saveVendorsOffline();
                    refreshEmptyAndListState();
                    saveVendorToFirestoreBackground(newVendor);
                    Toast.makeText(this, "Vendor saved", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void cycleVendorStatus(OfflineVendor vendor) {
        if ("Shortlisted".equalsIgnoreCase(vendor.bookingStatus)) {
            vendor.bookingStatus = "Confirmed";
        } else if ("Confirmed".equalsIgnoreCase(vendor.bookingStatus)) {
            vendor.bookingStatus = "Booked";
        } else {
            vendor.bookingStatus = "Shortlisted";
        }
        saveVendorsOffline();
        adapter.notifyDataSetChanged();
        saveVendorToFirestoreBackground(vendor);
    }

    private void deleteVendorAt(int position) {
        if (position < 0 || position >= vendorList.size()) return;
        OfflineVendor removed = vendorList.remove(position);
        saveVendorsOffline();
        refreshEmptyAndListState();
        if (vendorsRef != null && removed.id != null) {
            vendorsRef.document(removed.id).delete();
        }
        Toast.makeText(this, "Vendor removed", Toast.LENGTH_SHORT).show();
    }

    private void saveVendorsOffline() {
        try {
            JSONArray arr = new JSONArray();
            for (OfflineVendor v : vendorList) {
                JSONObject obj = new JSONObject();
                obj.put("id", v.id);
                obj.put("name", v.name);
                obj.put("category", v.category);
                obj.put("contactOrNotes", v.contactOrNotes);
                obj.put("bookingStatus", v.bookingStatus);
                obj.put("createdAt", v.createdAt);
                arr.put(obj);
            }
            SharedPreferences prefs = getSharedPreferences(PREFS_OFFLINE_VENDORS, MODE_PRIVATE);
            prefs.edit().putString(KEY_VENDORS_JSON, arr.toString()).apply();
        } catch (Exception ignored) {
        }
    }

    private void loadVendorsOffline() {
        try {
            SharedPreferences prefs = getSharedPreferences(PREFS_OFFLINE_VENDORS, MODE_PRIVATE);
            String raw = prefs.getString(KEY_VENDORS_JSON, "[]");
            JSONArray arr = new JSONArray(raw);
            vendorList.clear();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                vendorList.add(new OfflineVendor(
                        obj.optString("id", UUID.randomUUID().toString()),
                        obj.optString("name", "Vendor"),
                        obj.optString("category", "Bridal Dresses"),
                        obj.optString("contactOrNotes", ""),
                        obj.optString("bookingStatus", "Shortlisted"),
                        obj.optLong("createdAt", System.currentTimeMillis())
                ));
            }
            refreshEmptyAndListState();
        } catch (Exception ignored) {
            refreshEmptyAndListState();
        }
    }

    private void saveVendorToFirestoreBackground(OfflineVendor v) {
        if (vendorsRef == null || v.id == null) return;
        Map<String, Object> data = new HashMap<>();
        data.put("name", v.name);
        data.put("category", v.category);
        data.put("contactOrNotes", v.contactOrNotes);
        data.put("bookingStatus", v.bookingStatus);
        data.put("createdAt", v.createdAt);
        vendorsRef.document(v.id).set(data);
    }

    private void syncVendorsFromFirestoreIfAvailable() {
        if (vendorsRef == null) return;
        vendorsRef.orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(qs -> {
                    if (qs == null) return;

                    if (vendorList.isEmpty() && !qs.isEmpty()) {
                        for (DocumentSnapshot doc : qs.getDocuments()) {
                            String id = doc.getId();
                            String name = doc.getString("name");
                            if (name == null || name.trim().isEmpty()) continue;
                            String cat = doc.getString("category");
                            String notes = doc.getString("contactOrNotes");
                            String status = doc.getString("bookingStatus");
                            if (status == null) status = doc.getString("status");
                            Long created = doc.getLong("createdAt");

                            vendorList.add(new OfflineVendor(
                                    id,
                                    name,
                                    cat != null ? cat : "Bridal Dresses",
                                    notes != null ? notes : "",
                                    status != null ? status : "Shortlisted",
                                    created != null ? created : System.currentTimeMillis()
                            ));
                        }
                        saveVendorsOffline();
                        refreshEmptyAndListState();
                        return;
                    }

                    List<String> activeIds = new ArrayList<>();
                    for (OfflineVendor v : vendorList) {
                        if (v.id != null) activeIds.add(v.id);
                    }
                    for (DocumentSnapshot doc : qs.getDocuments()) {
                        if (!activeIds.contains(doc.getId())) {
                            vendorsRef.document(doc.getId()).delete();
                        }
                    }
                });
    }

    private void refreshEmptyAndListState() {
        boolean isEmpty = vendorList.isEmpty();
        if (tvEmptyVendors != null) {
            tvEmptyVendors.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        }
        if (emptyStateActionBox != null) {
            emptyStateActionBox.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        }
        if (rvVendors != null) {
            rvVendors.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        }
        adapter.notifyDataSetChanged();
    }

    private int dp(int val) {
        return Math.round(val * getResources().getDisplayMetrics().density);
    }

    private class OfflineVendorAdapter extends RecyclerView.Adapter<OfflineVendorAdapter.ViewHolder> {

        class ViewHolder extends RecyclerView.ViewHolder {
            final TextView tvName, tvCategory, tvNotes, tvStatus, tvDelete;

            ViewHolder(MaterialCardView card) {
                super(card);
                LinearLayout root = (LinearLayout) card.getChildAt(0);
                LinearLayout topRow = (LinearLayout) root.getChildAt(0);
                tvName = (TextView) topRow.getChildAt(0);
                tvStatus = (TextView) topRow.getChildAt(1);
                tvCategory = (TextView) root.getChildAt(1);
                tvNotes = (TextView) root.getChildAt(2);
                tvDelete = (TextView) root.getChildAt(3);
            }
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            MaterialCardView card = new MaterialCardView(parent.getContext());
            card.setCardBackgroundColor(Color.WHITE);
            card.setRadius(dp(14));
            card.setCardElevation(3f);
            RecyclerView.LayoutParams params = new RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.bottomMargin = dp(10);
            card.setLayoutParams(params);

            LinearLayout root = new LinearLayout(parent.getContext());
            root.setOrientation(LinearLayout.VERTICAL);
            root.setPadding(dp(14), dp(12), dp(14), dp(12));

            LinearLayout topRow = new LinearLayout(parent.getContext());
            topRow.setOrientation(LinearLayout.HORIZONTAL);
            topRow.setGravity(Gravity.CENTER_VERTICAL);

            TextView tvName = new TextView(parent.getContext());
            LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            tvName.setLayoutParams(nameLp);
            tvName.setTextColor(Color.parseColor("#5A1220"));
            tvName.setTextSize(16f);
            tvName.setTypeface(null, Typeface.BOLD);

            TextView tvStatus = new TextView(parent.getContext());
            tvStatus.setTextColor(Color.parseColor("#9C6B19"));
            tvStatus.setBackgroundColor(Color.parseColor("#FFF4DE"));
            tvStatus.setPadding(dp(10), dp(4), dp(10), dp(4));
            tvStatus.setTextSize(12f);
            tvStatus.setTypeface(null, Typeface.BOLD);

            topRow.addView(tvName);
            topRow.addView(tvStatus);

            TextView tvCategory = new TextView(parent.getContext());
            tvCategory.setTextColor(Color.parseColor("#9C6B19"));
            tvCategory.setTextSize(12f);
            tvCategory.setTypeface(null, Typeface.BOLD);
            tvCategory.setPadding(0, dp(4), 0, 0);

            TextView tvNotes = new TextView(parent.getContext());
            tvNotes.setTextColor(Color.parseColor("#554649"));
            tvNotes.setTextSize(13f);
            tvNotes.setPadding(0, dp(4), 0, 0);

            TextView tvDelete = new TextView(parent.getContext());
            tvDelete.setText("Remove");
            tvDelete.setTextColor(Color.parseColor("#8B1E3F"));
            tvDelete.setTextSize(12f);
            tvDelete.setTypeface(null, Typeface.BOLD);
            tvDelete.setPadding(0, dp(8), 0, 0);

            root.addView(topRow);
            root.addView(tvCategory);
            root.addView(tvNotes);
            root.addView(tvDelete);
            card.addView(root);

            return new ViewHolder(card);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            OfflineVendor item = vendorList.get(position);
            holder.tvName.setText(item.name);
            holder.tvCategory.setText(item.category);
            holder.tvNotes.setText(item.contactOrNotes);
            holder.tvStatus.setText(item.bookingStatus + " ↻");

            holder.tvStatus.setOnClickListener(v -> cycleVendorStatus(item));
            holder.tvDelete.setOnClickListener(v -> deleteVendorAt(holder.getAdapterPosition()));
        }

        @Override
        public int getItemCount() {
            return vendorList.size();
        }
    }
}