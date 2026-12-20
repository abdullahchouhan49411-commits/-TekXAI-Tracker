package com.tekxai.tracker.cloud;

import android.content.Context;
import com.google.firebase.database.FirebaseDatabase;
import java.util.HashMap;
import java.util.Map;

/** Lab 9: writes simple audit/feedback events to Firebase Realtime Database. */
public final class RealtimeActivityLogger {
    private RealtimeActivityLogger() {}
    public static void log(Context context, String uid, String event, String details) {
        if (uid == null || uid.trim().isEmpty()) return;
        Map<String,Object> item = new HashMap<>();
        item.put("event", event);
        item.put("details", details);
        item.put("createdAt", System.currentTimeMillis());
        FirebaseDatabase.getInstance().getReference("activity_logs")
                .child(uid).push().setValue(item);
    }
}
