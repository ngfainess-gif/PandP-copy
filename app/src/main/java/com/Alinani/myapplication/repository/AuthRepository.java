package com.Alinani.myapplication.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;
import java.util.HashMap;

public class AuthRepository {
    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public LiveData<AuthResult> signUpWithEmail(String email, String password) {
        MutableLiveData<AuthResult> result = new MutableLiveData<>();
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    result.setValue(task.getResult());
                } else {
                    result.setValue(null);
                }
            });
        return result;
    }

    public LiveData<AuthResult> signInWithEmail(String email, String password) {
        MutableLiveData<AuthResult> result = new MutableLiveData<>();
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    result.setValue(task.getResult());
                } else {
                    result.setValue(null);
                }
            });
        return result;
    }

    public LiveData<DocumentSnapshot> getUserByPhone(String phone) {
        MutableLiveData<DocumentSnapshot> result = new MutableLiveData<>();
        db.collection("users").document(phone).get()
            .addOnSuccessListener(result::setValue)
            .addOnFailureListener(e -> result.setValue(null));
        return result;
    }

    public void saveUser(String phone, HashMap<String, Object> user, Runnable onSuccess, Runnable onFailure) {
        db.collection("users").document(phone).set(user)
            .addOnSuccessListener(aVoid -> onSuccess.run())
            .addOnFailureListener(e -> onFailure.run());
    }
}
