package com.example.eventapp.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DateTime {
    private static final SimpleDateFormat DF =
            new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());

    public static String format(long millis) {
        return DF.format(new Date(millis));
    }
}