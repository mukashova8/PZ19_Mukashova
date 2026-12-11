package com.example.mukashova19;

import android.content.Context;
import android.content.SharedPreferences;

public class Transform {
    public static final String APP_PREFERENCES = "mysettings";
    public static final String LOGIN = "login";
    public static final String PASSWORD = "password";

    public static int parseIntOrDefault(String value, int defaultValue) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static void saveUser(SharedPreferences sp, String login, String password) {
        SharedPreferences.Editor editor = sp.edit();
        editor.putString(LOGIN, login);
        editor.putString(PASSWORD, password);
        editor.apply();
    }
}