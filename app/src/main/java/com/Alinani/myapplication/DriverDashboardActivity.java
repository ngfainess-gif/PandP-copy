package com.Alinani.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;

public class DriverDashboardActivity extends AppCompatActivity implements com.google.android.gms.maps.OnMapReadyCallback {
    private com.google.android.gms.maps.GoogleMap mMap;
    private CircularProgressIndicator progressIndicator;
    private TextView tvWelcomeDriver, tvTripRoute, tvPassengerCount;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_dashboard);

        tvWelcomeDriver = findViewById(R.id.tvWelcomeDriver);
        tvTripRoute = findViewById(R.id.tvTripRoute);
        tvPassengerCount = findViewById(R.id.tvPassengerCount);
        progressIndicator = findViewById(R.id.progressIndicator);

        findViewById(R.id.btnStartTrip).setOnClickListener(v -> startTrip());
        findViewById(R.id.btnViewPackages).setOnClickListener(v -> viewAssignedPackages());
        findViewById(R.id.btnChatDriver).setOnClickListener(v -> startActivity(new Intent(this, ChatActivity.class)));
        findViewById(R.id.btnLogoutDriver).setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(this, WelcomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
        findViewById(R.id.btnViewHailRequests).setOnClickListener(v -> showHailRequestsList());

        // Show progress while loading
        progressIndicator.setVisibility(View.VISIBLE);

        // Set welcome message
        String userName = "Driver";
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            String email = FirebaseAuth.getInstance().getCurrentUser().getEmail();
            if (email != null && email.contains("@")) {
                userName = email.split("@")[0];
            }
        }
        tvWelcomeDriver.setText("Welcome, " + userName + "!");

        // Load trip info
        String phone = FirebaseAuth.getInstance().getCurrentUser() != null ? FirebaseAuth.getInstance().getCurrentUser().getEmail().split("@")[0] : "";
        com.google.firebase.firestore.FirebaseFirestore db = com.google.firebase.firestore.FirebaseFirestore.getInstance();
        db.collection("trips").whereEqualTo("driverPhone", phone)
                .limit(1)
                .get().addOnSuccessListener(queryDocumentSnapshots -> {
                    progressIndicator.setVisibility(View.GONE);
                    if (!queryDocumentSnapshots.isEmpty()) {
                        DocumentSnapshot doc = queryDocumentSnapshots.getDocuments().get(0);
                        tvTripRoute.setText("From: " + doc.getString("route"));
                        tvPassengerCount.setText("Passengers: " + doc.getLong("passengerCount"));
                    } else {
                        tvTripRoute.setText("From: N/A");
                        tvPassengerCount.setText("Passengers: N/A");
                        Snackbar.make(tvWelcomeDriver, "No current trip found.", Snackbar.LENGTH_SHORT).show();
                    }
                });

        // Initialize Google Map
        androidx.fragment.app.Fragment mapFragment = getSupportFragmentManager().findFragmentById(R.id.mapFragmentDriver);
        if (mapFragment instanceof com.google.android.gms.maps.SupportMapFragment) {
            ((com.google.android.gms.maps.SupportMapFragment) mapFragment).getMapAsync(this);
        }

        // Double-tap to fullscreen map
        findViewById(R.id.cardMap).setOnTouchListener(new android.view.View.OnTouchListener() {
            private long lastTapTime = 0;
            @Override
            public boolean onTouch(View v, android.view.MotionEvent event) {
                if (event.getAction() == android.view.MotionEvent.ACTION_DOWN) {
                    long currentTime = System.currentTimeMillis();
                    if (currentTime - lastTapTime < 300) {
                        // Double-tap detected
                        Intent intent = new Intent(DriverDashboardActivity.this, FullscreenMapActivity.class);
                        startActivity(intent);
                        return true;
                    }
                    lastTapTime = currentTime;
                }
                return false;
            }
        });

        // Listen for new package requests
        listenForPackageRequests();
        // Listen for new bus hail requests
        listenForBusHailRequests();
    }

    private void startTrip() {
        Snackbar.make(tvWelcomeDriver, "Trip started! (Demo)", Snackbar.LENGTH_SHORT).show();
        // TODO: Implement trip start logic
    }

    private void viewAssignedPackages() {
        String phone = FirebaseAuth.getInstance().getCurrentUser() != null ? FirebaseAuth.getInstance().getCurrentUser().getEmail().split("@")[0] : "";
        com.google.firebase.firestore.FirebaseFirestore db = com.google.firebase.firestore.FirebaseFirestore.getInstance();
        db.collection("packages").whereEqualTo("driverPhone", phone)
            .get().addOnSuccessListener(queryDocumentSnapshots -> {
                if (queryDocumentSnapshots.isEmpty()) {
                    Snackbar.make(tvWelcomeDriver, "No packages assigned.", Snackbar.LENGTH_SHORT).show();
                    return;
                }
                java.util.List<String> packageIds = new java.util.ArrayList<>();
                for (DocumentSnapshot doc : queryDocumentSnapshots) {
                    packageIds.add(doc.getString("packageId"));
                }
                String[] idsArray = packageIds.toArray(new String[0]);
                new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Select a Package to Track")
                    .setItems(idsArray, (dialog, which) -> {
                        Intent intent = new Intent(this, PackageTrackingActivity.class);
                        intent.putExtra("packageId", idsArray[which]);
                        startActivity(intent);
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            });
    }

    @Override
    public void onMapReady(com.google.android.gms.maps.GoogleMap googleMap) {
        mMap = googleMap;
        // Example: Show a marker at a sample location (replace with real-time logic)
        com.google.android.gms.maps.model.LatLng busLatLng = new com.google.android.gms.maps.model.LatLng(-15.4167, 28.2833); // Lusaka
        mMap.addMarker(new com.google.android.gms.maps.model.MarkerOptions().position(busLatLng).title("Bus Location"));
        mMap.moveCamera(com.google.android.gms.maps.CameraUpdateFactory.newLatLngZoom(busLatLng, 12f));
        // TODO: Listen for real-time bus updates and update marker
    }

    private void listenForPackageRequests() {
        com.google.firebase.firestore.FirebaseFirestore db = com.google.firebase.firestore.FirebaseFirestore.getInstance();
        db.collection("package_requests")
                .whereEqualTo("status", "pending")
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null || snapshots == null) return;
                    for (com.google.firebase.firestore.DocumentChange dc : snapshots.getDocumentChanges()) {
                        if (dc.getType() == com.google.firebase.firestore.DocumentChange.Type.ADDED) {
                            showRequestDialog(dc.getDocument(), "Package");
                        }
                    }
                });
    }

    private void listenForBusHailRequests() {
        com.google.firebase.firestore.FirebaseFirestore db = com.google.firebase.firestore.FirebaseFirestore.getInstance();
        db.collection("bus_hail_requests")
                .whereEqualTo("status", "pending")
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null || snapshots == null) return;
                    for (com.google.firebase.firestore.DocumentChange dc : snapshots.getDocumentChanges()) {
                        if (dc.getType() == com.google.firebase.firestore.DocumentChange.Type.ADDED) {
                            showRequestDialog(dc.getDocument(), "Bus Hail");
                        }
                    }
                });
    }

    private void showRequestDialog(com.google.firebase.firestore.DocumentSnapshot request, String type) {
        String userId = request.getString("userId");
        String details = type.equals("Package") ? request.getString("packageDetails") : request.getString("pickupLocation");
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(type + " Request")
            .setMessage("From: " + userId + "\nDetails: " + (details != null ? details : "N/A"))
            .setPositiveButton("Accept", (dialog, which) -> respondToRequest(request, true))
            .setNegativeButton("Reject", (dialog, which) -> respondToRequest(request, false))
            .show();
    }

    private void respondToRequest(com.google.firebase.firestore.DocumentSnapshot request, boolean accept) {
        String status = accept ? "accepted" : "rejected";
        String driverId = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser() != null ? com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser().getUid() : "";
        java.util.Map<String, Object> update = new java.util.HashMap<>();
        update.put("status", status);
        update.put("driverId", driverId);
        request.getReference().update(update)
            .addOnSuccessListener(aVoid -> {
                Snackbar.make(tvWelcomeDriver, "Request " + status, Snackbar.LENGTH_SHORT).show();
            })
            .addOnFailureListener(e -> Snackbar.make(tvWelcomeDriver, "Failed to update request.", Snackbar.LENGTH_SHORT).show());
    }

    private void showHailRequestsList() {
        com.google.firebase.firestore.FirebaseFirestore db = com.google.firebase.firestore.FirebaseFirestore.getInstance();
        db.collection("bus_hail_requests")
            .whereEqualTo("status", "pending")
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                if (queryDocumentSnapshots.isEmpty()) {
                    Snackbar.make(tvWelcomeDriver, "No pending hail requests.", Snackbar.LENGTH_SHORT).show();
                    return;
                }
                java.util.List<String> items = new java.util.ArrayList<>();
                java.util.List<com.google.firebase.firestore.DocumentSnapshot> docs = new java.util.ArrayList<>();
                for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots) {
                    String user = doc.getString("userId");
                    String pickup = doc.getString("pickupLocation");
                    items.add("From: " + (user != null ? user : "N/A") + "\nPickup: " + (pickup != null ? pickup : "N/A"));
                    docs.add(doc);
                }
                new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Pending Hail Requests")
                    .setItems(items.toArray(new String[0]), (dialog, which) -> {
                        // On tap, show accept/reject dialog for selected request
                        showRequestDialog(docs.get(which), "Bus Hail");
                    })
                    .setNegativeButton("Close", null)
                    .show();
            });
    }
}
