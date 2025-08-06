package com.Alinani.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestoreException;

public class PackageTrackingActivity extends AppCompatActivity implements OnMapReadyCallback {
    private GoogleMap mMap;
    private String packageId;
    private TextView tvTrackingNumber, tvCurrentStatus, tvEstimatedArrival, tvPackageRoute;
    private CircularProgressIndicator progressIndicator;
    private Marker packageMarker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_package_tracking);

        // Initialize views
        tvTrackingNumber = findViewById(R.id.tvTrackingNumber);
        tvCurrentStatus = findViewById(R.id.tvCurrentStatus);
        tvEstimatedArrival = findViewById(R.id.tvEstimatedArrival);
        tvPackageRoute = findViewById(R.id.tvPackageRoute);
        Button btnCancelTracking = findViewById(R.id.btnCancelTracking);
        progressIndicator = findViewById(R.id.progressIndicator);

        // Show progress while loading
        progressIndicator.setVisibility(View.VISIBLE);

        // Get packageId from intent or selection
        String retrievedPackageId = getIntent().getStringExtra("packageId");
        if (retrievedPackageId == null) {
            packageId = "demoPackageId";
        } else {
            packageId = retrievedPackageId;
        }

        // Firestore: Listen for package status updates
        com.google.firebase.firestore.FirebaseFirestore db = com.google.firebase.firestore.FirebaseFirestore.getInstance();
        db.collection("packages").document(packageId)
                .addSnapshotListener((snapshot, e) -> {
                    progressIndicator.setVisibility(View.GONE);
                    if (e != null) {
                        Snackbar.make(tvTrackingNumber, "Error loading package: " + e.getMessage(), Snackbar.LENGTH_LONG).show();
                        return;
                    }
                    if (snapshot != null && snapshot.exists()) {
                        updatePackageInfo(snapshot);
                    } else {
                        tvCurrentStatus.setText("Status: N/A");
                        tvPackageRoute.setText("Route: N/A");
                        tvEstimatedArrival.setText("ETA: N/A");
                        tvTrackingNumber.setText("Tracking ID: N/A");
                        Snackbar.make(tvTrackingNumber, "Package not found.", Snackbar.LENGTH_LONG).show();
                    }
                });

        // Cancel tracking button
        btnCancelTracking.setOnClickListener(v -> finish());

        // Initialize Google Map
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.mapFragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        // Toolbar setup
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void updatePackageInfo(DocumentSnapshot snapshot) {
        String status = snapshot.getString("status");
        String route = snapshot.getString("route");
        String eta = snapshot.getString("eta");
        String trackingNumber = snapshot.getId();
        tvCurrentStatus.setText("Status: " + (status != null ? status : "N/A"));
        tvPackageRoute.setText("Route: " + (route != null ? route : "N/A"));
        tvEstimatedArrival.setText("ETA: " + (eta != null ? eta : "N/A"));
        tvTrackingNumber.setText("Tracking ID: #" + trackingNumber);
        // Optionally update map marker here if you store location in Firestore
        if (mMap != null && snapshot.contains("location")) {
            Object locObj = snapshot.get("location");
            if (locObj instanceof com.google.firebase.firestore.GeoPoint) {
                com.google.firebase.firestore.GeoPoint geo = (com.google.firebase.firestore.GeoPoint) locObj;
                LatLng newLoc = new LatLng(geo.getLatitude(), geo.getLongitude());
                if (packageMarker == null) {
                    packageMarker = mMap.addMarker(new MarkerOptions().position(newLoc).title("Package Location"));
                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(newLoc, 12f));
                } else {
                    packageMarker.setPosition(newLoc);
                    mMap.animateCamera(CameraUpdateFactory.newLatLng(newLoc));
                }
            }
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        // Example: Show a marker at a sample location (replace with real data from Firestore)
        LatLng packageLocation = new LatLng(-1.2921, 36.8219); // Nairobi as placeholder
        packageMarker = mMap.addMarker(new MarkerOptions().position(packageLocation).title("Package Location"));
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(packageLocation, 12f));
    }
}
