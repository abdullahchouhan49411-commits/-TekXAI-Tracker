
package com.tekxai.tracker.cloud;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

/**
 * Lab 9: Logs employee activity to Firebase Realtime Database.
 */
public final class RealtimeActivityLogger {

    private static final String TAG = "RealtimeActivityLogger";

    private static final String DATABASE_URL =
            "https://tekxai-tracker-default-rtdb.firebaseio.com";

    private RealtimeActivityLogger() {
        // Prevent object creation
    }

    public static void log(Context context, String uid,
                           String event, String details) {

        if (context == null) {
            Log.e(TAG, "Context is null");
            return;
        }

        if (uid == null || uid.trim().isEmpty()) {
            Log.e(TAG, "User UID is empty. Activity not logged.");
            return;
        }

        Context appContext = context.getApplicationContext();

        Map<String, Object> item = new HashMap<>();
        item.put("event", event);
        item.put("details", details);
        item.put("createdAt", System.currentTimeMillis());

        DatabaseReference logReference =
                FirebaseDatabase.getInstance(DATABASE_URL)
                        .getReference("activity_logs")
                        .child(uid)
                        .push();

        logReference.setValue(item)
                .addOnSuccessListener(unused -> {
                    Log.d(TAG, "Activity log saved successfully.");

                    Toast.makeText(
                            appContext,
                            "Activity log saved successfully!",
                            Toast.LENGTH_SHORT
                    ).show();
                })
                .addOnFailureListener(error -> {
                    Log.e(TAG, "Activity log write failed.", error);

                    Toast.makeText(
                            appContext,
                            "Activity log failed: " +
                                    error.getLocalizedMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
}
