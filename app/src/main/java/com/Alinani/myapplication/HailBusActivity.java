package com.Alinani.myapplication;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.GeoPoint;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import java.util.HashMap;
import java.util.Map;

public class HailBusActivity extends AppCompatActivity implements OnMapReadyCallback {
    private GoogleMap mMap;
    private TextInputEditText etRoute;
    private MaterialButton btnHailBus;
    private CircularProgressIndicator progressIndicator;
    private LinearLayout rootLayout;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hail_bus);

        rootLayout = findViewById(R.id.rootLayout);
        etRoute = findViewById(R.id.etRoute);
        btnHailBus = findViewById(R.id.btnHailBus);
        progressIndicator = findViewById(R.id.progressIndicator);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        db = FirebaseFirestore.getInstance();

        // Blue gradient background
        GradientDrawable gradient = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFF1976D2, 0xFF64B5F6});
        gradient.setCornerRadius(32f);
        rootLayout.setBackground(gradient);

        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // Initialize Google Map
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.mapFragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        btnHailBus.setOnClickListener(v -> {
            String route = etRoute.getText() != null ? etRoute.getText().toString().trim() : "";
            if (TextUtils.isEmpty(route)) {
                Snackbar.make(btnHailBus, "Please enter your destination or route.", Snackbar.LENGTH_LONG).show();
                return;
            }
            if (route.length() > 50) {
                Snackbar.make(btnHailBus, "Route must be 50 characters or less.", Snackbar.LENGTH_LONG).show();
                return;
            }
            hailBus();
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        loadNearbyBuses();
    }

    private void loadNearbyBuses() {
        progressIndicator.setVisibility(View.VISIBLE);
        db.collection("buses").whereEqualTo("status", "available")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    progressIndicator.setVisibility(View.GONE);
                    mMap.clear();
                    boolean found = false;
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        if (doc.contains("location")) {
                            GeoPoint geo = doc.getGeoPoint("location");
                            LatLng busLoc = new LatLng(geo.getLatitude(), geo.getLongitude());
                            mMap.addMarker(new MarkerOptions()
                                    .position(busLoc)
                                    .title("Bus: " + doc.getString("route"))
                                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));
                            if (!found) {
                                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(busLoc, 13f));
                                found = true;
                            }
                        }
                    }
                    if (!found) {
                        Snackbar.make(rootLayout, "No available buses nearby.", Snackbar.LENGTH_LONG).show();
                    }
                })
                .addOnFailureListener(e -> {
                    progressIndicator.setVisibility(View.GONE);
                    Snackbar.make(rootLayout, "Failed to load buses.", Snackbar.LENGTH_LONG).show();
                });
    }

    private void hailBus() {
        String route = etRoute.getText() != null ? etRoute.getText().toString().trim() : "";
        if (TextUtils.isEmpty(route)) {
            Snackbar.make(btnHailBus, "Please enter your destination or route.", Snackbar.LENGTH_LONG).show();
            return;
        }
        if (route.length() > 50) {
            Snackbar.make(btnHailBus, "Route must be 50 characters or less.", Snackbar.LENGTH_LONG).show();
            return;
        }
        progressIndicator.setVisibility(View.VISIBLE);
        btnHailBus.setEnabled(false);
        // Find an available bus for the route
        db.collection("buses")
                .whereEqualTo("status", "available")
                .whereEqualTo("route", route)
                .limit(1)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        DocumentReference busRef = queryDocumentSnapshots.getDocuments().get(0).getReference();
                        // Create a hail request
                        Map<String, Object> hail = new HashMap<>();
                        hail.put("route", route);
                        hail.put("timestamp", System.currentTimeMillis());
                        hail.put("busId", busRef.getId());
                        // Optionally add user info here
                        db.collection("bus_hails").add(hail)
                                .addOnSuccessListener(docRef -> {
                                    progressIndicator.setVisibility(View.GONE);
                                    btnHailBus.setEnabled(true);
                                    Snackbar.make(btnHailBus, "Bus hailed! Please wait for pickup.", Snackbar.LENGTH_LONG).show();
                                    // Optionally, navigate to a bus tracking screen
                                    Intent intent = new Intent(this, BusTrackingActivity.class);
                                    intent.putExtra("busId", busRef.getId());
                                    startActivity(intent);
                                })
                                .addOnFailureListener(e -> {
                                    progressIndicator.setVisibility(View.GONE);
                                    btnHailBus.setEnabled(true);
                                    Snackbar.make(btnHailBus, "Failed to hail bus.", Snackbar.LENGTH_LONG).show();
                                });
                    } else {
                        progressIndicator.setVisibility(View.GONE);
                        btnHailBus.setEnabled(true);
                        Snackbar.make(btnHailBus, "No available bus for this route.", Snackbar.LENGTH_LONG).show();
                    }
                })
                .addOnFailureListener(e -> {
                    progressIndicator.setVisibility(View.GONE);
                    btnHailBus.setEnabled(true);
                    Snackbar.make(btnHailBus, "Error finding bus.", Snackbar.LENGTH_LONG).show();
                });
    }
}
