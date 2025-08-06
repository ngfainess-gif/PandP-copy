package com.Alinani.myapplication.util;

import android.content.Context;
import android.widget.Toast;

public class AccessibilityUtil {
    public static void announce(Context context, String message) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
        // For real accessibility, use AccessibilityManager or TalkBack integration
    }
}
