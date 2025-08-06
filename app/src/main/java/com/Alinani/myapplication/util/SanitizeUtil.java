package com.Alinani.myapplication.util;

import android.text.TextUtils;
import java.util.regex.Pattern;

public class SanitizeUtil {
    public static String sanitize(String input) {
        if (input == null) return "";
        // Use Pattern.quote to avoid regex parsing issues
        return input.replaceAll(Pattern.quote("<"), "").replaceAll(Pattern.quote(">"), "").trim();
    }
}
