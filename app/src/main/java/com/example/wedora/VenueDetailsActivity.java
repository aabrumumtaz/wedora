package com.example.wedora;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class VenueDetailsActivity extends AppCompatActivity {

    private static class VenueProfile {
        final String id;
        final String name;
        final String category;
        final String location;
        final String capacity;
        final String pricePkr;
        final String facilities;
        final String description;

        VenueProfile(String id, String name, String category, String location, String capacity,
                     String pricePkr, String facilities, String description) {
            this.id = id;
            this.name = name;
            this.category = category;
            this.location = location;
            this.capacity = capacity;
            this.pricePkr = pricePkr;
            this.facilities = facilities;
            this.description = description;
        }
    }

    private ImageButton btnBackVenueDetails;
    private MaterialButton btnVenuePreset1, btnVenuePreset2, btnVenuePreset3;
    private MaterialButton btnPrevPhoto, btnNextPhoto, btnAddVenuePhotos;
    private MaterialButton btnFavouriteVenue, btnBookVenueNow;
    private ImageView ivVenuePhoto;
    private TextView tvPhotoCounter, tvVenueCategoryBadge, tvVenueNameTitle;
    private TextView tvVenueMetaInfo, tvVenueFacilities, tvVenueDescription, tvBookingStatusBanner;

    private DocumentReference userRef;
    private final List<VenueProfile> presets = new ArrayList<>();
    private VenueProfile currentVenue;

    private final List<Uri> photoUris = new ArrayList<>();
    private int currentPhotoIndex = 0;
    private boolean isFavourite = false;

    private final ActivityResultLauncher<String[]> pickImagesLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenMultipleDocuments(), uris -> {
                if (uris != null && !uris.isEmpty()) {
                    for (Uri uri : uris) {
                        try {
                            getContentResolver().takePersistableUriPermission(
                                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        } catch (SecurityException ignored) {
                        }
                        if (!photoUris.contains(uri)) {
                            photoUris.add(uri);
                        }
                    }
                    currentPhotoIndex = photoUris.size() - 1;
                    renderPhotoViewer();
                    saveVenueMediaState();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_venue_details);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            finish();
            return;
        }
        userRef = FirebaseFirestore.getInstance().collection("users").document(user.getUid());

        btnBackVenueDetails = findViewById(R.id.btnBackVenueDetails);
        btnVenuePreset1 = findViewById(R.id.btnVenuePreset1);
        btnVenuePreset2 = findViewById(R.id.btnVenuePreset2);
        btnVenuePreset3 = findViewById(R.id.btnVenuePreset3);
        btnPrevPhoto = findViewById(R.id.btnPrevPhoto);
        btnNextPhoto = findViewById(R.id.btnNextPhoto);
        btnAddVenuePhotos = findViewById(R.id.btnAddVenuePhotos);
        btnFavouriteVenue = findViewById(R.id.btnFavouriteVenue);
        btnBookVenueNow = findViewById(R.id.btnBookVenueNow);

        ivVenuePhoto = findViewById(R.id.ivVenuePhoto);
        tvPhotoCounter = findViewById(R.id.tvPhotoCounter);
        tvVenueCategoryBadge = findViewById(R.id.tvVenueCategoryBadge);
        tvVenueNameTitle = findViewById(R.id.tvVenueNameTitle);
        tvVenueMetaInfo = findViewById(R.id.tvVenueMetaInfo);
        tvVenueFacilities = findViewById(R.id.tvVenueFacilities);
        tvVenueDescription = findViewById(R.id.tvVenueDescription);
        tvBookingStatusBanner = findViewById(R.id.tvBookingStatusBanner);

        setupPresets();
        selectVenue(presets.get(0));

        btnBackVenueDetails.setOnClickListener(v -> finish());
        btnVenuePreset1.setOnClickListener(v -> selectVenue(presets.get(0)));
        btnVenuePreset2.setOnClickListener(v -> selectVenue(presets.get(1)));
        btnVenuePreset3.setOnClickListener(v -> selectVenue(presets.get(2)));

        btnPrevPhoto.setOnClickListener(v -> {
            if (!photoUris.isEmpty()) {
                currentPhotoIndex = (currentPhotoIndex - 1 + photoUris.size()) % photoUris.size();
                renderPhotoViewer();
            }
        });

        btnNextPhoto.setOnClickListener(v -> {
            if (!photoUris.isEmpty()) {
                currentPhotoIndex = (currentPhotoIndex + 1) % photoUris.size();
                renderPhotoViewer();
            }
        });

        btnAddVenuePhotos.setOnClickListener(v ->
                pickImagesLauncher.launch(new String[]{"image/*"}));

        btnFavouriteVenue.setOnClickListener(v -> toggleFavourite());
        btnBookVenueNow.setOnClickListener(v -> showBookingDialog());
    }

    private void setupPresets() {
        presets.clear();
        presets.add(new VenueProfile(
                "royal_palace_marquee",
                "Royal Palace Marquee",
                "Banquet",
                "Gulberg, Lahore",
                "500 Guests",
                "PKR 250,000 onwards",
                "Valet Parking, Bridal Suite, Standby Generator, In-House Catering",
                "Grand heritage marquee with chandelier lighting, spacious courtyard, and royal wedding hospitality."
        ));
        presets.add(new VenueProfile(
                "emerald_garden_lawn",
                "Emerald Heritage Lawn",
                "Lawn",
                "F-7 / Margalla Road, Islamabad",
                "650 Guests",
                "PKR 320,000 onwards",
                "Open Garden Stage, Floral Pergola, Valet Service, Sound & Lighting",
                "Lush outdoor wedding lawn ideal for Mehndi and Baraat evenings under starlit skies."
        ));
        presets.add(new VenueProfile(
                "noor_mahal_hall",
                "Noor Mahal Banquet Hall",
                "Wedding Hall",
                "Clifton, Karachi",
                "400 Guests",
                "PKR 280,000 onwards",
                "Central Air Conditioning, VIP Lounge, Stage Decor, Bridal Dressing Room",
                "Elegant indoor wedding hall with classic gold-and-ivory decor and dedicated event staff."
        ));
    }

    private void selectVenue(VenueProfile profile) {
        this.currentVenue = profile;
        tvVenueCategoryBadge.setText(profile.category.toUpperCase(Locale.getDefault()));
        tvVenueNameTitle.setText(profile.name);
        tvVenueMetaInfo.setText("Location: " + profile.location
                + "\nCapacity: " + profile.capacity
                + "\nPrice: " + profile.pricePkr);
        tvVenueFacilities.setText("Facilities: " + profile.facilities);
        tvVenueDescription.setText(profile.description);

        photoUris.clear();
        currentPhotoIndex = 0;
        isFavourite = false;
        renderFavouriteButton();
        renderPhotoViewer();
        loadVenueStateFromFirestore();
    }

    private void loadVenueStateFromFirestore() {
        if (currentVenue == null) return;

        userRef.collection("favourite_venues").document(currentVenue.id).get()
                .addOnSuccessListener(doc -> {
                    isFavourite = doc != null && doc.exists() && Boolean.TRUE.equals(doc.getBoolean("favourite"));
                    renderFavouriteButton();
                });

        userRef.collection("venue_media").document(currentVenue.id).get()
                .addOnSuccessListener(doc -> {
                    if (doc != null && doc.exists()) {
                        Object raw = doc.get("photoUris");
                        if (raw instanceof List<?>) {
                            photoUris.clear();
                            for (Object o : (List<?>) raw) {
                                if (o != null) {
                                    photoUris.add(Uri.parse(o.toString()));
                                }
                            }
                            currentPhotoIndex = 0;
                            renderPhotoViewer();
                        }
                    }
                });
    }

    private void renderPhotoViewer() {
        if (photoUris.isEmpty()) {
            ivVenuePhoto.setImageResource(android.R.drawable.ic_menu_gallery);
            tvPhotoCounter.setText("Default Preview • Tap '+ Photos' to add gallery images");
        } else {
            Uri uri = photoUris.get(currentPhotoIndex);
            ivVenuePhoto.setImageURI(uri);
            tvPhotoCounter.setText("Photo " + (currentPhotoIndex + 1) + " of " + photoUris.size());
        }
    }

    private void saveVenueMediaState() {
        if (currentVenue == null) return;
        List<String> uriStrings = new ArrayList<>();
        for (Uri u : photoUris) {
            uriStrings.add(u.toString());
        }
        Map<String, Object> data = new HashMap<>();
        data.put("venueId", currentVenue.id);
        data.put("venueName", currentVenue.name);
        data.put("photoUris", uriStrings);

        userRef.collection("venue_media").document(currentVenue.id).set(data);
    }

    private void toggleFavourite() {
        if (currentVenue == null) return;
        isFavourite = !isFavourite;
        renderFavouriteButton();

        Map<String, Object> favMap = new HashMap<>();
        favMap.put("venueId", currentVenue.id);
        favMap.put("venueName", currentVenue.name);
        favMap.put("category", currentVenue.category);
        favMap.put("location", currentVenue.location);
        favMap.put("pricePkr", currentVenue.pricePkr);
        favMap.put("favourite", isFavourite);

        userRef.collection("favourite_venues").document(currentVenue.id).set(favMap)
                .addOnSuccessListener(unused -> Toast.makeText(
                        this,
                        isFavourite ? "Saved to Favourites!" : "Removed from Favourites",
                        Toast.LENGTH_SHORT).show());
    }

    private void renderFavouriteButton() {
        btnFavouriteVenue.setText(isFavourite ? "♥ Favourited" : "♡ Save Favourite");
    }

    private void showBookingDialog() {
        if (currentVenue == null) return;

        final EditText etEventDate = new EditText(this);
        etEventDate.setHint("Event Date (e.g. 20/12/2026)");

        new AlertDialog.Builder(this)
                .setTitle("Request Booking • " + currentVenue.name)
                .setMessage(currentVenue.pricePkr + " • " + currentVenue.capacity)
                .setView(etEventDate)
                .setPositiveButton("Confirm Request", (dialog, which) -> {
                    String dateStr = etEventDate.getText().toString().trim();
                    if (TextUtils.isEmpty(dateStr)) {
                        dateStr = "Date TBD";
                    }

                    Map<String, Object> req = new HashMap<>();
                    req.put("venueId", currentVenue.id);
                    req.put("venueName", currentVenue.name);
                    req.put("category", currentVenue.category);
                    req.put("location", currentVenue.location);
                    req.put("pricePkr", currentVenue.pricePkr);
                    req.put("eventDate", dateStr);
                    req.put("status", "Requested");
                    req.put("createdAt", System.currentTimeMillis());

                    String finalDateStr = dateStr;
                    userRef.collection("venue_bookings").add(req)
                            .addOnSuccessListener(ref -> {
                                tvBookingStatusBanner.setText("Booking Requested for " + currentVenue.name + " on " + finalDateStr);
                                Toast.makeText(this, "Booking request submitted!", Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e -> Toast.makeText(
                                    this, "Request failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}