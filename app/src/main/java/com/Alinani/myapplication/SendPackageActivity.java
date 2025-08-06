package com.Alinani.myapplication;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.textfield.TextInputLayout;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.UUID;

public class SendPackageActivity extends AppCompatActivity {
    private CircularProgressIndicator progressIndicator;
    private TextInputLayout tilRecipientPhone, tilPackageDescription, tilPickupLocation, tilDropoffLocation;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_send_package);

        tilRecipientPhone = findViewById(R.id.tilRecipientPhone);
        tilPackageDescription = findViewById(R.id.tilPackageDescription);
        tilPickupLocation = findViewById(R.id.tilPickupLocation);
        tilDropoffLocation = findViewById(R.id.tilDropoffLocation);
        EditText etRecipientPhone = findViewById(R.id.etRecipientPhone);
        EditText etPackageDescription = findViewById(R.id.etPackageDescription);
        EditText etPickupLocation = findViewById(R.id.etPickupLocation);
        EditText etDropoffLocation = findViewById(R.id.etDropoffLocation);
        progressIndicator = findViewById(R.id.progressIndicator);
        Button btnSendPackageConfirm = findViewById(R.id.btnSendPackageConfirm);
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        btnSendPackageConfirm.setOnClickListener(v -> {
            tilRecipientPhone.setError(null);
            tilPackageDescription.setError(null);
            tilPickupLocation.setError(null);
            tilDropoffLocation.setError(null);
            String recipientPhone = etRecipientPhone.getText().toString().trim();
            String description = etPackageDescription.getText().toString().trim();
            String pickup = etPickupLocation.getText().toString().trim();
            String dropoff = etDropoffLocation.getText().toString().trim();
            String senderPhone = FirebaseAuth.getInstance().getCurrentUser().getEmail().split("@")[0];
            boolean valid = true;
            if (TextUtils.isEmpty(recipientPhone)) {
                tilRecipientPhone.setError("Required");
                valid = false;
            } else if (!recipientPhone.matches("^\\d{10,13}$")) {
                tilRecipientPhone.setError("Phone must be 10-13 digits");
                valid = false;
            }
            if (description.length() > 100) {
                tilPackageDescription.setError("Max 100 characters");
                valid = false;
            }
            if (pickup.length() > 50) {
                tilPickupLocation.setError("Max 50 characters");
                valid = false;
            }
            if (dropoff.length() > 50) {
                tilDropoffLocation.setError("Max 50 characters");
                valid = false;
            }
            if (TextUtils.isEmpty(description)) {
                tilPackageDescription.setError("Required");
                valid = false;
            }
            if (TextUtils.isEmpty(pickup)) {
                tilPickupLocation.setError("Required");
                valid = false;
            }
            if (TextUtils.isEmpty(dropoff)) {
                tilDropoffLocation.setError("Required");
                valid = false;
            }
            if (!valid) return;
            progressIndicator.setVisibility(View.VISIBLE);
            String packageId = UUID.randomUUID().toString();
            HashMap<String, Object> pkg = new HashMap<>();
            pkg.put("packageId", packageId);
            pkg.put("senderPhone", senderPhone);
            pkg.put("recipientPhone", recipientPhone);
            pkg.put("description", description);
            pkg.put("pickupLocation", pickup);
            pkg.put("dropoffLocation", dropoff);
            pkg.put("status", "Pending Pickup");
            pkg.put("createdAt", System.currentTimeMillis());
            FirebaseFirestore.getInstance().collection("packages").document(packageId)
                .set(pkg)
                .addOnSuccessListener(aVoid -> {
                    progressIndicator.setVisibility(View.GONE);
                    Snackbar.make(btnSendPackageConfirm, "Package sent successfully!", Snackbar.LENGTH_LONG).show();
                    // Immediately launch tracking for this package
                    android.content.Intent intent = new android.content.Intent(this, PackageTrackingActivity.class);
                    intent.putExtra("packageId", packageId);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressIndicator.setVisibility(View.GONE);
                    Snackbar.make(btnSendPackageConfirm, "Failed: " + e.getMessage(), Snackbar.LENGTH_LONG).show();
                });
        });
    }
}
