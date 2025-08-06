package com.Alinani.myapplication.util;

import android.text.TextUtils;

public class InputValidator {
    public static boolean isValidPhone(String phone) {
        return !TextUtils.isEmpty(phone) && phone.matches("^\\+?[0-9]{10,15}$");
    }
    public static boolean isValidNRC(String nrc) {
        return !TextUtils.isEmpty(nrc) && nrc.length() >= 6;
    }
    public static boolean isValidPassword(String password) {
        return !TextUtils.isEmpty(password) && password.length() >= 6;
    }
    public static boolean isValidName(String name) {
        return !TextUtils.isEmpty(name) && name.matches("[A-Za-z ]+");
    }
    public static boolean isValidAddress(String address) {
        return !TextUtils.isEmpty(address);
    }
}
