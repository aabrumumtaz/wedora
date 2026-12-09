package com.example.wedora;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class ProfileActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseUser currentUser;
    private DocumentReference userRef;

    private ImageView ivProfileAvatar;
    private TextView tvCountdownHeadline, tvCountdownSubEmail, tvHeaderName, tvHeaderEmail, tvEmailBadge;
    private EditText etFullName, etPhone, etCity, etWeddingDate;
    private SwitchMaterial swEventReminders, swPrivacyShield;
    private MaterialButton btnSaveProfile, btnResetPassword, btnLogoutProfile;

    private Uri selectedAvatarUri = null;

    private final ActivityResultLauncher<String[]> pickAvatarLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenMultipleDocuments(), uris -> {
                if (uris != null && !uris.isEmpty()) {
                    Uri uri = uris.get(0);
                    try {
                        getContentResolver().takePersistableUriPermission(
                                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (SecurityException ignored) {
                    }
                    selectedAvatarUri = uri;
                    renderAvatar();
                    if (userRef != null) {
                        Map<String, Object> avatarMap = new HashMap<>();
                        avatarMap.put("avatarUri", uri.toString());
                        userRef.set(avatarMap, SetOptions.merge());
                    }
                    Toast.makeText(this, "Profile photo updated!", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        userRef = FirebaseFirestore.getInstance()
                .collection("users")
                .document(currentUser.getUid());

        buildCleanProfileScreen();
        loadUserData();
    }

    private void buildCleanProfileScreen() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.parseColor("#FAF6F0"));
        scrollView.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(18), dp(18), dp(28));

        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);

        ImageButton btnBack = new ImageButton(this);
        btnBack.setImageResource(android.R.drawable.ic_media_previous);
        btnBack.setBackgroundColor(Color.TRANSPARENT);
        btnBack.setColorFilter(Color.parseColor("#5A1220"));
        btnBack.setOnClickListener(v -> finish());

        LinearLayout titleCol = new LinearLayout(this);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        titleCol.setPadding(dp(8), 0, 0, 0);

        TextView tvEyebrow = new TextView(this);
        tvEyebrow.setText("ACCOUNT & COUNTDOWN");
        tvEyebrow.setTextColor(Color.parseColor("#B88A2D"));
        tvEyebrow.setTextSize(11f);
        tvEyebrow.setTypeface(null, Typeface.BOLD);

        TextView tvPageTitle = new TextView(this);
        tvPageTitle.setText("Profile & Settings");
        tvPageTitle.setTextColor(Color.parseColor("#5A1220"));
        tvPageTitle.setTextSize(22f);
        tvPageTitle.setTypeface(null, Typeface.BOLD);

        titleCol.addView(tvEyebrow);
        titleCol.addView(tvPageTitle);

        topBar.addView(btnBack);
        topBar.addView(titleCol);
        root.addView(topBar);

        GradientDrawable cdBg = new GradientDrawable();
        cdBg.setColor(Color.parseColor("#5A1220"));
        cdBg.setCornerRadius(dp(14));

        LinearLayout countdownCard = new LinearLayout(this);
        countdownCard.setOrientation(LinearLayout.VERTICAL);
        countdownCard.setBackground(cdBg);
        countdownCard.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams cdParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cdParams.topMargin = dp(14);
        countdownCard.setLayoutParams(cdParams);

        TextView tvCdTag = new TextView(this);
        tvCdTag.setText("WEDDING COUNTDOWN");
        tvCdTag.setTextColor(Color.parseColor("#E5C158"));
        tvCdTag.setTextSize(11f);
        tvCdTag.setTypeface(null, Typeface.BOLD);

        tvCountdownHeadline = new TextView(this);
        tvCountdownHeadline.setText("Set Wedding Date");
        tvCountdownHeadline.setTextColor(Color.WHITE);
        tvCountdownHeadline.setTextSize(19f);
        tvCountdownHeadline.setTypeface(null, Typeface.BOLD);
        tvCountdownHeadline.setPadding(0, dp(4), 0, dp(2));

        tvCountdownSubEmail = new TextView(this);
        tvCountdownSubEmail.setText(currentUser.getEmail() != null ? currentUser.getEmail() : "");
        tvCountdownSubEmail.setTextColor(Color.parseColor("#F5E8E8"));
        tvCountdownSubEmail.setTextSize(12f);

        countdownCard.addView(tvCdTag);
        countdownCard.addView(tvCountdownHeadline);
        countdownCard.addView(tvCountdownSubEmail);
        root.addView(countdownCard);

        LinearLayout summaryCard = createWhiteCard();
        LinearLayout summaryRow = new LinearLayout(this);
        summaryRow.setOrientation(LinearLayout.HORIZONTAL);
        summaryRow.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout avatarBox = new LinearLayout(this);
        avatarBox.setOrientation(LinearLayout.VERTICAL);
        avatarBox.setGravity(Gravity.CENTER_HORIZONTAL);

        ivProfileAvatar = new ImageView(this);
        LinearLayout.LayoutParams avParams = new LinearLayout.LayoutParams(dp(72), dp(72));
        ivProfileAvatar.setLayoutParams(avParams);
        ivProfileAvatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
        ivProfileAvatar.setBackgroundColor(Color.parseColor("#F3E8D8"));
        ivProfileAvatar.setImageResource(android.R.drawable.ic_menu_myplaces);

        Button btnPickPhoto = new Button(this);
        btnPickPhoto.setText("+ Photo");
        btnPickPhoto.setTextSize(10f);
        btnPickPhoto.setTextColor(Color.parseColor("#5A1220"));
        btnPickPhoto.setBackgroundColor(Color.parseColor("#F7EFE2"));
        btnPickPhoto.setMinHeight(dp(32));
        btnPickPhoto.setMinimumHeight(dp(32));
        btnPickPhoto.setOnClickListener(v -> pickAvatarLauncher.launch(new String[]{"image/*"}));

        avatarBox.addView(ivProfileAvatar);
        avatarBox.addView(btnPickPhoto);

        LinearLayout infoCol = new LinearLayout(this);
        infoCol.setOrientation(LinearLayout.VERTICAL);
        infoCol.setPadding(dp(12), 0, 0, 0);
        LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        infoCol.setLayoutParams(infoParams);

        tvHeaderName = new TextView(this);
        tvHeaderName.setText("User Name");
        tvHeaderName.setTextColor(Color.parseColor("#221C1D"));
        tvHeaderName.setTextSize(17f);
        tvHeaderName.setTypeface(null, Typeface.BOLD);

        tvHeaderEmail = new TextView(this);
        tvHeaderEmail.setText(currentUser.getEmail() != null ? currentUser.getEmail() : "");
        tvHeaderEmail.setTextColor(Color.parseColor("#6E5C5F"));
        tvHeaderEmail.setTextSize(12f);
        tvHeaderEmail.setPadding(0, dp(2), 0, dp(6));

        LinearLayout badgesRow = new LinearLayout(this);
        badgesRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView tvActiveBadge = new TextView(this);
        tvActiveBadge.setText("Active");
        tvActiveBadge.setTextColor(Color.parseColor("#2E5AAC"));
        tvActiveBadge.setTextSize(11f);
        tvActiveBadge.setTypeface(null, Typeface.BOLD);
        tvActiveBadge.setBackgroundColor(Color.parseColor("#E8F0FE"));
        tvActiveBadge.setPadding(dp(10), dp(4), dp(10), dp(4));

        View gap = new View(this);
        gap.setLayoutParams(new LinearLayout.LayoutParams(dp(8), dp(1)));

        tvEmailBadge = new TextView(this);
        tvEmailBadge.setText(currentUser.isEmailVerified() ? "Email Verified" : "Email Not Verified");
        tvEmailBadge.setTextColor(Color.parseColor("#9C2B54"));
        tvEmailBadge.setTextSize(11f);
        tvEmailBadge.setTypeface(null, Typeface.BOLD);
        tvEmailBadge.setBackgroundColor(Color.parseColor("#FCE8F0"));
        tvEmailBadge.setPadding(dp(10), dp(4), dp(10), dp(4));

        badgesRow.addView(tvActiveBadge);
        badgesRow.addView(gap);
        badgesRow.addView(tvEmailBadge);

        infoCol.addView(tvHeaderName);
        infoCol.addView(tvHeaderEmail);
        infoCol.addView(badgesRow);

        summaryRow.addView(avatarBox);
        summaryRow.addView(infoCol);
        summaryCard.addView(summaryRow);
        root.addView(summaryCard);

        LinearLayout detailsCard = createWhiteCard();

        TextView tvDetailsTag = new TextView(this);
        tvDetailsTag.setText("PERSONAL & WEDDING DETAILS");
        tvDetailsTag.setTextColor(Color.parseColor("#5A1220"));
        tvDetailsTag.setTextSize(12f);
        tvDetailsTag.setTypeface(null, Typeface.BOLD);
        tvDetailsTag.setPadding(0, 0, 0, dp(8));

        TextView tvDisplayLabel = new TextView(this);
        tvDisplayLabel.setText("Display Name");
        tvDisplayLabel.setTextColor(Color.parseColor("#6E5C5F"));
        tvDisplayLabel.setTextSize(12f);

        etFullName = new EditText(this);
        etFullName.setHint("Full Name");
        etFullName.setTextColor(Color.parseColor("#221C1D"));
        etFullName.setTextSize(15f);

        etPhone = new EditText(this);
        etPhone.setHint("Phone Number");
        etPhone.setTextColor(Color.parseColor("#221C1D"));
        etPhone.setTextSize(15f);

        etCity = new EditText(this);
        etCity.setHint("City (e.g. Islamabad / Lahore)");
        etCity.setTextColor(Color.parseColor("#221C1D"));
        etCity.setTextSize(15f);

        etWeddingDate = new EditText(this);
        etWeddingDate.setHint("Wedding Date (dd/MM/yyyy or dd/MM/yy)");
        etWeddingDate.setTextColor(Color.parseColor("#221C1D"));
        etWeddingDate.setTextSize(15f);

        btnSaveProfile = new MaterialButton(this);
        btnSaveProfile.setText("Save Profile & Countdown");
        btnSaveProfile.setBackgroundColor(Color.parseColor("#5A1220"));
        btnSaveProfile.setTextColor(Color.WHITE);
        btnSaveProfile.setCornerRadius(dp(10));
        btnSaveProfile.setMinHeight(dp(48));
        btnSaveProfile.setOnClickListener(v -> saveProfileData());

        detailsCard.addView(tvDetailsTag);
        detailsCard.addView(tvDisplayLabel);
        detailsCard.addView(etFullName);
        detailsCard.addView(etPhone);
        detailsCard.addView(etCity);
        detailsCard.addView(etWeddingDate);
        detailsCard.addView(btnSaveProfile);
        root.addView(detailsCard);

        LinearLayout prefCard = createWhiteCard();

        TextView tvPrefTag = new TextView(this);
        tvPrefTag.setText("PREFERENCES & SECURITY");
        tvPrefTag.setTextColor(Color.parseColor("#5A1220"));
        tvPrefTag.setTextSize(12f);
        tvPrefTag.setTypeface(null, Typeface.BOLD);

        swEventReminders = new SwitchMaterial(this);
        swEventReminders.setText("Event & RSVP Reminders");
        swEventReminders.setChecked(true);
        swEventReminders.setPadding(0, dp(8), 0, dp(4));

        swPrivacyShield = new SwitchMaterial(this);
        swPrivacyShield.setText("Private Guest & Budget Shield");
        swPrivacyShield.setChecked(true);
        swPrivacyShield.setPadding(0, dp(4), 0, dp(12));

        btnResetPassword = new MaterialButton(this);
        btnResetPassword.setText("RESET PASSWORD");
        btnResetPassword.setBackgroundColor(Color.TRANSPARENT);
        btnResetPassword.setTextColor(Color.parseColor("#3B35C3"));
        btnResetPassword.setOnClickListener(v -> showResetPasswordDialog());

        btnLogoutProfile = new MaterialButton(this);
        btnLogoutProfile.setText("LOG OUT");
        btnLogoutProfile.setBackgroundColor(Color.parseColor("#FCE8F0"));
        btnLogoutProfile.setTextColor(Color.parseColor("#9C2B54"));
        btnLogoutProfile.setCornerRadius(dp(8));
        btnLogoutProfile.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        prefCard.addView(tvPrefTag);
        prefCard.addView(swEventReminders);
        prefCard.addView(swPrivacyShield);
        prefCard.addView(btnResetPassword);
        prefCard.addView(btnLogoutProfile);
        root.addView(prefCard);

        scrollView.addView(root);
        setContentView(scrollView);
    }

    private LinearLayout createWhiteCard() {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.WHITE);
        bg.setCornerRadius(dp(14));
        bg.setStroke(dp(1), Color.parseColor("#D4AF37"));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(bg);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(14);
        card.setLayoutParams(params);
        return card;
    }

    private void loadUserData() {
        userRef.get().addOnSuccessListener(doc -> {
            if (doc != null && doc.exists()) {
                String name = doc.getString("fullName");
                String phone = doc.getString("phone");
                String city = doc.getString("city");
                String dateStr = doc.getString("weddingDate");
                String avatarStr = doc.getString("avatarUri");
                Boolean rem = doc.getBoolean("eventReminders");
                Boolean shield = doc.getBoolean("privacyShield");

                if (!TextUtils.isEmpty(name)) {
                    etFullName.setText(name);
                    tvHeaderName.setText(name);
                } else {
                    tvHeaderName.setText("Bride / Host");
                }
                if (!TextUtils.isEmpty(phone)) etPhone.setText(phone);
                if (!TextUtils.isEmpty(city)) etCity.setText(city);
                if (!TextUtils.isEmpty(dateStr)) {
                    etWeddingDate.setText(dateStr);
                    updateCountdownLabel(dateStr);
                } else {
                    tvCountdownHeadline.setText("Set Wedding Date");
                }
                if (!TextUtils.isEmpty(avatarStr)) {
                    selectedAvatarUri = Uri.parse(avatarStr);
                    renderAvatar();
                }
                if (rem != null) swEventReminders.setChecked(rem);
                if (shield != null) swPrivacyShield.setChecked(shield);
            }
        });
    }

    private void saveProfileData() {
        String name = etFullName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String city = etCity.getText().toString().trim();
        String dateStr = etWeddingDate.getText().toString().trim();

        Map<String, Object> map = new HashMap<>();
        map.put("fullName", name);
        map.put("phone", phone);
        map.put("city", city);
        map.put("weddingDate", dateStr);
        map.put("eventReminders", swEventReminders.isChecked());
        map.put("privacyShield", swPrivacyShield.isChecked());
        if (selectedAvatarUri != null) {
            map.put("avatarUri", selectedAvatarUri.toString());
        }

        userRef.set(map, SetOptions.merge())
                .addOnSuccessListener(unused -> {
                    if (!TextUtils.isEmpty(name)) {
                        tvHeaderName.setText(name);
                    }
                    updateCountdownLabel(dateStr);
                    Toast.makeText(this, "Profile & Countdown saved!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> Toast.makeText(
                        this, "Save failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void updateCountdownLabel(String rawDate) {
        if (TextUtils.isEmpty(rawDate)) {
            tvCountdownHeadline.setText("Set Wedding Date");
            return;
        }
        Date target = parseWeddingDateSmart(rawDate.trim());
        if (target == null) {
            tvCountdownHeadline.setText("Date: " + rawDate.trim());
            return;
        }

        long days = calculateDaysUntilWedding(target);

        if (days > 0) {
            tvCountdownHeadline.setText(days + " Days Left (" + rawDate.trim() + ")");
        } else if (days == 0) {
            tvCountdownHeadline.setText("Wedding Is Today! (" + rawDate.trim() + ")");
        } else {
            tvCountdownHeadline.setText("Celebration Date Passed (" + rawDate.trim() + ")");
        }
    }

    private Date parseWeddingDateSmart(String rawInput) {
        if (rawInput == null) return null;
        String cleaned = rawInput.trim();
        if (cleaned.isEmpty()) return null;

        String[] parts = cleaned.split("[/\\-.]");
        if (parts.length == 3) {
            try {
                int day = Integer.parseInt(parts[0].trim());
                int month = Integer.parseInt(parts[1].trim());
                int year = Integer.parseInt(parts[2].trim());

                if (parts[2].trim().length() <= 2) {
                    year = 2000 + year;
                }

                if (month < 1 || month > 12 || day < 1 || day > 31) {
                    return null;
                }

                Calendar cal = Calendar.getInstance();
                cal.setLenient(false);
                cal.set(Calendar.YEAR, year);
                cal.set(Calendar.MONTH, month - 1);
                cal.set(Calendar.DAY_OF_MONTH, day);
                cal.set(Calendar.HOUR_OF_DAY, 0);
                cal.set(Calendar.MINUTE, 0);
                cal.set(Calendar.SECOND, 0);
                cal.set(Calendar.MILLISECOND, 0);
                return cal.getTime();
            } catch (Exception ignored) {
                return null;
            }
        }

        String[] fallbackPatterns = {"dd/MM/yyyy", "dd-MM-yyyy", "yyyy-MM-dd"};
        for (String pattern : fallbackPatterns) {
            SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.getDefault());
            sdf.setLenient(false);
            try {
                Date parsed = sdf.parse(cleaned);
                if (parsed != null) {
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(parsed);
                    cal.set(Calendar.HOUR_OF_DAY, 0);
                    cal.set(Calendar.MINUTE, 0);
                    cal.set(Calendar.SECOND, 0);
                    cal.set(Calendar.MILLISECOND, 0);
                    return cal.getTime();
                }
            } catch (ParseException ignored) {
            }
        }
        return null;
    }

    private long calculateDaysUntilWedding(Date targetMidnightDate) {
        Calendar todayCal = Calendar.getInstance();
        todayCal.set(Calendar.HOUR_OF_DAY, 0);
        todayCal.set(Calendar.MINUTE, 0);
        todayCal.set(Calendar.SECOND, 0);
        todayCal.set(Calendar.MILLISECOND, 0);

        long diffMillis = targetMidnightDate.getTime() - todayCal.getTimeInMillis();
        return TimeUnit.MILLISECONDS.toDays(diffMillis);
    }

    private void renderAvatar() {
        if (ivProfileAvatar != null && selectedAvatarUri != null) {
            ivProfileAvatar.setImageURI(selectedAvatarUri);
        }
    }

    private void showResetPasswordDialog() {
        final EditText etEmailInput = new EditText(this);
        etEmailInput.setHint("Enter your registered email");
        if (currentUser.getEmail() != null) {
            etEmailInput.setText(currentUser.getEmail());
        }

        new AlertDialog.Builder(this)
                .setTitle("Reset Password")
                .setMessage("Enter your email address to receive a password reset link.")
                .setView(etEmailInput)
                .setPositiveButton("Send Reset Link", (dialog, which) -> {
                    String email = etEmailInput.getText().toString().trim();
                    if (TextUtils.isEmpty(email)) {
                        Toast.makeText(this, "Please enter an email address", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    mAuth.sendPasswordResetEmail(email)
                            .addOnSuccessListener(unused -> Toast.makeText(
                                    this, "Password reset link sent to " + email, Toast.LENGTH_LONG).show())
                            .addOnFailureListener(e -> Toast.makeText(
                                    this, "Reset failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}