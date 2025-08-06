package com.Alinani.myapplication.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.paging.PagingSource;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import java.util.HashMap;

public class TripRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public PagingSource<Integer, HashMap<String, Object>> getTripsForUser(String phone, String role) {
        // This is a stub for PagingSource. In production, use FirestorePagingSource from FirebaseUI or implement your own.
        // For now, just return null and document the need for paging.
        return null;
    }

    public LiveData<QuerySnapshot> getTripsForUserSimple(String phone, String role) {
        MutableLiveData<QuerySnapshot> result = new MutableLiveData<>();
        Query query = db.collection("trips");
        if (role.equals("driver")) {
            query = query.whereEqualTo("driverPhone", phone);
        } else {
            query = query.whereEqualTo("passengerPhone", phone);
        }
        query.get().addOnSuccessListener(result::setValue)
            .addOnFailureListener(e -> result.setValue(null));
        return result;
    }

    public LiveData<QuerySnapshot> getPackagesForUser(String phone, String role) {
        MutableLiveData<QuerySnapshot> result = new MutableLiveData<>();
        Query query = db.collection("packages");
        if (role.equals("driver")) {
            query = query.whereEqualTo("driverPhone", phone);
        } else {
            query = query.whereEqualTo("senderPhone", phone);
        }
        query.get().addOnSuccessListener(result::setValue)
            .addOnFailureListener(e -> result.setValue(null));
        return result;
    }
}
