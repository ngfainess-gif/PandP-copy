package com.Alinani.myapplication;

import android.app.Activity;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import java.util.HashMap;
import java.util.Map;

public class PackageActivity extends AppCompatActivity {
    private TabLayout tabLayout;
    private LinearLayout sendLayout, trackLayout;
    private EditText etSender, etRecipient, etPickup, etDropoff, etWeight, etTrackingNumber;
    private Button btnSend, btnTrack, btnUploadPhoto;
    private ImageView ivPhotoPreview;
    private CircularProgressIndicator progressIndicator;
    private Uri photoUri;
    private TextView tvCostEstimate;
    private ActivityResultLauncher<Intent> photoPickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_package);

        tabLayout = findViewById(R.id.tabLayout);
        sendLayout = findViewById(R.id.sendLayout);
        trackLayout = findViewById(R.id.trackLayout);
        etSender = findViewById(R.id.etSender);
        etRecipient = findViewById(R.id.etRecipient);
        etPickup = findViewById(R.id.etPickup);
        etDropoff = findViewById(R.id.etDropoff);
        etWeight = findViewById(R.id.etWeight);
        etTrackingNumber = findViewById(R.id.etTrackingNumber);
        btnSend = findViewById(R.id.btnSend);
        btnTrack = findViewById(R.id.btnTrack);
        btnUploadPhoto = findViewById(R.id.btnUploadPhoto);
        ivPhotoPreview = findViewById(R.id.ivPhotoPreview);
        progressIndicator = findViewById(R.id.progressIndicator);
        tvCostEstimate = findViewById(R.id.tvCostEstimate);

        // Blue gradient background
        LinearLayout root = findViewById(R.id.rootLayout);
        GradientDrawable gradient = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFF1976D2, 0xFF64B5F6});
        gradient.setCornerRadius(32f);
        root.setBackground(gradient);

        // Tab switching logic
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    sendLayout.setVisibility(View.VISIBLE);
                    trackLayout.setVisibility(View.GONE);
                } else {
                    sendLayout.setVisibility(View.GONE);
                    trackLayout.setVisibility(View.VISIBLE);
                }
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        // Photo picker
        photoPickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        photoUri = result.getData().getData();
                        ivPhotoPreview.setImageURI(photoUri);
                    }
                });
        btnUploadPhoto.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            photoPickerLauncher.launch(intent);
        });

        // Cost estimation
        etWeight.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) estimateCost();
        });

        // Send package
        btnSend.setOnClickListener(v -> sendPackage());
        // Track package
        btnTrack.setOnClickListener(v -> trackPackage());
    }

    private void estimateCost() {
        String weightStr = etWeight.getText().toString();
        if (!TextUtils.isEmpty(weightStr)) {
            try {
                double weight = Double.parseDouble(weightStr);
                double cost = 100 + weight * 20; // Example formula
                tvCostEstimate.setText("Estimated Cost: KES " + cost);
            } catch (NumberFormatException e) {
                tvCostEstimate.setText("Estimated Cost: N/A");
            }
        } else {
            tvCostEstimate.setText("");
        }
    }

    private void sendPackage() {
        String sender = etSender.getText().toString().trim();
        String recipient = etRecipient.getText().toString().trim();
        String pickup = etPickup.getText().toString().trim();
        String dropoff = etDropoff.getText().toString().trim();
        String weightStr = etWeight.getText().toString().trim();
        if (sender.isEmpty() || recipient.isEmpty() || pickup.isEmpty() || dropoff.isEmpty() || weightStr.isEmpty()) {
            Snackbar.make(btnSend, "Please fill all fields.", Snackbar.LENGTH_LONG).show();
            return;
        }
        double weight;
        try {
            weight = Double.parseDouble(weightStr);
        } catch (NumberFormatException e) {
            Snackbar.make(btnSend, "Invalid weight.", Snackbar.LENGTH_LONG).show();
            return;
        }
        progressIndicator.setVisibility(View.VISIBLE);
        btnSend.setEnabled(false);
        // Upload photo if present
        if (photoUri != null) {
            FirebaseStorage.getInstance().getReference("package_photos/")
                    .child(System.currentTimeMillis() + ".jpg")
                    .putFile(photoUri)
                    .addOnSuccessListener(taskSnapshot -> taskSnapshot.getStorage().getDownloadUrl().addOnSuccessListener(uri -> {
                        savePackage(sender, recipient, pickup, dropoff, weight, uri.toString());
                    }))
                    .addOnFailureListener(e -> {
                        progressIndicator.setVisibility(View.GONE);
                        btnSend.setEnabled(true);
                        Snackbar.make(btnSend, "Photo upload failed.", Snackbar.LENGTH_LONG).show();
                    });
        } else {
            savePackage(sender, recipient, pickup, dropoff, weight, null);
        }
    }

    private void savePackage(String sender, String recipient, String pickup, String dropoff, double weight, @Nullable String photoUrl) {
        Map<String, Object> data = new HashMap<>();
        data.put("sender", sender);
        data.put("recipient", recipient);
        data.put("pickup", pickup);
        data.put("dropoff", dropoff);
        data.put("weight", weight);
        data.put("status", "Pending");
        if (photoUrl != null) data.put("photoUrl", photoUrl);
        FirebaseFirestore.getInstance().collection("packages")
                .add(data)
                .addOnSuccessListener(documentReference -> {
                    progressIndicator.setVisibility(View.GONE);
                    btnSend.setEnabled(true);
                    Snackbar.make(btnSend, "Package sent! Tracking ID: " + documentReference.getId(), Snackbar.LENGTH_LONG).show();
                    // Optionally, navigate to tracking screen
                    Intent intent = new Intent(this, PackageTrackingActivity.class);
                    intent.putExtra("packageId", documentReference.getId());
                    startActivity(intent);
                })
                .addOnFailureListener(e -> {
                    progressIndicator.setVisibility(View.GONE);
                    btnSend.setEnabled(true);
                    Snackbar.make(btnSend, "Failed to send package.", Snackbar.LENGTH_LONG).show();
                });
    }

    private void trackPackage() {
        String trackingId = etTrackingNumber.getText().toString().trim();
        if (trackingId.isEmpty()) {
            Snackbar.make(btnTrack, "Enter a tracking number.", Snackbar.LENGTH_LONG).show();
            return;
        }
        progressIndicator.setVisibility(View.VISIBLE);
        btnTrack.setEnabled(false);
        FirebaseFirestore.getInstance().collection("packages").document(trackingId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    progressIndicator.setVisibility(View.GONE);
                    btnTrack.setEnabled(true);
                    if (snapshot.exists()) {
                        Intent intent = new Intent(this, PackageTrackingActivity.class);
                        intent.putExtra("packageId", trackingId);
                        startActivity(intent);
                    } else {
                        Snackbar.make(btnTrack, "Package not found.", Snackbar.LENGTH_LONG).show();
                    }
                })
                .addOnFailureListener(e -> {
                    progressIndicator.setVisibility(View.GONE);
                    btnTrack.setEnabled(true);
                    Snackbar.make(btnTrack, "Error finding package.", Snackbar.LENGTH_LONG).show();
                });
    }
}
