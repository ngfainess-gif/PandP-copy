package com.Alinani.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Button;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        ViewPager2 viewPager = findViewById(R.id.viewPager);
        TabLayout tabLayout = findViewById(R.id.tabLayout);
        TextView tvForgotPassword = findViewById(R.id.tvForgotPassword);
        Button btnSignUp = findViewById(R.id.btnSignUp);

        viewPager.setAdapter(new FragmentStateAdapter(this) {
            @NonNull
            @Override
            public Fragment createFragment(int position) {
                return LoginFragment.newInstance(position == 0 ? "passenger" : "driver");
            }
            @Override
            public int getItemCount() { return 2; }
        });
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            tab.setText(position == 0 ? "Passenger" : "Driver");
        }).attach();

        tvForgotPassword.setOnClickListener(v -> {
            // Show dialog to enter email or phone, then send password reset
            androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
            builder.setTitle("Reset Password");
            final EditText input = new EditText(this);
            input.setHint("Enter email or phone number");
            builder.setView(input);
            builder.setPositiveButton("Send", (dialog, which) -> {
                String userInput = input.getText().toString().trim();
                if (!userInput.isEmpty()) {
                    String email = userInput.contains("@") ? userInput : userInput + "@busapp.com";
                    FirebaseAuth.getInstance().sendPasswordResetEmail(email)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                android.widget.Toast.makeText(this, "Reset email sent!", android.widget.Toast.LENGTH_LONG).show();
                            } else {
                                android.widget.Toast.makeText(this, "Failed: " + task.getException().getMessage(), android.widget.Toast.LENGTH_LONG).show();
                            }
                        });
                }
            });
            builder.setNegativeButton("Cancel", null);
            builder.show();
        });

        btnSignUp.setOnClickListener(v -> {
            int selectedTab = viewPager.getCurrentItem();
            Intent intent;
            if (selectedTab == 0) {
                // Passenger tab selected
                intent = new Intent(this, PassengerSignupActivity.class);
            } else {
                // Driver tab selected
                intent = new Intent(this, DriverSignupActivity.class);
            }
            startActivity(intent);
        });
    }
}
