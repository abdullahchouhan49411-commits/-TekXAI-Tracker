package com.tekxai.tracker.cloud;

import android.content.Context;
import com.google.firebase.FirebaseApp;

/** Prevents Firebase SDK calls before app/google-services.json is configured. */
public final class FirebaseReady {
    private FirebaseReady() {}
    public static boolean isReady(Context context) {
        return FirebaseApp.getApps(context.getApplicationContext()).size() > 0;
    }
}
