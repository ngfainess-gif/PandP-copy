package com.Alinani.myapplication.util;

import android.content.Context;
import android.widget.Toast;
import com.google.firebase.crashlytics.FirebaseCrashlytics;

public class CrashlyticsUtil {
    public static void logException(Context context, Exception e) {
        FirebaseCrashlytics.getInstance().recordException(e);
        Toast.makeText(context, "An error occurred. Our team has been notified.", Toast.LENGTH_LONG).show();
    }
}
