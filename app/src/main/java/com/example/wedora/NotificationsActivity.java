package com.example.wedora;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class NotificationsActivity extends AppCompatActivity {

    private static final String CHANNEL_ID = "wedora_alerts_channel";
    private static final String CHANNEL_NAME = "Wedora Wedding Alerts";

    private SwitchMaterial swWeddingCountdown, swTaskReminder, swBookingUpdate, swBudgetAlert, swEventReminder;
    private MaterialButton btnTriggerCountdown, btnTriggerTask, btnTriggerBooking, btnTriggerBudget, btnTriggerEvent, btnSendAllEnabled;
    private ImageButton btnBackNotifications;
    private TextView tvNotifPermissionHint;

    private DocumentReference settingsRef;

    private final ActivityResultLauncher<String> requestNotifPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    tvNotifPermissionHint.setText("Notification permission granted. Ready to send alerts.");
                    Toast.makeText(this, "Notifications enabled!", Toast.LENGTH_SHORT).show();
                } else {
                    tvNotifPermissionHint.setText("Permission denied: enable notifications in phone settings if needed.");
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            finish();
            return;
        }

        settingsRef = FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .collection("notification_settings")
                .document("preferences");

        createNotificationChannel();
        requestPermissionIfNeeded();

        btnBackNotifications = findViewById(R.id.btnBackNotifications);
        tvNotifPermissionHint = findViewById(R.id.tvNotifPermissionHint);

        swWeddingCountdown = findViewById(R.id.swWeddingCountdown);
        swTaskReminder = findViewById(R.id.swTaskReminder);
        swBookingUpdate = findViewById(R.id.swBookingUpdate);
        swBudgetAlert = findViewById(R.id.swBudgetAlert);
        swEventReminder = findViewById(R.id.swEventReminder);

        btnTriggerCountdown = findViewById(R.id.btnTriggerCountdown);
        btnTriggerTask = findViewById(R.id.btnTriggerTask);
        btnTriggerBooking = findViewById(R.id.btnTriggerBooking);
        btnTriggerBudget = findViewById(R.id.btnTriggerBudget);
        btnTriggerEvent = findViewById(R.id.btnTriggerEvent);
        btnSendAllEnabled = findViewById(R.id.btnSendAllEnabled);

        btnBackNotifications.setOnClickListener(v -> finish());

        loadSettingsFromFirestore();
        attachSwitchListeners();

        btnTriggerCountdown.setOnClickListener(v -> sendIfEnabled(
                swWeddingCountdown.isChecked(),
                "weddingCountdown",
                1001,
                "Wedding Countdown",
                "Your wedding is in 30 days!"
        ));

        btnTriggerTask.setOnClickListener(v -> sendIfEnabled(
                swTaskReminder.isChecked(),
                "taskReminder",
                1002,
                "Task Reminder",
                "Your bridal dress selection is due tomorrow."
        ));

        btnTriggerBooking.setOnClickListener(v -> sendIfEnabled(
                swBookingUpdate.isChecked(),
                "bookingUpdate",
                1003,
                "Booking Update",
                "Your venue booking is confirmed."
        ));

        btnTriggerBudget.setOnClickListener(v -> sendIfEnabled(
                swBudgetAlert.isChecked(),
                "budgetAlert",
                1004,
                "Budget Alert",
                "You have used 80% of your wedding budget."
        ));

        btnTriggerEvent.setOnClickListener(v -> sendIfEnabled(
                swEventReminder.isChecked(),
                "eventReminder",
                1005,
                "Event Reminder",
                "Your Mehndi event is tomorrow."
        ));

        btnSendAllEnabled.setOnClickListener(v -> triggerAllEnabled());
    }

    private void requestPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestNotifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Wedding countdown, task, booking, budget, and event reminders");
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private void loadSettingsFromFirestore() {
        settingsRef.get().addOnSuccessListener(doc -> {
            if (doc != null && doc.exists()) {
                Boolean c = doc.getBoolean("weddingCountdown");
                Boolean t = doc.getBoolean("taskReminder");
                Boolean b = doc.getBoolean("bookingUpdate");
                Boolean bu = doc.getBoolean("budgetAlert");
                Boolean e = doc.getBoolean("eventReminder");

                swWeddingCountdown.setChecked(c != null ? c : true);
                swTaskReminder.setChecked(t != null ? t : true);
                swBookingUpdate.setChecked(b != null ? b : true);
                swBudgetAlert.setChecked(bu != null ? bu : true);
                swEventReminder.setChecked(e != null ? e : true);
            }
        });
    }

    private void attachSwitchListeners() {
        swWeddingCountdown.setOnCheckedChangeListener((btn, isChecked) -> persistSettings());
        swTaskReminder.setOnCheckedChangeListener((btn, isChecked) -> persistSettings());
        swBookingUpdate.setOnCheckedChangeListener((btn, isChecked) -> persistSettings());
        swBudgetAlert.setOnCheckedChangeListener((btn, isChecked) -> persistSettings());
        swEventReminder.setOnCheckedChangeListener((btn, isChecked) -> persistSettings());
    }

    private void persistSettings() {
        Map<String, Object> map = new HashMap<>();
        map.put("weddingCountdown", swWeddingCountdown.isChecked());
        map.put("taskReminder", swTaskReminder.isChecked());
        map.put("bookingUpdate", swBookingUpdate.isChecked());
        map.put("budgetAlert", swBudgetAlert.isChecked());
        map.put("eventReminder", swEventReminder.isChecked());
        settingsRef.set(map);
    }

    private void triggerAllEnabled() {
        int sent = 0;
        if (swWeddingCountdown.isChecked()) {
            postLocalNotification(1001, "Wedding Countdown", "Your wedding is in 30 days!");
            sent++;
        }
        if (swTaskReminder.isChecked()) {
            postLocalNotification(1002, "Task Reminder", "Your bridal dress selection is due tomorrow.");
            sent++;
        }
        if (swBookingUpdate.isChecked()) {
            postLocalNotification(1003, "Booking Update", "Your venue booking is confirmed.");
            sent++;
        }
        if (swBudgetAlert.isChecked()) {
            postLocalNotification(1004, "Budget Alert", "You have used 80% of your wedding budget.");
            sent++;
        }
        if (swEventReminder.isChecked()) {
            postLocalNotification(1005, "Event Reminder", "Your Mehndi event is tomorrow.");
            sent++;
        }

        if (sent == 0) {
            Toast.makeText(this, "Sab notifications OFF hain—pehle switch ON karein", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, sent + " notification(s) sent!", Toast.LENGTH_SHORT).show();
        }
    }

    private void sendIfEnabled(boolean enabled, String keyName, int notifId, String title, String message) {
        if (!enabled) {
            Toast.makeText(this, title + " OFF hai. Pehle switch ON karein.", Toast.LENGTH_SHORT).show();
            return;
        }
        postLocalNotification(notifId, title, message);
        Toast.makeText(this, title + " notification sent!", Toast.LENGTH_SHORT).show();
    }

    private void postLocalNotification(int notifId, String title, String message) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestNotifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
                return;
            }
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        NotificationManagerCompat.from(this).notify(notifId, builder.build());
    }
}