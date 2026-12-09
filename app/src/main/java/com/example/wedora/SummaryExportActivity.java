package com.example.wedora;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.NumberFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class SummaryExportActivity extends AppCompatActivity {

    private ImageButton btnBackSummary;
    private MaterialButton btnRefreshSummary, btnCopySummary, btnShareSummary, btnSaveSummaryLog;
    private TextView tvGeneratedSummaryText;

    private DocumentReference userRef;
    private String latestSummary = "";

    private int totalTasks = 0;
    private int doneTasks = 0;
    private int totalEvents = 0;
    private int totalGuests = 0;
    private double totalBudget = 0.0;
    private double totalSpent = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_summary_export);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            finish();
            return;
        }

        userRef = FirebaseFirestore.getInstance().collection("users").document(user.getUid());

        btnBackSummary = findViewById(R.id.btnBackSummary);
        btnRefreshSummary = findViewById(R.id.btnRefreshSummary);
        btnCopySummary = findViewById(R.id.btnCopySummary);
        btnShareSummary = findViewById(R.id.btnShareSummary);
        btnSaveSummaryLog = findViewById(R.id.btnSaveSummaryLog);
        tvGeneratedSummaryText = findViewById(R.id.tvGeneratedSummaryText);

        btnBackSummary.setOnClickListener(v -> finish());
        btnRefreshSummary.setOnClickListener(v -> buildSummaryReport());

        btnCopySummary.setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null && !latestSummary.isEmpty()) {
                ClipData clip = ClipData.newPlainText("Wedora Summary", latestSummary);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(this, "Summary copied to clipboard!", Toast.LENGTH_SHORT).show();
            }
        });

        btnShareSummary.setOnClickListener(v -> {
            if (!latestSummary.isEmpty()) {
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Wedora Wedding Checklist & Budget Summary");
                shareIntent.putExtra(Intent.EXTRA_TEXT, latestSummary);
                startActivity(Intent.createChooser(shareIntent, "Share Summary"));
            }
        });

        btnSaveSummaryLog.setOnClickListener(v -> {
            if (latestSummary.isEmpty()) return;
            Map<String, Object> snap = new HashMap<>();
            snap.put("summaryText", latestSummary);
            snap.put("createdAt", System.currentTimeMillis());

            userRef.collection("export_summaries").add(snap)
                    .addOnSuccessListener(ref ->
                            Toast.makeText(this, "Summary snapshot saved!", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Save failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });

        buildSummaryReport();
    }

    private void buildSummaryReport() {
        totalTasks = 0;
        doneTasks = 0;
        totalEvents = 0;
        totalGuests = 0;
        totalBudget = 0.0;
        totalSpent = 0.0;

        userRef.collection("checklist").get().addOnSuccessListener(qs -> {
            totalTasks = qs.size();
            for (DocumentSnapshot d : qs.getDocuments()) {
                if (Boolean.TRUE.equals(d.getBoolean("completed"))) {
                    doneTasks++;
                }
            }
            renderReport();
        });

        userRef.collection("events").get().addOnSuccessListener(qs -> {
            totalEvents = qs.size();
            renderReport();
        });

        userRef.collection("guests").get().addOnSuccessListener(qs -> {
            totalGuests = qs.size();
            renderReport();
        });

        userRef.collection("budget_meta").document("summary").get().addOnSuccessListener(doc -> {
            if (doc != null && doc.exists() && doc.getDouble("totalBudget") != null) {
                totalBudget = doc.getDouble("totalBudget");
            }
            renderReport();
        });

        userRef.collection("expenses").get().addOnSuccessListener(qs -> {
            double sum = 0.0;
            for (DocumentSnapshot d : qs.getDocuments()) {
                Double amt = d.getDouble("amount");
                if (amt != null) sum += amt;
            }
            totalSpent = sum;
            renderReport();
        });
    }

    private void renderReport() {
        double remaining = totalBudget - totalSpent;
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.getDefault());

        latestSummary = "WEDORA WEDDING SUMMARY\n"
                + "------------------------\n"
                + "Events Planned: " + totalEvents + "\n"
                + "Guests Listed: " + totalGuests + "\n"
                + "Checklist Completed: " + doneTasks + "/" + totalTasks + "\n"
                + "Total Budget: PKR " + nf.format(Math.round(totalBudget)) + "\n"
                + "Total Expenses: PKR " + nf.format(Math.round(totalSpent)) + "\n"
                + "Remaining Budget: PKR " + nf.format(Math.round(remaining));

        tvGeneratedSummaryText.setText(latestSummary);
    }
}