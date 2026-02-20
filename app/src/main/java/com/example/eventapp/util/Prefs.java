package com.example.eventapp.util;

import android.content.Context;
import android.content.SharedPreferences;

public class Prefs {
    private static final String SP = "pp_prefs";
    private static final String KEY_USER_ID = "current_user_id";

    public static long getCurrentUserId(Context c) {
        SharedPreferences sp = c.getSharedPreferences(SP, Context.MODE_PRIVATE);
        return sp.getLong(KEY_USER_ID, -1);
    }

    public static void setCurrentUserId(Context c, long id) {
        c.getSharedPreferences(SP, Context.MODE_PRIVATE)
                .edit()
                .putLong(KEY_USER_ID, id)
                .apply();
    }
}