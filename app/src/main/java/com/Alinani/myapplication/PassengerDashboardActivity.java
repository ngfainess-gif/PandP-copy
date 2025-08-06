package com.Alinani.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.Alinani.myapplication.viewmodel.TripViewModel;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

public class PassengerDashboardActivity extends AppCompatActivity {
    private CircularProgressIndicator progressIndicator;
    private TextView tvWelcome, tvRoute, tvStatus;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_passenger_dashboard);

        // Material views
        tvWelcome = findViewById(R.id.tvWelcome);
        tvRoute = findViewById(R.id.tvRoute);
        tvStatus = findViewById(R.id.tvStatus);
        progressIndicator = findViewById(R.id.progressIndicator);
        // Action buttons
        findViewById(R.id.btnSendPackage).setOnClickListener(v -> {
            if (FirebaseAuth.getInstance().getCurrentUser() != null) {
                startActivity(new Intent(this, SendPackageActivity.class));
                // Log action to Firestore
                logUserAction("send_package");
            } else {
                Snackbar.make(tvWelcome, "Please log in to send a package.", Snackbar.LENGTH_SHORT).show();
            }
        });
        findViewById(R.id.btnTrackPackage).setOnClickListener(v -> startActivity(new Intent(this, PackageTrackingActivity.class)));
        findViewById(R.id.btnViewBuses).setOnClickListener(v -> startActivity(new Intent(this, FindBusActivity.class)));
        findViewById(R.id.btnHailBus).setOnClickListener(v -> {
            if (FirebaseAuth.getInstance().getCurrentUser() != null) {
                startActivity(new Intent(this, HailBusActivity.class));
                // Log action to Firestore
                logUserAction("hail_bus");
            } else {
                Snackbar.make(tvWelcome, "Please log in to hail a bus.", Snackbar.LENGTH_SHORT).show();
            }
        });
        findViewById(R.id.btnChat).setOnClickListener(v -> startActivity(new Intent(this, ChatActivity.class)));
        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(this, WelcomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        // Show progress while loading
        progressIndicator.setVisibility(View.VISIBLE);

        // Set welcome message
        String userName = "Passenger";
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            String email = FirebaseAuth.getInstance().getCurrentUser().getEmail();
            if (email != null && email.contains("@")) {
                userName = email.split("@")[0];
            }
        }
        tvWelcome.setText("Welcome, " + userName + "!");

        // Load recent tracking activity (route/status) via ViewModel
        TripViewModel viewModel = new ViewModelProvider(this).get(TripViewModel.class);
        String phone = FirebaseAuth.getInstance().getCurrentUser() != null ? FirebaseAuth.getInstance().getCurrentUser().getEmail().split("@")[0] : "";
        viewModel.getTripsForUserSimple(phone, "passenger").observe(this, queryDocumentSnapshots -> {
            progressIndicator.setVisibility(View.GONE);
            if (queryDocumentSnapshots != null && !queryDocumentSnapshots.isEmpty()) {
                DocumentSnapshot doc = queryDocumentSnapshots.getDocuments().get(0);
                tvRoute.setText("Route: " + doc.getString("route"));
                tvStatus.setText("Status: " + doc.getString("status"));
            } else {
                tvRoute.setText("Route: N/A");
                tvStatus.setText("Status: N/A");
                Snackbar.make(tvWelcome, "No recent tracking activity found.", Snackbar.LENGTH_SHORT).show();
            }
        });
    }

    // Log user actions to Firestore for analytics
    private void logUserAction(String action) {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) return;
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        com.google.firebase.firestore.FirebaseFirestore db = com.google.firebase.firestore.FirebaseFirestore.getInstance();
        java.util.Map<String, Object> log = new java.util.HashMap<>();
        log.put("action", action);
        log.put("timestamp", com.google.firebase.firestore.FieldValue.serverTimestamp());
        db.collection("user_actions").document(userId)
                .collection("actions").add(log);
    }
}
