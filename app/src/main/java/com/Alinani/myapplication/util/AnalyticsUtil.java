package com.Alinani.myapplication.util;

import android.content.Context;
import android.os.Bundle;

import com.google.firebase.analytics.FirebaseAnalytics;

public class AnalyticsUtil {
    public static void logEvent(Context context, String event, String paramKey, String paramValue) {
        FirebaseAnalytics analytics = FirebaseAnalytics.getInstance(context);
        Bundle bundle = new Bundle();
        bundle.putString(paramKey, paramValue);
        analytics.logEvent(event, bundle);
    }
}
