package com.Alinani.myapplication.util;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

public class TripSharingUtil {
    public static void shareTrip(Context context, String tripId, String shareText) {
        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, shareText + "\nTrack trip: https://yourapp.com/trip/" + tripId);
        sendIntent.setType("text/plain");
        context.startActivity(Intent.createChooser(sendIntent, "Share trip via"));
    }
}
