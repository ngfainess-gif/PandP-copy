package com.Alinani.myapplication;

import android.app.Application;
import com.google.firebase.messaging.FirebaseMessaging;

public class MyApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Subscribe all users to a global topic for notifications
        FirebaseMessaging.getInstance().subscribeToTopic("all");
    }
}
