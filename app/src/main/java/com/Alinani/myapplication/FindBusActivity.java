package com.Alinani.myapplication;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;

public class FindBusActivity extends AppCompatActivity implements OnMapReadyCallback {
    private GoogleMap mMap;
    private Marker busMarker;
    private ListenerRegistration locationListener;
    private String driverPhone;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_find_bus);
        // Get driver phone from intent
        driverPhone = getIntent().getStringExtra("driverPhone");
        if (driverPhone == null || driverPhone.isEmpty()) {
            Toast.makeText(this, "Driver phone not set. Cannot track bus.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        // Check location permission
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            mMap.setMyLocationEnabled(true);
            listenForBusLocation();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (mMap != null) {
                    if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                        mMap.setMyLocationEnabled(true);
                        listenForBusLocation();
                    }
                }
            } else {
                Toast.makeText(this, "Location permission denied. Cannot show bus location.", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void listenForBusLocation() {
        if (driverPhone == null || driverPhone.equals("driver_phone_here")) {
            Toast.makeText(this, "Driver phone not set. Cannot track bus.", Toast.LENGTH_LONG).show();
            return;
        }
        locationListener = FirebaseFirestore.getInstance()
            .collection("bus_locations")
            .document(driverPhone)
            .addSnapshotListener((DocumentSnapshot snapshot, FirebaseFirestoreException e) -> {
                if (e != null) {
                    android.util.Log.w("FindBusActivity", "Listen failed.", e);
                    Toast.makeText(this, "Failed to get bus location: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    return;
                }
                if (snapshot != null && snapshot.exists()) {
                    Double lat = snapshot.getDouble("lat");
                    Double lng = snapshot.getDouble("lng");
                    if (lat != null && lng != null) {
                        LatLng busLatLng = new LatLng(lat, lng);
                        if (busMarker == null) {
                            busMarker = mMap.addMarker(new MarkerOptions().position(busLatLng).title("Bus Location"));
                            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(busLatLng, 15f));
                        } else {
                            busMarker.setPosition(busLatLng);
                            mMap.animateCamera(CameraUpdateFactory.newLatLng(busLatLng));
                        }
                    } else {
                        Toast.makeText(this, "Bus location data is missing.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    android.util.Log.d("FindBusActivity", "Current data: null");
                    Toast.makeText(this, "No bus location found for this driver.", Toast.LENGTH_SHORT).show();
                }
            });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (locationListener != null) locationListener.remove();
    }
}
