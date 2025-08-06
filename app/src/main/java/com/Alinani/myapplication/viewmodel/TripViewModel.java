package com.Alinani.myapplication.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;
import com.Alinani.myapplication.repository.TripRepository;
import com.google.firebase.firestore.QuerySnapshot;

public class TripViewModel extends ViewModel {
    private final TripRepository repository = new TripRepository();
    public LiveData<QuerySnapshot> getTripsForUserSimple(String phone, String role) {
        return repository.getTripsForUserSimple(phone, role);
    }
    public LiveData<QuerySnapshot> getPackagesForUser(String phone, String role) {
        return repository.getPackagesForUser(phone, role);
    }
}
