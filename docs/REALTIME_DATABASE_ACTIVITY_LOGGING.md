# Realtime Database Activity Logging

## Current implementation

The app includes `RealtimeActivityLogger` at:

`app/src/main/java/com/tekxai/tracker/cloud/RealtimeActivityLogger.java`

The signup flow in `SignupActivity.java` calls the logger with the new employee UID and the `SIGN_UP` event after the cloud profile repository callback:

```java
RealtimeActivityLogger.log(
    this,
    uid,
    "SIGN_UP",
    "New employee account registered"
);
```

The app module already includes the Firebase Realtime Database dependency:

```gradle
implementation 'com.google.firebase:firebase-database'
```

The configured database URL used for diagnostics is:

`https://tekxai-tracker-default-rtdb.firebaseio.com`

## Expected database structure

When a signup activity log is successfully written, the expected path is:

```text
activity_logs/
  {firebase-auth-uid}/
    {generated-push-key}/
      event: "SIGN_UP"
      details: "New employee account registered"
      createdAt: {timestamp in milliseconds}
```

The UID branch is user-specific. The app's Realtime Database rules should restrict each signed-in user to their own UID branch; do not make the database publicly readable or writable.

## Verification status

**Activity-log persistence is not yet verified.** A successful signup message confirms the signup flow reported success, but it does not by itself prove that the separate Realtime Database write succeeded. The Firebase Console previously showed an empty database after signup.

The updated logger implementation discussed during troubleshooting adds success/failure callbacks and diagnostic Logcat messages. That change must be present in the built and installed app before its Toast messages or diagnostics can be used. A source-code change on GitHub does not update an already-installed APK.

## Troubleshooting notes

- If the logger's success callback runs, the pushed record should appear under `activity_logs/{uid}`.
- If its failure callback runs, inspect the exact Firebase error in the app Toast or Logcat under the tag `RealtimeActivityLogger`.
- If neither callback runs, confirm that the installed app contains the current logger code and that the signup callback reaches the logger call.
- Confirm the Firebase Console is open to the `tekxai-tracker` project and the Realtime Database instance at the URL above.
- Keep database rules authenticated and UID-scoped. Never use public `.read: true` or `.write: true` rules as a workaround.

## Project status

Signup/account creation has been observed to show a success message. Realtime Database activity-log storage remains a pending verification item; this document does not claim that the write has been fixed or tested successfully.
