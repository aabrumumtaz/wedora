package com.example.wedora;

import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.Locale;

public class InvitationActivity extends AppCompatActivity {

    private EditText etBrideName, etGroomName, etInviteEvent, etInviteDate, etInviteTime, etInviteVenue, etInviteMessage;
    private TextView tvCardHeader, tvCardCouple, tvCardEvent, tvCardDateTime, tvCardVenue, tvCardBlessing;
    private MaterialCardView cardInvitePreview;
    private LinearLayout layoutInviteCanvas;
    private MaterialButton btnTplBurgundy, btnTplMehndi, btnTplWalima, btnPreviewInvite, btnSaveInviteImage, btnShareInvite;
    private ImageButton btnBackInvite;

    private int activeTemplate = 0; // 0 = Burgundy, 1 = Mehndi, 2 = Walima

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_invitation);

        btnBackInvite = findViewById(R.id.btnBackInvite);
        etBrideName = findViewById(R.id.etBrideName);
        etGroomName = findViewById(R.id.etGroomName);
        etInviteEvent = findViewById(R.id.etInviteEvent);
        etInviteDate = findViewById(R.id.etInviteDate);
        etInviteTime = findViewById(R.id.etInviteTime);
        etInviteVenue = findViewById(R.id.etInviteVenue);
        etInviteMessage = findViewById(R.id.etInviteMessage);

        tvCardHeader = findViewById(R.id.tvCardHeader);
        tvCardCouple = findViewById(R.id.tvCardCouple);
        tvCardEvent = findViewById(R.id.tvCardEvent);
        tvCardDateTime = findViewById(R.id.tvCardDateTime);
        tvCardVenue = findViewById(R.id.tvCardVenue);
        tvCardBlessing = findViewById(R.id.tvCardBlessing);

        cardInvitePreview = findViewById(R.id.cardInvitePreview);
        layoutInviteCanvas = findViewById(R.id.layoutInviteCanvas);

        btnTplBurgundy = findViewById(R.id.btnTplBurgundy);
        btnTplMehndi = findViewById(R.id.btnTplMehndi);
        btnTplWalima = findViewById(R.id.btnTplWalima);
        btnPreviewInvite = findViewById(R.id.btnPreviewInvite);
        btnSaveInviteImage = findViewById(R.id.btnSaveInviteImage);
        btnShareInvite = findViewById(R.id.btnShareInvite);

        btnBackInvite.setOnClickListener(v -> finish());
        btnTplBurgundy.setOnClickListener(v -> applyTemplate(0));
        btnTplMehndi.setOnClickListener(v -> applyTemplate(1));
        btnTplWalima.setOnClickListener(v -> applyTemplate(2));
        btnPreviewInvite.setOnClickListener(v -> refreshCardPreview());

        btnSaveInviteImage.setOnClickListener(v -> {
            refreshCardPreview();
            saveCardToGallery();
        });

        btnShareInvite.setOnClickListener(v -> {
            refreshCardPreview();
            shareCardImage();
        });

        applyTemplate(0);
        refreshCardPreview();
    }

    private void applyTemplate(int templateIndex) {
        activeTemplate = templateIndex;
        if (templateIndex == 1) {
            // Mehndi Gold theme
            cardInvitePreview.setCardBackgroundColor(Color.parseColor("#2E473B"));
            int gold = Color.parseColor("#E6C67A");
            int cream = Color.parseColor("#FFF9EB");
            tvCardHeader.setTextColor(gold);
            tvCardCouple.setTextColor(cream);
            tvCardEvent.setTextColor(gold);
            tvCardDateTime.setTextColor(cream);
            tvCardVenue.setTextColor(cream);
            tvCardBlessing.setTextColor(cream);
        } else if (templateIndex == 2) {
            // Walima Ivory & Burgundy editorial
            cardInvitePreview.setCardBackgroundColor(Color.parseColor("#F7F1E8"));
            int burgundy = Color.parseColor("#511D2B");
            int gold = Color.parseColor("#9C7A3C");
            tvCardHeader.setTextColor(gold);
            tvCardCouple.setTextColor(burgundy);
            tvCardEvent.setTextColor(gold);
            tvCardDateTime.setTextColor(burgundy);
            tvCardVenue.setTextColor(burgundy);
            tvCardBlessing.setTextColor(burgundy);
        } else {
            // Royal Burgundy & Gold
            cardInvitePreview.setCardBackgroundColor(Color.parseColor("#511D2B"));
            int gold = Color.parseColor("#E6C67A");
            int ivory = Color.parseColor("#F7F1E8");
            tvCardHeader.setTextColor(gold);
            tvCardCouple.setTextColor(ivory);
            tvCardEvent.setTextColor(gold);
            tvCardDateTime.setTextColor(ivory);
            tvCardVenue.setTextColor(ivory);
            tvCardBlessing.setTextColor(ivory);
        }
    }

    private void refreshCardPreview() {
        String bride = etBrideName.getText().toString().trim();
        String groom = etGroomName.getText().toString().trim();
        String ev = etInviteEvent.getText().toString().trim();
        String dt = etInviteDate.getText().toString().trim();
        String tm = etInviteTime.getText().toString().trim();
        String vn = etInviteVenue.getText().toString().trim();
        String msg = etInviteMessage.getText().toString().trim();

        String bText = bride.isEmpty() ? "Bride" : bride;
        String gText = groom.isEmpty() ? "Groom" : groom;
        tvCardCouple.setText(bText + "  &  " + gText);

        tvCardEvent.setText((ev.isEmpty() ? "WEDDING CELEBRATION" : ev).toUpperCase(Locale.ROOT));

        String datePart = dt.isEmpty() ? "Wedding Date" : dt;
        String timePart = tm.isEmpty() ? "" : " • " + tm;
        tvCardDateTime.setText(datePart + timePart);

        tvCardVenue.setText(vn.isEmpty() ? "Royal Banquet Hall, Pakistan" : vn);
        tvCardBlessing.setText(msg.isEmpty()
                ? "With the blessings of Almighty Allah, your presence and prayers will complete our joy."
                : msg);
    }

    private Bitmap renderCardBitmap() {
        View target = layoutInviteCanvas;
        Bitmap bitmap = Bitmap.createBitmap(
                Math.max(1, target.getWidth()),
                Math.max(1, target.getHeight()),
                Bitmap.Config.ARGB_8888
        );
        Canvas canvas = new Canvas(bitmap);
        target.draw(canvas);
        return bitmap;
    }

    private void saveCardToGallery() {
        try {
            Bitmap bitmap = renderCardBitmap();
            String fileName = "Wedora_Invite_" + System.currentTimeMillis() + ".png";

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
                values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
                values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Wedora");

                Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                if (uri != null) {
                    try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                        if (out != null) bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
                    }
                    Toast.makeText(this, "Invitation saved to Gallery (Pictures/Wedora)!", Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            File dir = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "Wedora");
            if (!dir.exists()) dir.mkdirs();
            File file = new File(dir, fileName);
            try (FileOutputStream fos = new FileOutputStream(file)) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            }
            Toast.makeText(this, "Invitation saved!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Save error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void shareCardImage() {
        try {
            Bitmap bitmap = renderCardBitmap();
            File dir = new File(getCacheDir(), "invites");
            if (!dir.exists()) dir.mkdirs();
            File file = new File(dir, "wedora_invite_share.png");
            try (FileOutputStream fos = new FileOutputStream(file)) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            }

            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("image/png");
            shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
            shareIntent.putExtra(Intent.EXTRA_TEXT, tvCardCouple.getText() + " — " + tvCardEvent.getText());
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(shareIntent, "Share Wedding Invitation"));
        } catch (Exception e) {
            Intent textShare = new Intent(Intent.ACTION_SEND);
            textShare.setType("text/plain");
            textShare.putExtra(Intent.EXTRA_TEXT,
                    tvCardCouple.getText() + "\n" + tvCardEvent.getText() + "\n" + tvCardDateTime.getText() + "\n" + tvCardVenue.getText());
            startActivity(Intent.createChooser(textShare, "Share Wedding Invitation"));
        }
    }
}