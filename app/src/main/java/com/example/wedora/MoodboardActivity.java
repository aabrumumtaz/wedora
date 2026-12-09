package com.example.wedora;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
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

import java.util.ArrayList;
import java.util.List;

public class MoodboardActivity extends AppCompatActivity {

    private RecyclerView rvMoodboard;
    private TextView tvEmptyMoodboard;
    private MaterialButton btnAddMoodPhoto;
    private ImageButton btnBackMoodboard;

    private MoodboardAdapter adapter;
    private final List<MoodboardItem> moodList = new ArrayList<>();
    private CollectionReference moodRef;

    private Uri selectedImageUri;
    private ImageView activePreviewView;

    private final ActivityResultLauncher<String[]> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    try {
                        getContentResolver().takePersistableUriPermission(
                                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (SecurityException ignored) {
                    }
                    selectedImageUri = uri;
                    if (activePreviewView != null) {
                        activePreviewView.setImageURI(uri);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_moodboard);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            finish();
            return;
        }

        moodRef = FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .collection("moodboard");

        rvMoodboard = findViewById(R.id.rvMoodboard);
        tvEmptyMoodboard = findViewById(R.id.tvEmptyMoodboard);
        btnAddMoodPhoto = findViewById(R.id.btnAddMoodPhoto);
        btnBackMoodboard = findViewById(R.id.btnBackMoodboard);

        rvMoodboard.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MoodboardAdapter(moodList, this::deleteMoodItem);
        rvMoodboard.setAdapter(adapter);

        btnBackMoodboard.setOnClickListener(v -> finish());
        btnAddMoodPhoto.setOnClickListener(v -> showAddMoodDialog());

        listenToMoodboard();
    }

    private void listenToMoodboard() {
        moodRef.orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Error loading moodboard: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    moodList.clear();
                    if (value != null) {
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            MoodboardItem item = doc.toObject(MoodboardItem.class);
                            if (item != null) {
                                item.setItemId(doc.getId());
                                moodList.add(item);
                            }
                        }
                    }
                    adapter.notifyDataSetChanged();
                    tvEmptyMoodboard.setVisibility(moodList.isEmpty() ? View.VISIBLE : View.GONE);
                });
    }

    private void showAddMoodDialog() {
        selectedImageUri = null;
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_moodboard, null);
        activePreviewView = view.findViewById(R.id.ivPreviewMood);
        MaterialButton btnPick = view.findViewById(R.id.btnPickGalleryImage);
        EditText etTitle = view.findViewById(R.id.etMoodTitle);
        EditText etCategory = view.findViewById(R.id.etMoodCategory);
        EditText etNotes = view.findViewById(R.id.etMoodNotes);

        btnPick.setOnClickListener(v -> pickImageLauncher.launch(new String[]{"image/*"}));

        new AlertDialog.Builder(this)
                .setTitle("Add Wedding Inspiration Photo")
                .setView(view)
                .setPositiveButton("Save Photo", (dialog, which) -> {
                    String title = etTitle.getText().toString().trim();
                    String category = etCategory.getText().toString().trim();
                    String notes = etNotes.getText().toString().trim();

                    if (TextUtils.isEmpty(title)) {
                        Toast.makeText(this, "Title zaroori hai", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String id = moodRef.document().getId();
                    String uriStr = selectedImageUri != null ? selectedImageUri.toString() : "";
                    MoodboardItem item = new MoodboardItem(
                            id,
                            title,
                            category.isEmpty() ? "INSPO" : category,
                            notes,
                            uriStr,
                            System.currentTimeMillis()
                    );

                    moodRef.document(id).set(item)
                            .addOnSuccessListener(unused ->
                                    Toast.makeText(this, "Moodboard photo saved!", Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteMoodItem(MoodboardItem item) {
        if (item.getItemId() == null) return;
        moodRef.document(item.getItemId()).delete()
                .addOnSuccessListener(unused ->
                        Toast.makeText(this, "Photo removed", Toast.LENGTH_SHORT).show());
    }
}