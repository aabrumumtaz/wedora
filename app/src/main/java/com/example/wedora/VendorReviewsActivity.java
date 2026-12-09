package com.example.wedora;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class VendorReviewsActivity extends AppCompatActivity {

    private ImageButton btnBackReviews;
    private TextView tvAverageRatingSummary, tvReviewsList;
    private EditText etReviewVendorName, etReviewCategory, etReviewComment;
    private RatingBar ratingBarVendor;
    private MaterialButton btnSubmitReview;

    private CollectionReference reviewsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vendor_reviews);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            finish();
            return;
        }

        reviewsRef = FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .collection("vendor_reviews");

        btnBackReviews = findViewById(R.id.btnBackReviews);
        tvAverageRatingSummary = findViewById(R.id.tvAverageRatingSummary);
        tvReviewsList = findViewById(R.id.tvReviewsList);
        etReviewVendorName = findViewById(R.id.etReviewVendorName);
        etReviewCategory = findViewById(R.id.etReviewCategory);
        etReviewComment = findViewById(R.id.etReviewComment);
        ratingBarVendor = findViewById(R.id.ratingBarVendor);
        btnSubmitReview = findViewById(R.id.btnSubmitReview);

        btnBackReviews.setOnClickListener(v -> finish());
        btnSubmitReview.setOnClickListener(v -> saveVendorReview());

        loadVendorReviews();
    }

    private void saveVendorReview() {
        String vendorName = etReviewVendorName.getText().toString().trim();
        String category = etReviewCategory.getText().toString().trim();
        String comment = etReviewComment.getText().toString().trim();
        float ratingVal = ratingBarVendor.getRating();

        if (TextUtils.isEmpty(vendorName)) {
            etReviewVendorName.setError("Vendor name required");
            return;
        }
        if (ratingVal <= 0f) {
            ratingVal = 1.0f;
        }

        Map<String, Object> reviewMap = new HashMap<>();
        reviewMap.put("vendorName", vendorName);
        reviewMap.put("category", TextUtils.isEmpty(category) ? "General" : category);
        reviewMap.put("rating", (double) ratingVal);
        reviewMap.put("comment", TextUtils.isEmpty(comment) ? "Great experience" : comment);
        reviewMap.put("timestamp", System.currentTimeMillis());

        reviewsRef.add(reviewMap)
                .addOnSuccessListener(docRef -> {
                    Toast.makeText(this, "Review saved!", Toast.LENGTH_SHORT).show();
                    etReviewVendorName.setText("");
                    etReviewCategory.setText("");
                    etReviewComment.setText("");
                    ratingBarVendor.setRating(5f);
                    loadVendorReviews();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to save review: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void loadVendorReviews() {
        reviewsRef.get().addOnSuccessListener(querySnapshot -> {
            int count = querySnapshot.size();
            double sum = 0.0;
            StringBuilder listBuilder = new StringBuilder();

            for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                String vName = doc.getString("vendorName");
                String cat = doc.getString("category");
                String cmt = doc.getString("comment");
                Double r = doc.getDouble("rating");
                double ratingNum = r != null ? r : 0.0;
                sum += ratingNum;

                if (vName != null) {
                    listBuilder.append("★ ")
                            .append(String.format(Locale.getDefault(), "%.1f", ratingNum))
                            .append("  •  ")
                            .append(vName)
                            .append(" (")
                            .append(cat != null ? cat : "General")
                            .append(")\n")
                            .append(cmt != null ? cmt : "")
                            .append("\n\n");
                }
            }

            if (count == 0) {
                tvAverageRatingSummary.setText("Average Rating: 0.0 / 5.0 (0 Reviews)");
                tvReviewsList.setText("No reviews added yet.");
            } else {
                double avg = sum / count;
                tvAverageRatingSummary.setText(
                        String.format(Locale.getDefault(), "Average Rating: %.1f / 5.0 (%d Reviews)", avg, count)
                );
                tvReviewsList.setText(listBuilder.toString().trim());
            }
        });
    }
}