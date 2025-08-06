package com.Alinani.myapplication.util;

import android.graphics.Bitmap;
import java.io.ByteArrayOutputStream;

public class ImageCompressor {
    public static byte[] compress(Bitmap bitmap, int quality) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos);
        return baos.toByteArray();
    }
}
