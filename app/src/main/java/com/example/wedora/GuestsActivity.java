package com.example.wedora;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class GuestsActivity extends AppCompatActivity {

    private static final String PREFS_GUESTS = "wedora_offline_guests";
    private static final String KEY_GUESTS_JSON = "guests_list_json";

    private RecyclerView rvGuests;
    private TextView tvEmptyGuests, tvGuestSummaryMain, tvGuestRsvpBreakdown;
    private MaterialButton btnAddGuest, btnFilterAll, btnFilterMehndi, btnFilterBarat, btnFilterWalima;
    private ImageButton btnBackGuests;

    private final List<GuestItem> allGuests = new ArrayList<>();
    private final List<GuestItem> filteredGuests = new ArrayList<>();
    private GuestAdapter adapter;
    private CollectionReference guestsRef;
    private String selectedEventFilter = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_guests);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            guestsRef = FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(user.getUid())
                    .collection("guests");
        }

        btnBackGuests = findViewById(R.id.btnBackGuests);
        btnAddGuest = findViewById(R.id.btnAddGuest);
        tvGuestSummaryMain = findViewById(R.id.tvGuestSummaryMain);
        tvGuestRsvpBreakdown = findViewById(R.id.tvGuestRsvpBreakdown);
        btnFilterAll = findViewById(R.id.btnFilterAll);
        btnFilterMehndi = findViewById(R.id.btnFilterMehndi);
        btnFilterBarat = findViewById(R.id.btnFilterBarat);
        btnFilterWalima = findViewById(R.id.btnFilterWalima);
        tvEmptyGuests = findViewById(R.id.tvEmptyGuests);
        rvGuests = findViewById(R.id.rvGuests);

        if (rvGuests != null) {
            rvGuests.setLayoutManager(new LinearLayoutManager(this));
            adapter = new GuestAdapter(filteredGuests, new GuestAdapter.OnGuestActionListener() {
                @Override
                public void onRsvpChange(GuestItem guest, String newStatus) {
                    updateGuestRsvp(guest, newStatus);
                }

                @Override
                public void onDeleteGuest(GuestItem guest) {
                    deleteGuest(guest);
                }
            });
            rvGuests.setAdapter(adapter);
        }

        if (btnBackGuests != null) {
            btnBackGuests.setOnClickListener(v -> finish());
        }
        if (btnAddGuest != null) {
            btnAddGuest.setOnClickListener(v -> showAddGuestDialog());
        }
        if (btnFilterAll != null) {
            btnFilterAll.setOnClickListener(v -> applyEventFilter("All"));
        }
        if (btnFilterMehndi != null) {
            btnFilterMehndi.setOnClickListener(v -> applyEventFilter("Mehndi"));
        }
        if (btnFilterBarat != null) {
            btnFilterBarat.setOnClickListener(v -> applyEventFilter("Barat"));
        }
        if (btnFilterWalima != null) {
            btnFilterWalima.setOnClickListener(v -> applyEventFilter("Walima"));
        }

        readGuestsOffline();
        syncGuestsFromFirestore();
    }

    private void applyEventFilter(String filter) {
        selectedEventFilter = filter != null ? filter : "All";
        refreshUi();
    }

    // READ
    private void readGuestsOffline() {
        allGuests.clear();
        SharedPreferences prefs = getSharedPreferences(PREFS_GUESTS, MODE_PRIVATE);
        try {
            JSONArray arr = new JSONArray(prefs.getString(KEY_GUESTS_JSON, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.optJSONObject(i);
                if (obj == null) continue;
                String name = obj.optString("name", "").trim();
                if (name.isEmpty()) continue;

                allGuests.add(createGuestItemSafe(
                        obj.optString("id", UUID.randomUUID().toString()),
                        name,
                        obj.optString("phone", ""),
                        obj.optString("assignedEvent", obj.optString("event", "All Events")),
                        obj.optString("guestType", obj.optString("type", "Family")),
                        obj.optString("rsvpStatus", obj.optString("rsvp", "Pending")),
                        obj.optLong("createdAt", System.currentTimeMillis())
                ));
            }
        } catch (Exception ignored) {
        }
        refreshUi();
    }

    private void saveGuestsOffline() {
        try {
            JSONArray arr = new JSONArray();
            for (GuestItem g : allGuests) {
                if (g == null) continue;
                JSONObject obj = new JSONObject();
                obj.put("id", getIdSafe(g));
                obj.put("name", getNameSafe(g));
                obj.put("phone", getPhoneSafe(g));
                obj.put("assignedEvent", getAssignedEventSafe(g));
                obj.put("guestType", getGuestTypeSafe(g));
                obj.put("rsvpStatus", getRsvpStatusSafe(g));
                obj.put("createdAt", getCreatedAtSafe(g));
                arr.put(obj);
            }
            getSharedPreferences(PREFS_GUESTS, MODE_PRIVATE)
                    .edit()
                    .putString(KEY_GUESTS_JSON, arr.toString())
                    .apply();
        } catch (Exception ignored) {
        }
    }

    private void syncGuestsFromFirestore() {
        if (guestsRef == null) return;
        guestsRef.orderBy("createdAt", Query.Direction.ASCENDING)
                .get()
                .addOnSuccessListener(qs -> {
                    if (qs == null) return;
                    List<GuestItem> synced = new ArrayList<>();
                    Set<String> seenIds = new HashSet<>();

                    for (DocumentSnapshot doc : qs.getDocuments()) {
                        String id = doc.getId();
                        if (seenIds.contains(id)) continue;
                        seenIds.add(id);

                        String name = doc.getString("name");
                        if (name == null || name.trim().isEmpty()) continue;

                        String phone = doc.getString("phone");
                        String assignedEvent = doc.getString("assignedEvent");
                        if (assignedEvent == null || assignedEvent.trim().isEmpty()) {
                            assignedEvent = doc.getString("event");
                        }
                        String guestType = doc.getString("guestType");
                        if (guestType == null || guestType.trim().isEmpty()) {
                            guestType = doc.getString("type");
                        }
                        String rsvp = doc.getString("rsvpStatus");
                        if (rsvp == null || rsvp.trim().isEmpty()) {
                            rsvp = doc.getString("rsvp");
                        }
                        Long createdAt = doc.getLong("createdAt");

                        synced.add(createGuestItemSafe(
                                id,
                                name.trim(),
                                phone != null ? phone.trim() : "",
                                (assignedEvent != null && !assignedEvent.trim().isEmpty()) ? assignedEvent.trim() : "All Events",
                                (guestType != null && !guestType.trim().isEmpty()) ? guestType.trim() : "Family",
                                (rsvp != null && !rsvp.trim().isEmpty()) ? rsvp.trim() : "Pending",
                                createdAt != null ? createdAt : System.currentTimeMillis()
                        ));
                    }

                    if (!synced.isEmpty()) {
                        allGuests.clear();
                        allGuests.addAll(synced);
                        saveGuestsOffline();
                        refreshUi();
                    }
                });
    }

    // CREATE
    private void showAddGuestDialog() {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(48, 32, 48, 16);

        EditText etName = new EditText(this);
        etName.setHint("Guest Name");

        EditText etPhone = new EditText(this);
        etPhone.setHint("Phone (optional)");
        etPhone.setInputType(android.text.InputType.TYPE_CLASS_PHONE);

        EditText etEvent = new EditText(this);
        etEvent.setHint("Event (Mehndi / Barat / Walima / All Events)");
        if (!"All".equalsIgnoreCase(selectedEventFilter)) {
            etEvent.setText(selectedEventFilter);
        }

        EditText etType = new EditText(this);
        etType.setHint("Type (Family / Friend / VIP)");
        etType.setText("Family");

        container.addView(etName);
        container.addView(etPhone);
        container.addView(etEvent);
        container.addView(etType);

        new AlertDialog.Builder(this)
                .setTitle("Add Guest")
                .setView(container)
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String phone = etPhone.getText().toString().trim();
                    String event = etEvent.getText().toString().trim();
                    String type = etType.getText().toString().trim();

                    if (TextUtils.isEmpty(name)) {
                        Toast.makeText(this, "Guest name enter karein", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String id = UUID.randomUUID().toString();
                    GuestItem item = createGuestItemSafe(
                            id,
                            name,
                            phone,
                            event.isEmpty() ? "All Events" : event,
                            type.isEmpty() ? "Family" : type,
                            "Pending",
                            System.currentTimeMillis()
                    );

                    allGuests.add(0, item);
                    saveGuestsOffline();
                    refreshUi();
                    Toast.makeText(this, "Guest added!", Toast.LENGTH_SHORT).show();

                    if (guestsRef != null) {
                        guestsRef.document(id).set(item)
                                .addOnFailureListener(e ->
                                        Toast.makeText(this, "Saved offline; cloud sync pending", Toast.LENGTH_SHORT).show());
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // UPDATE RSVP
    private void updateGuestRsvp(GuestItem guest, String newStatus) {
        if (guest == null || TextUtils.isEmpty(newStatus)) return;
        setFieldSafe(guest, new String[]{"rsvpStatus", "rsvp", "status"}, newStatus);
        saveGuestsOffline();
        refreshUi();

        String id = getIdSafe(guest);
        if (guestsRef != null && id != null && !id.isEmpty()) {
            Map<String, Object> updates = new HashMap<>();
            updates.put("rsvpStatus", newStatus);
            guestsRef.document(id).set(updates, SetOptions.merge())
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "RSVP updated offline; cloud sync pending", Toast.LENGTH_SHORT).show());
        }
    }

    // DELETE
    private void deleteGuest(GuestItem guest) {
        if (guest == null) return;
        String id = getIdSafe(guest);
        allGuests.remove(guest);
        saveGuestsOffline();
        refreshUi();
        Toast.makeText(this, "Guest deleted", Toast.LENGTH_SHORT).show();

        if (guestsRef != null && id != null && !id.isEmpty()) {
            guestsRef.document(id).delete()
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Deleted locally; cloud sync pending", Toast.LENGTH_SHORT).show());
        }
    }

    private void refreshUi() {
        filteredGuests.clear();
        int accepted = 0;
        int pending = 0;
        int declined = 0;

        for (GuestItem g : allGuests) {
            if (g == null) continue;
            String st = getRsvpStatusSafe(g);
            if ("Accepted".equalsIgnoreCase(st)) accepted++;
            else if ("Declined".equalsIgnoreCase(st)) declined++;
            else pending++;

            if ("All".equalsIgnoreCase(selectedEventFilter)) {
                filteredGuests.add(g);
            } else {
                String ev = getAssignedEventSafe(g);
                if (ev != null && (ev.equalsIgnoreCase(selectedEventFilter) || "All Events".equalsIgnoreCase(ev))) {
                    filteredGuests.add(g);
                }
            }
        }

        if (tvGuestSummaryMain != null) {
            tvGuestSummaryMain.setText("Total Guests: " + allGuests.size());
        }
        if (tvGuestRsvpBreakdown != null) {
            tvGuestRsvpBreakdown.setText("Accepted: " + accepted + "  •  Pending: " + pending + "  •  Declined: " + declined);
        }
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
        boolean isEmpty = filteredGuests.isEmpty();
        if (tvEmptyGuests != null) tvEmptyGuests.setVisibility(isEmpty ? android.view.View.VISIBLE : android.view.View.GONE);
        if (rvGuests != null) rvGuests.setVisibility(isEmpty ? android.view.View.GONE : android.view.View.VISIBLE);
    }

    private GuestItem createGuestItemSafe(String id, String name, String phone, String assignedEvent, String guestType, String rsvpStatus, long createdAt) {
        GuestItem item = null;
        try {
            for (Constructor<?> c : GuestItem.class.getConstructors()) {
                Class<?>[] p = c.getParameterTypes();
                if (p.length == 6 && p[0] == String.class && p[1] == String.class) {
                    item = (GuestItem) c.newInstance(id, name, phone, assignedEvent, guestType, rsvpStatus);
                    break;
                }
                if (p.length == 5 && p[0] == String.class && p[1] == String.class) {
                    item = (GuestItem) c.newInstance(name, phone, assignedEvent, guestType, rsvpStatus);
                    break;
                }
            }
        } catch (Throwable ignored) {
        }

        if (item == null) {
            item = new GuestItem();
        }

        setFieldSafe(item, new String[]{"id", "guestId"}, id);
        setFieldSafe(item, new String[]{"name", "guestName"}, name);
        setFieldSafe(item, new String[]{"phone", "contact", "phoneNumber"}, phone);
        setFieldSafe(item, new String[]{"assignedEvent", "event", "eventName"}, assignedEvent);
        setFieldSafe(item, new String[]{"guestType", "type", "category"}, guestType);
        setFieldSafe(item, new String[]{"rsvpStatus", "rsvp", "status"}, rsvpStatus);
        setFieldSafe(item, new String[]{"createdAt", "timestamp"}, createdAt);
        return item;
    }

    private String getIdSafe(GuestItem item) {
        Object v = getFieldOrGetter(item, new String[]{"id", "guestId"}, new String[]{"getId", "getGuestId"});
        return v != null ? v.toString() : UUID.randomUUID().toString();
    }

    private String getNameSafe(GuestItem item) {
        try {
            return item.getName();
        } catch (Throwable ignored) {
            Object v = getFieldOrGetter(item, new String[]{"name", "guestName"}, new String[]{"getName", "getGuestName"});
            return v != null ? v.toString() : "Guest";
        }
    }

    private String getPhoneSafe(GuestItem item) {
        try {
            return item.getPhone();
        } catch (Throwable ignored) {
            Object v = getFieldOrGetter(item, new String[]{"phone", "contact", "phoneNumber"}, new String[]{"getPhone", "getContact"});
            return v != null ? v.toString() : "";
        }
    }

    private String getAssignedEventSafe(GuestItem item) {
        try {
            return item.getAssignedEvent();
        } catch (Throwable ignored) {
            Object v = getFieldOrGetter(item, new String[]{"assignedEvent", "event", "eventName"}, new String[]{"getEvent", "getEventName"});
            return v != null ? v.toString() : "All Events";
        }
    }

    private String getGuestTypeSafe(GuestItem item) {
        try {
            return item.getGuestType();
        } catch (Throwable ignored) {
            Object v = getFieldOrGetter(item, new String[]{"guestType", "type", "category"}, new String[]{"getType", "getCategory"});
            return v != null ? v.toString() : "Family";
        }
    }

    private String getRsvpStatusSafe(GuestItem item) {
        try {
            return item.getRsvpStatus();
        } catch (Throwable ignored) {
            Object v = getFieldOrGetter(item, new String[]{"rsvpStatus", "rsvp", "status"}, new String[]{"getRsvp", "getStatus"});
            return v != null ? v.toString() : "Pending";
        }
    }

    private long getCreatedAtSafe(GuestItem item) {
        Object v = getFieldOrGetter(item, new String[]{"createdAt", "timestamp"}, new String[]{"getCreatedAt", "getTimestamp"});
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