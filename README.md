# TekXAI Tracker – Android Application

TekXAI Tracker is a native Java Android employee-management app for shift attendance, timesheets, daily reports, leave requests, HR documents and employee profiles. It uses SQLite for offline-first operational data, SharedPreferences for session/preferences, and Firebase services for cloud authentication, profile documents and activity logs.

## Main features

- Animated splash screen and custom vector launcher icon.
- Employee/admin sign-in, validated Firebase employee registration, and logout.
- Offline demo accounts for evaluating the existing local SQLite workflow.
- Bottom navigation with Dashboard, Timesheet, Reports, Documents and Profile fragments.
- Attendance check-in/check-out, timesheet history, daily reporting and leave management.
- Profile settings, dark mode, reminders and notification test.
- Firestore employee-profile CRUD screen with live name filtering, edit and confirmed delete.
- Realtime Database activity log for registration, login and logout events.
- Glide-powered remote team image plus local vector assets and a wave-style sign-in header.

## Lab coverage (1–12)

| Lab | Evidence in TekXAI Tracker |
|---|---|
| 1–2 Java/OOP | Java model classes (User, Attendance, Leave, Report, HrDocument), database helper, collections and structured methods. |
| 3 Android app | Activities, XML layouts, findViewById, listeners, input validation and Toast feedback. |
| 4 Images, intents, lifecycle, wave UI | Local vector icon, Glide remote image in ProfileFragment, activity navigation, lifecycle callbacks and wave sign-in header. |
| 5 Splash, icon, signup/signin | SplashActivity, vector launcher icon, SignupActivity, LoginActivity and validation. |
| 6 Bottom navigation/fragments | MainActivity BottomNavigationView with five fragments. |
| 7 RecyclerView/CardView/ScrollView | Existing document, report, leave and timesheet lists; scrollable forms and profile CRUD list. |
| 8 Intent data/SharedPreferences | Activity navigation and SessionManager for login, dark mode and reminders. |
| 9 Realtime Database | RealtimeActivityLogger writes account activity events to activity_logs/{uid}. |
| 10 Firestore integration/live updates | CloudProfileRepository reads/writes employee_profiles and uses addSnapshotListener for live filtered updates. |
| 11 Firebase Authentication | SignupActivity creates email/password accounts; LoginActivity signs in; SplashActivity checks auth state; ProfileFragment signs out. |
| 12 Firestore CRUD | CloudProfilesActivity creates/reads/updates/deletes profile documents, confirms deletion and supports name filtering. |

## Technologies

- Java, Android SDK, AndroidX and Material Components
- SQLite for operational attendance, leave, report and document data
- Firebase Authentication, Cloud Firestore and Realtime Database
- Glide for remote image loading
- Gradle and Android Studio

## Firebase setup (required for cloud features)

1. Open the Firebase project for Android package name `com.tekxai.tracker`.
2. Enable Email/Password in Firebase Authentication.
3. Create a Cloud Firestore database and enable Realtime Database.
4. Download the Android `google-services.json` for package `com.tekxai.tracker`.
5. Copy it to `app/google-services.json` (do not rename it).
6. Sync Gradle and run the app.
7. Publish the included `firestore.rules` and `database.rules.json` in Firebase Console before using real employee data.

The Gradle script applies the Google Services plugin only when `app/google-services.json` exists. Firebase dependencies are included, but cloud features cannot authenticate or sync until the Firebase configuration and database rules are set up.

## Run locally

1. Clone the repository and open it in Android Studio.
2. Add the Firebase configuration as described above for cloud features.
3. Sync Gradle.
4. Run the `app` configuration on an Android emulator or device (Android 7.0 / API 24 or newer).
5. Verify the splash-to-login/signup-to-main-to-logout flow.

## Demo access

The existing local demo accounts are seeded by SQLite for offline evaluation. Use the Employee or Admin buttons on the login screen to fill the demo credentials. Do not use demo passwords as production credentials.

## Notes

- The repository does not include `google-services.json`; each Firebase project owner must download the matching configuration from their Firebase console.
- Deploy `firestore.rules` to Firestore Rules and `database.rules.json` to Realtime Database Rules. These rules scope profile and activity-log access to the authenticated owner.
- Firebase Authentication Email/Password must be enabled in the Firebase console.
- Test all cloud operations with an emulator/device after Firebase configuration. A successful Gradle build alone does not verify cloud rules or runtime behavior.
