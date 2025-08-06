package com.Alinani.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import java.util.concurrent.TimeUnit;

public class PhoneVerificationActivity extends AppCompatActivity {
    private TextInputLayout tilOtp;
    private CircularProgressIndicator progressIndicator;
    private EditText etOtp;
    private Button btnVerify, btnResend;
    private String verificationId;
    private String phoneNumber;
    private PhoneAuthProvider.ForceResendingToken resendToken;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_phone_verification);
        tilOtp = findViewById(R.id.tilOtp);
        progressIndicator = findViewById(R.id.progressIndicator);
        etOtp = findViewById(R.id.etOtp);
        btnVerify = findViewById(R.id.btnVerify);
        btnResend = findViewById(R.id.btnResend);
        phoneNumber = getIntent().getStringExtra("phone");
        startPhoneNumberVerification(phoneNumber);

        btnVerify.setOnClickListener(v -> {
            tilOtp.setError(null);
            String code = etOtp.getText().toString().trim();
            if (code.isEmpty()) {
                tilOtp.setError("Enter OTP");
                return;
            }
            setLoading(true);
            verifyPhoneNumberWithCode(verificationId, code);
        });

        btnResend.setOnClickListener(v -> {
            setLoading(true);
            resendVerificationCode(phoneNumber, resendToken);
        });
    }

    private void setLoading(boolean loading) {
        progressIndicator.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnVerify.setEnabled(!loading);
        btnResend.setEnabled(!loading);
        etOtp.setEnabled(!loading);
    }

    private void startPhoneNumberVerification(String phone) {
        setLoading(true);
        PhoneAuthOptions options = PhoneAuthOptions.newBuilder(FirebaseAuth.getInstance())
                .setPhoneNumber(phone)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(this)
                .setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                    @Override
                    public void onVerificationCompleted(@NonNull PhoneAuthCredential credential) {
                        signInWithPhoneAuthCredential(credential);
                    }
                    @Override
                    public void onVerificationFailed(@NonNull FirebaseException e) {
                        setLoading(false);
                        Snackbar.make(btnVerify, "Verification failed: " + e.getMessage(), Snackbar.LENGTH_LONG).show();
                    }
                    @Override
                    public void onCodeSent(@NonNull String verificationId, @NonNull PhoneAuthProvider.ForceResendingToken token) {
                        setLoading(false);
                        PhoneVerificationActivity.this.verificationId = verificationId;
                        PhoneVerificationActivity.this.resendToken = token;
                        Snackbar.make(btnVerify, "OTP sent!", Snackbar.LENGTH_SHORT).show();
                    }
                })
                .build();
        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    private void verifyPhoneNumberWithCode(String verificationId, String code) {
        PhoneAuthCredential credential = PhoneAuthProvider.getCredential(verificationId, code);
        signInWithPhoneAuthCredential(credential);
    }

    private void signInWithPhoneAuthCredential(PhoneAuthCredential credential) {
        FirebaseAuth.getInstance().signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    setLoading(false);
                    if (task.isSuccessful()) {
                        setResult(RESULT_OK);
                        finish();
                    } else {
                        tilOtp.setError("Invalid OTP");
                        Snackbar.make(btnVerify, "Invalid OTP", Snackbar.LENGTH_SHORT).show();
                    }
                });
    }

    private void resendVerificationCode(String phone, PhoneAuthProvider.ForceResendingToken token) {
        PhoneAuthOptions options = PhoneAuthOptions.newBuilder(FirebaseAuth.getInstance())
                .setPhoneNumber(phone)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(this)
                .setForceResendingToken(token)
                .setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                    @Override
                    public void onVerificationCompleted(@NonNull PhoneAuthCredential credential) {
                        signInWithPhoneAuthCredential(credential);
                    }
                    @Override
                    public void onVerificationFailed(@NonNull FirebaseException e) {
                        setLoading(false);
                        Snackbar.make(btnResend, "Resend failed: " + e.getMessage(), Snackbar.LENGTH_LONG).show();
                    }
                    @Override
                    public void onCodeSent(@NonNull String verificationId, @NonNull PhoneAuthProvider.ForceResendingToken token) {
                        setLoading(false);
                        PhoneVerificationActivity.this.verificationId = verificationId;
                        PhoneVerificationActivity.this.resendToken = token;
                        Snackbar.make(btnResend, "OTP resent!", Snackbar.LENGTH_SHORT).show();
                    }
                })
                .build();
        PhoneAuthProvider.verifyPhoneNumber(options);
    }
}
