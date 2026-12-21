# TekXAI Tracker — Project Documentation

## 1. Project overview

TekXAI Tracker is a native Android employee-management application built with Java. The repository includes employee authentication and profiles, attendance and timesheet tracking, work reports, leave requests, HR documents, local SQLite storage, and Firebase cloud integration.

**Android application ID:** `com.tekxai.tracker`

## 2. Main technologies

- Java and Android SDK
- AndroidX, XML layouts and Material Components
- Gradle build system
- SQLite for local tracker data
- SharedPreferences for local session/preferences
- Firebase Authentication for email/password accounts
- Cloud Firestore for employee profile records
- Firebase Realtime Database for account activity events

## 3. Main application features

- Employee registration, login and logout
- Employee profile management
- Admin Portal account overview; the project owner confirms that the portal displays all employee accounts
- Attendance check-in/check-out and timesheets
- Daily work reports and report history
- Leave request workflow
- HR document screens
- Dashboard, navigation and profile/settings screens
- Notifications/reminders and PDF report utility
- Firebase-backed account/profile integration
- Realtime Database activity logging implementation

See the repository `README.md` for the detailed feature list, screenshots, source layout, setup instructions and coursework mapping.

## 4. Firebase configuration

The Android app must be registered in Firebase with package name `com.tekxai.tracker`. The project-specific `google-services.json` belongs at:

`app/google-services.json`

Enable Email/Password Authentication, Cloud Firestore and Realtime Database in the Firebase project. Publish the repository's `firestore.rules` and `database.rules.json` to their corresponding Firebase services.

The Realtime Database instance used by the current logger configuration is:

`https://tekxai-tracker-default-rtdb.firebaseio.com`

Do not make Firebase data publicly readable or writable to bypass permission errors.

## 5. Realtime Database activity logging

The source file is:

`app/src/main/java/com/tekxai/tracker/cloud/RealtimeActivityLogger.java`

The signup flow calls the logger with event `SIGN_UP`. A successful write is expected to create a record at:

```text
activity_logs/{firebase-auth-uid}/{generated-push-key}
```

Each record contains:
- `event`: event name, such as `SIGN_UP`
- `details`: short event description
- `createdAt`: timestamp in milliseconds

The database rules are intended to restrict each authenticated user to their own UID branch.

### Verification status

**Realtime Database activity-log persistence is not confirmed.** The project owner reported that employee registration displayed a successful account-created message, but the Realtime Database remained empty after refresh. Account creation success alone does not prove the separate activity-log write succeeded.

The diagnostic logger version discussed during troubleshooting includes success/failure callbacks and Logcat output. It must be included in a newly built and installed app before those diagnostics can be observed. A GitHub commit alone does not update an installed APK.

To verify later:
1. Build and install the latest source code.
2. Register a new employee.
3. Check for the logger's success or failure feedback.
4. If it fails, inspect the exact error or Logcat tag `RealtimeActivityLogger`.
5. Check the correct Firebase project and database instance.

## 6. Security and known limitations

- The project owner confirms that the in-app Admin Portal displays all employee accounts. This is distinct from direct Firestore access: the documented Firestore profile rules remain UID-scoped, so the portal's all-account view should not be described as unrestricted Firestore access.
- Realtime Database activity logs are intended to be UID-scoped.
- Do not weaken database rules to public access.
- SQLite demo accounts are for demonstration only; Firebase Authentication handles real cloud account credentials.
- Keep project-specific Firebase configuration and real employee data secure.

## 7. Requirements and completion assessment

The repository contains implementations for the major app areas listed above. The README includes a lab/coursework feature mapping, but the exact official assignment rubric was not provided for independent requirement-by-requirement confirmation.

The README distinguishes owner-confirmed behavior from source-code features that still need final end-to-end testing. The project owner confirms that the in-app Admin Portal displays all employee accounts. Realtime Database activity logging remains an outstanding verification item. Therefore, this project should **not** be described as fully tested or as having every requirement conclusively verified.

## 8. Build and run

1. Open the repository root in Android Studio.
2. Configure a compatible JDK and Android SDK (the README records the project's configured versions).
3. Add the correct `app/google-services.json`.
4. Sync Gradle.
5. Run the app on a compatible Android device or emulator.
6. Test each required workflow against the official course rubric.

## 9. Repository

[TekXAI Tracker on GitHub](https://github.com/abdullahchouhan49411-commits/-TekXAI-Tracker)
