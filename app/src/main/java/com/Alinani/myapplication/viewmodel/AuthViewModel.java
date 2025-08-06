package com.Alinani.myapplication.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.Alinani.myapplication.repository.AuthRepository;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.firestore.DocumentSnapshot;
import java.util.HashMap;

public class AuthViewModel extends ViewModel {
    private final AuthRepository repository = new AuthRepository();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>(null);

    public LiveData<Boolean> getLoading() { return loading; }
    public LiveData<String> getError() { return error; }

    public LiveData<AuthResult> signUp(String email, String password) {
        loading.setValue(true);
        LiveData<AuthResult> result = repository.signUpWithEmail(email, password);
        result.observeForever(authResult -> loading.setValue(false));
        return result;
    }

    public LiveData<AuthResult> signIn(String email, String password) {
        loading.setValue(true);
        LiveData<AuthResult> result = repository.signInWithEmail(email, password);
        result.observeForever(authResult -> loading.setValue(false));
        return result;
    }

    public LiveData<DocumentSnapshot> getUserByPhone(String phone) {
        return repository.getUserByPhone(phone);
    }

    public void saveUser(String phone, HashMap<String, Object> user, Runnable onSuccess, Runnable onFailure) {
        loading.setValue(true);
        repository.saveUser(phone, user, () -> {
            loading.setValue(false);
            onSuccess.run();
        }, () -> {
            loading.setValue(false);
            error.setValue("Failed to save user");
            onFailure.run();
        });
    }
}
