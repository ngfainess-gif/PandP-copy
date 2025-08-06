package com.Alinani.myapplication.util;

import android.os.Handler;
import android.os.Looper;
import android.widget.ProgressBar;

public class LoadingUtil {
    public static void showLoading(ProgressBar progressBar) {
        new Handler(Looper.getMainLooper()).post(() -> progressBar.setVisibility(android.view.View.VISIBLE));
    }
    public static void hideLoading(ProgressBar progressBar) {
        new Handler(Looper.getMainLooper()).post(() -> progressBar.setVisibility(android.view.View.GONE));
    }
}
