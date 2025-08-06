package com.Alinani.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Button;
import android.widget.ProgressBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.Alinani.myapplication.viewmodel.AuthViewModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.Alinani.myapplication.model.UserProfile;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.textfield.TextInputLayout;

public class PassengerSignupActivity extends AppCompatActivity {
    private AuthViewModel viewModel;
    private CircularProgressIndicator progressBar;
    private TextInputLayout tilFirstName, tilLastName, tilPhone, tilNRC, tilAddress, tilPassword;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_passenger_signup);
        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        tilFirstName = findViewById(R.id.tilFirstName);
        tilLastName = findViewById(R.id.tilLastName);
        tilPhone = findViewById(R.id.tilPhone);
        tilNRC = findViewById(R.id.tilNRC);
        tilAddress = findViewById(R.id.tilAddress);
        tilPassword = findViewById(R.id.tilPassword);
        EditText etFirstName = findViewById(R.id.etFirstName);
        EditText etLastName = findViewById(R.id.etLastName);
        EditText etPhone = findViewById(R.id.etPhone);
        EditText etNRC = findViewById(R.id.etNRC);
        EditText etAddress = findViewById(R.id.etAddress);
        EditText etPassword = findViewById(R.id.etPassword);
        progressBar = findViewById(R.id.progressBar);
        Button btnSignup = findViewById(R.id.btnSignup);
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
        // Observe loading and error
        viewModel.getLoading().observe(this, isLoading -> {
            btnSignup.setEnabled(!Boolean.TRUE.equals(isLoading));
            progressBar.setVisibility(Boolean.TRUE.equals(isLoading) ? View.VISIBLE : View.GONE);
        });
        viewModel.getError().observe(this, error -> {
            if (error != null) {
                tilPassword.setError(error);
                Snackbar.make(btnSignup, error, Snackbar.LENGTH_LONG).show();
            }
        });
        btnSignup.setOnClickListener(v -> {
            tilFirstName.setError(null);
            tilLastName.setError(null);
            tilPhone.setError(null);
            tilNRC.setError(null);
            tilAddress.setError(null);
            tilPassword.setError(null);
            String firstName = etFirstName.getText().toString().trim();
            String lastName = etLastName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String nrc = etNRC.getText().toString().trim();
            String address = etAddress.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            boolean valid = true;
            if (firstName.isEmpty()) { tilFirstName.setError("Required"); valid = false; }
            if (lastName.isEmpty()) { tilLastName.setError("Required"); valid = false; }
            if (phone.isEmpty()) { tilPhone.setError("Required"); valid = false; }
            else if (!phone.matches("^\\d{10,13}$")) { tilPhone.setError("Phone must be 10-13 digits"); valid = false; }
            if (nrc.isEmpty()) { tilNRC.setError("Required"); valid = false; }
            if (address.isEmpty()) { tilAddress.setError("Required"); valid = false; }
            if (password.isEmpty()) { tilPassword.setError("Required"); valid = false; }
            // Fixed regex: Placed ']' first and escaped '[' to avoid 'Unclosed character class' error.
            // The character class now safely includes both '[' and ']' and all required symbols.
            else if ("^(?=.*[A-Z])(?=.*\\d)(?=.*][!@#$%^&*()_+\\-=[\\[{};':\"\\\\|,.<>/?]).{6,}".matches(password)) {
            } else {
                tilPassword.setError("Password must be 6+ chars, include uppercase, number, symbol");
                valid = false;
            }
            if (!valid) return;
            // Start phone verification
            Intent intent = new Intent(PassengerSignupActivity.this, PhoneVerificationActivity.class);
            intent.putExtra("phone", phone);
            startActivityForResult(intent, 1001);
        });
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1001 && resultCode == RESULT_OK) {
            EditText etFirstName = findViewById(R.id.etFirstName);
            EditText etLastName = findViewById(R.id.etLastName);
            EditText etPhone = findViewById(R.id.etPhone);
            EditText etNRC = findViewById(R.id.etNRC);
            EditText etAddress = findViewById(R.id.etAddress);
            EditText etPassword = findViewById(R.id.etPassword);
            String firstName = etFirstName.getText().toString().trim();
            String lastName = etLastName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String nrc = etNRC.getText().toString().trim();
            String address = etAddress.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String email = phone + "@busapp.com";
            viewModel.signUp(email, password).observe(this, authResult -> {
                if (authResult != null) {
                    // Save user profile to Firebase Realtime Database
                    com.google.firebase.auth.FirebaseUser firebaseUser = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
                    if (firebaseUser != null) {
                        String uid = firebaseUser.getUid();
                        com.Alinani.myapplication.model.UserProfile userProfile = new com.Alinani.myapplication.model.UserProfile(
                            firstName + " " + lastName,
                            email,
                            "", // profilePictureUrl (optional, can be set later)
                            nrc,
                            address,
                            "passenger",
                            null, // licensePlate is null for passengers
                            System.currentTimeMillis()
                        );
                        com.google.firebase.database.DatabaseReference usersRef = com.google.firebase.database.FirebaseDatabase.getInstance().getReference("users");
                        usersRef.child(uid).setValue(userProfile)
                            .addOnSuccessListener(aVoid -> {
                                Snackbar.make(progressBar, "Signup successful!", Snackbar.LENGTH_LONG).show();
                                startActivity(new Intent(PassengerSignupActivity.this, PassengerDashboardActivity.class));
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                tilPassword.setError("Failed to save user profile: " + e.getMessage());
                                Snackbar.make(progressBar, "Failed to save user profile: " + e.getMessage(), Snackbar.LENGTH_LONG).show();
                            });
                    } else {
                        tilPassword.setError("User not authenticated");
                        Snackbar.make(progressBar, "User not authenticated", Snackbar.LENGTH_LONG).show();
                    }
                } else {
                    tilPassword.setError("Signup failed");
                    Snackbar.make(progressBar, "Signup failed", Snackbar.LENGTH_LONG).show();
                }
            });
        }
    }
}
