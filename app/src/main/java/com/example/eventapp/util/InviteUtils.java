package com.example.eventapp.util;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

public class InviteUtils {

    public static boolean looksLikeEmail(String s) {
        if (s == null) return false;
        s = s.trim();
        return s.contains("@") && s.contains(".");
    }

    public static void sendEmailInvite(Context c, String email, String subject, String body) {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:" + email));
        intent.putExtra(Intent.EXTRA_SUBJECT, subject);
        intent.putExtra(Intent.EXTRA_TEXT, body);
        c.startActivity(Intent.createChooser(intent, "Отправить приглашение"));
    }
}