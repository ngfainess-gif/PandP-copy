package com.Alinani.myapplication.util;

import android.content.Context;
import android.widget.Toast;

public class SessionManager {
    public static void logout(Context context) {
        com.google.firebase.auth.FirebaseAuth.getInstance().signOut();
        Toast.makeText(context, "Logged out successfully", Toast.LENGTH_SHORT).show();
        // Optionally, clear local data and redirect to login
    }
}
