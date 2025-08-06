package com.Alinani.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.textfield.TextInputLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.firebase.auth.FirebaseAuth;

public class LoginFragment extends Fragment {
    private static final String ARG_TYPE = "type";
    private String userType;

    public static LoginFragment newInstance(String type) {
        LoginFragment fragment = new LoginFragment();
        Bundle args = new Bundle();
        args.putString(ARG_TYPE, type);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_login, container, false);
        TextInputLayout tilUser = view.findViewById(R.id.tilPhone);
        TextInputLayout tilPassword = view.findViewById(R.id.tilPassword);
        EditText etUser = view.findViewById(R.id.etPhone);
        EditText etPassword = view.findViewById(R.id.etPassword);
        com.google.android.material.button.MaterialButton btnLogin = view.findViewById(R.id.btnLogin);
        CircularProgressIndicator progressBar = view.findViewById(R.id.progressBar);
        etUser.setHint("Email or Phone Number");
        etUser.setInputType(android.text.InputType.TYPE_CLASS_TEXT);
        btnLogin.setOnClickListener(v -> {
            tilUser.setError(null);
            tilPassword.setError(null);
            String userInput = etUser.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            boolean valid = true;
            if (TextUtils.isEmpty(userInput)) {
                tilUser.setError("Email or phone required");
                valid = false;
            }
            if (TextUtils.isEmpty(password)) {
                tilPassword.setError("Password required");
                valid = false;
            }
            if (!valid) return;
            progressBar.setVisibility(View.VISIBLE);
            btnLogin.setEnabled(false);
            String email = userInput.contains("@") ? userInput : userInput + "@busapp.com";
            FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {
                        progressBar.setVisibility(View.GONE);
                        btnLogin.setEnabled(true);
                        if (task.isSuccessful()) {
                            com.google.firebase.auth.FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
                            if (firebaseUser != null) {
                                String uid = firebaseUser.getUid();
                                com.google.firebase.database.DatabaseReference dbRef = com.google.firebase.database.FirebaseDatabase.getInstance().getReference("users").child(uid);
                                dbRef.child("userType").get().addOnSuccessListener(typeSnapshot -> {
                                    String type = typeSnapshot.getValue(String.class);
                                    if ("driver".equals(type)) {
                                        startActivity(new Intent(getActivity(), DriverDashboardActivity.class));
                                    } else {
                                        startActivity(new Intent(getActivity(), PassengerDashboardActivity.class));
                                    }
                                    if (getActivity() != null) getActivity().finish();
                                }).addOnFailureListener(e -> {
                                    Snackbar.make(btnLogin, "Failed to fetch user profile", Snackbar.LENGTH_SHORT).show();
                                });
                            } else {
                                tilPassword.setError("Login failed: User not found");
                                Snackbar.make(btnLogin, "Login failed: User not found", Snackbar.LENGTH_SHORT).show();
                            }
                        } else {
                            tilPassword.setError("Login failed: " + task.getException().getMessage());
                            Snackbar.make(btnLogin, "Login failed: " + task.getException().getMessage(), Snackbar.LENGTH_SHORT).show();
                        }
                    });
        });
        return view;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            userType = getArguments().getString(ARG_TYPE);
        }
    }
}
