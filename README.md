# TekXAI Tracker — Android Employee Management App

TekXAI Tracker is a native Android application built with **Java** for employee attendance, timesheets, daily work reports, leave requests, HR documents and employee profiles. The project combines local SQLite storage for day-to-day tracker data with Firebase Authentication and Firebase cloud services for employee accounts, profile data and activity logging.

> **Project status:** The repository contains the Android application source, Firebase rules, Gradle configuration and the screenshot gallery. The project owner has reported successful employee registration/login and confirmed that the in-app Admin Portal displays all employee accounts. Source-code implementation is distinguished from runtime behavior that still requires a fresh end-to-end test.

## Section and team

**Section:** 7W

| Team member | Student ID |
|---|---:|
| Abdullah Khan Chouhan | 70147347 |
| Muhammad Saad Hashmi | 70146346 |
| Hamza Abid | 70147536 |
| Ammar Nawaz | 70146445 |

## Contents

- [Features](#features)
- [Screenshots](#screenshots)
- [Technology stack](#technology-stack)
- [Application structure](#application-structure)
- [Editable diagrams](#editable-diagrams)
- [Data storage and Firebase](#data-storage-and-firebase)
- [Setup and configuration](#setup-and-configuration)
- [Build and run](#build-and-run)
- [Testing and verification](#testing-and-verification)
- [Lab / coursework coverage](#lab--coursework-coverage)
- [Security and project notes](#security-and-project-notes)
- [Final submission checklist](SUBMISSION_CHECKLIST.md)
- [Automated Android build](#automated-android-build)

## Features

### Authentication and employee profiles
- Splash screen checks the current Firebase Authentication session.
- Employee sign-up with input validation and Firebase Email/Password authentication.
- Employee sign-in and sign-out.
- Employee profile records are stored in Cloud Firestore.
- The in-app Admin Portal displays all employee accounts (confirmed by the project owner). The separate Firestore profile screen provides read, create/update and confirmed deletion for the currently authenticated user's own profile.
- A local SQLite demo login path remains available for offline evaluation.

### Attendance and work tracking
- Dashboard with employee tracker information.
- Shift-aware attendance check-in and check-out.
- Timesheet history and work-time calculations, including break and idle-time fields.
- Daily agenda and report submission.
- Report history and administrative report listing.
- Leave requests with pending/approved status, editing and deletion of pending requests.

### HR and app utilities
- HR documents including employment and policy documents.
- Employee profile and settings screen.
- Dark-mode preference.
- Reminder scheduling and notification test functionality.
- PDF report generation utility.
- Realtime Database activity logging for account events.
- RecyclerView-based lists, Material components and local vector resources.

## Screenshots

The screenshots below are already stored in the repository under [`Screenshots/`](Screenshots/). They are included here as a visual walkthrough of the submitted application. The filenames are kept as uploaded so the original evidence is preserved.

| Application screenshots | Application screenshots |
|---|---|
| ![Application screenshot 01](Screenshots/WhatsApp%20Image%202026-12-20%20at%2011.03.19%20PM.jpeg) | ![Application screenshot 02](Screenshots/WhatsApp%20Image%202026-12-20%20at%2011.03.20%20PM.jpeg) |
| ![Application screenshot 03](Screenshots/WhatsApp%20Image%202026-12-20%20at%2011.03.21%20PM.jpeg) | ![Application screenshot 04](Screenshots/WhatsApp%20Image%202026-12-20%20at%2011.03.22%20PM.jpeg) |
| ![Application screenshot 05](Screenshots/WhatsApp%20Image%202026-12-20%20at%2011.03.23%20PM.jpeg) | ![Application screenshot 06](Screenshots/WhatsApp%20Image%202026-12-20%20at%2011.03.24%20PM.jpeg) |
| ![Application screenshot 07](Screenshots/WhatsApp%20Image%202026-12-20%20at%2011.03.24%20PM%20(1).jpeg) | ![Application screenshot 08](Screenshots/WhatsApp%20Image%202026-12-20%20at%2011.03.25%20PM.jpeg) |
| ![Application screenshot 09](Screenshots/WhatsApp%20Image%202026-12-20%20at%2011.03.25%20PM%20(1).jpeg) | ![Application screenshot 10](Screenshots/WhatsApp%20Image%202026-12-20%20at%2011.03.26%20PM.jpeg) |
| ![Application screenshot 11](Screenshots/WhatsApp%20Image%202026-12-20%20at%2011.03.26%20PM%20(1).jpeg) | ![Application screenshot 12](Screenshots/WhatsApp%20Image%202026-12-20%20at%2011.03.27%20PM.jpeg) |
| ![Application screenshot 13](Screenshots/WhatsApp%20Image%202026-12-20%20at%2011.03.28%20PM.jpeg) | ![Application screenshot 14](Screenshots/WhatsApp%20Image%202026-12-20%20at%2011.03.32%20PM.jpeg) |
| ![Application screenshot 15](Screenshots/WhatsApp%20Image%202026-12-20%20at%2011.03.32%20PM%20(1).jpeg) | ![Application screenshot 16](Screenshots/WhatsApp%20Image%202026-12-20%20at%2011.03.36%20PM.jpeg) |
| ![Application screenshot 17](Screenshots/Screenshot%202026-12-21%20143844.png) | ![Application screenshot 18](Screenshots/Screenshot%202026-12-21%20143937.png) |

## Technology stack

| Area | Technology |
|---|---|
| Language | Java |
| Platform | Android |
| Build system | Gradle |
| UI | AndroidX, Material Components, XML layouts |
| Lists | RecyclerView, CardView |
| Local database | SQLite via `SQLiteOpenHelper` |
| Session and preferences | SharedPreferences |
| Authentication | Firebase Authentication (Email/Password) |
| Cloud profile data | Cloud Firestore |
| Activity events | Firebase Realtime Database |
| Image loading | Glide |
| PDF output | Android PDF utilities |

## Editable diagrams

The repository includes editable draw.io source files for the use-case and architecture diagrams in [`Diagrams/`](Diagrams/). Open the `.drawio` files in [diagrams.net](https://app.diagrams.net/) to inspect or revise them.

## Application structure

Main source package: `app/src/main/java/com/tekxai/tracker/`

| Component | Responsibility |
|---|---|
| `SplashActivity` | Startup and authentication-session routing |
| `LoginActivity` | User sign-in |
| `SignupActivity` | Employee registration and profile creation |
| `MainActivity` | Main navigation host |
| `CloudProfilesActivity` | Firestore employee profile management |
| `LeaveActivity` | Leave request workflow |
| `ui/` | Dashboard, timesheet, reports, documents and profile fragments/adapters |
| `db/DatabaseHelper` | SQLite schema, seed data and local CRUD operations |
| `cloud/CloudProfileRepository` | Firestore profile operations and live snapshot listener |
| `cloud/RealtimeActivityLogger` | Realtime Database account activity logging |
| `model/` | User, Attendance, Leave, Report and HrDocument models |
| `util/` | Session, time, notifications, reminders, PDF and UI helpers |

## Data storage and Firebase

The application uses local and cloud storage for different purposes:

- **SQLite:** users/demo data, attendance, reports, HR documents, leave records and CEO reports.
- **SharedPreferences:** local session and user-interface preferences.
- **Firebase Authentication:** email/password account authentication.
- **Cloud Firestore:** employee profile documents in the `employee_profiles` collection, keyed by Firebase user UID. The project owner confirms that the in-app Admin Portal displays all employee accounts. This portal view is distinct from direct Firestore profile access, whose current repository rules remain UID-scoped.
- **Firebase Realtime Database:** account activity events under `activity_logs/{uid}`.

### Firebase project configuration

The Android application ID is `com.tekxai.tracker`. Firebase cloud functionality requires a Firebase project configured for this exact package name and its matching Android configuration file.

1. Open the Firebase Console and select or create the Firebase project.
2. Add an Android app with package name `com.tekxai.tracker`.
3. Enable **Email/Password** under Authentication → Sign-in method.
4. Create/enable Cloud Firestore.
5. Create/enable Realtime Database.
6. Download the Android `google-services.json`.
7. Place the file at `app/google-services.json` in the project.
8. Publish the repository's `firestore.rules` in Firestore Rules.
9. Publish `database.rules.json` in Realtime Database Rules.
10. Sync Gradle, install the app and test cloud operations using the configured Firebase project.

The Google Services Gradle plugin is applied conditionally when `app/google-services.json` exists. The repository intentionally does **not** include this project-specific configuration file, and `.gitignore` now excludes it and signing credentials. The generated CI APK therefore cannot be used to verify Firebase Authentication, Firestore or Realtime Database until the matching file is provided to the build environment.

### Firebase database paths

| Service | Path / collection | Purpose |
|---|---|---|
| Cloud Firestore | `employee_profiles/{uid}` | The signed-in user's employee profile |
| Realtime Database | `activity_logs/{uid}` | Authenticated user's activity events |

The supplied Firestore profile rules and Realtime Database activity-log rules restrict access to the authenticated user matching the UID. The in-app Admin Portal nevertheless displays all employee accounts, as confirmed by the project owner; do not conflate that portal functionality with unrestricted direct Firestore access. Keep the existing security rules protected and do not make collections publicly readable or writable.

## Setup and configuration

### Prerequisites

- Android Studio with Android SDK support.
- JDK 21 (the app module configures Java source and target compatibility to Java 21).
- Android SDK Platform 34 for compilation.
- Android device or emulator running Android 7.0 (API 24) or newer.
- Firebase project and `google-services.json` for cloud-backed functionality.

### Clone the repository

```bash
git clone https://github.com/abdullahchouhan49411-commits/-TekXAI-Tracker.git
cd -TekXAI-Tracker
```

Then open the project folder in Android Studio, add the Firebase configuration if cloud features are required, and allow Gradle to sync.

## Build and run

1. Open the cloned project in Android Studio.
2. Confirm the Gradle JDK is set to JDK 21.
3. Add `app/google-services.json` for Firebase functionality.
4. Sync the project with Gradle.
5. Select an Android emulator or connected device (API 24+).
6. Run the `app` configuration.
7. Test registration, login, navigation and the required app workflows.

A successful build confirms compilation only; it does not by itself prove Firebase rules, network operations or every runtime workflow. The current CI APK has no `google-services.json`, so Firebase cloud services are not initialized in that artifact.

## Automated Android build and submission downloads

**Latest build: successful**

The latest GitHub Actions run completed successfully on **21 December 2026** (commit `ffe8ed50cb36f24e3f8db5eacfff5c8d3dbb9918`). It compiled the Android debug APK, generated the project PDF and 20-slide PowerPoint, assembled the complete Android project ZIP with APK and README, and uploaded exactly three deliverables.

**[Open the latest successful build and download the submission files](https://github.com/abdullahchouhan49411-commits/-TekXAI-Tracker/actions/runs/50787931370)**

On that page, scroll to **Artifacts** and download `CS02310_MAD_7W_TekXAITracker_SLATE_Files`. The archive contains:
1. `CS02310_MAD_7W_TekXAITracker_Project.zip` — complete Android Studio project, source code, Gradle wrapper, screenshots, diagrams, README and debug APK.
2. `CS02310_MAD_7W_TekXAITracker_Slides.pptx` — 20-slide presentation.
3. `CS02310_MAD_7W_TekXAITracker_Document.pdf` — project report with the required sections and application screenshot gallery.

The workflow is build-verified, but the generated APK does **not** include `app/google-services.json`. Firebase Authentication, Firestore and Realtime Database therefore still require the matching Firebase Android configuration and end-to-end device testing. A successful compile is not proof of cloud runtime behavior.


## Testing and verification

### Manually confirmed by the project owner

- [x] Creating a new employee account through the app.
- [x] Logging in with the newly created account.
- [x] Seeing the registered user's name and profile information in Firebase.

### Implemented in the repository — perform final device verification

- [ ] Logout and session restoration after restarting the app.
- [ ] Attendance check-in/check-out and timesheet calculations.
- [ ] Daily agenda and report submission/history.
- [ ] Leave request creation, editing, deletion and status changes.
- [ ] HR document listing.
- [ ] Firestore profile read/create/update/delete and live listener on a configured device. The in-app Admin Portal's all-account display is owner-confirmed; direct Firestore profile access remains UID-scoped.
- [ ] Realtime Database activity-log writes and verify the resulting `activity_logs/{uid}` records in Firebase Console.
- [ ] Notifications/reminders and PDF report generation.
- [ ] Firebase security rules with employee and administrator use cases.

The checklist distinguishes owner-confirmed testing from workflows that are present in source code but still need a final end-to-end test on the target Firebase project/device.

## Lab / coursework coverage

| Lab | Requirement | Project evidence |
|---|---|---|
| 1–2 | Java, OOP, collections, exception handling | Java model classes now include constructors and accessors; SQLite mapping and collection-based list handling. Final exception-handling review is still required. |
| 3 | Android fundamentals and XML | Native Java Activities/Fragments, XML layouts, findViewById, click listeners, input validation and Toasts. |
| 4 | ImageView, Glide, Intent, lifecycle, wave UI | Profile ImageView loads an online team image with Glide; local vector assets/icons; Login wave header; fragment refresh in onResume; Intent navigation. |
| 5 | Animated splash, launcher icon, Sign Up/Sign In, validation and Intent data | Animated SplashActivity, custom vector launcher icon, validated Login/Signup, registration name passed to MainActivity using putExtra/getStringExtra. |
| 6 | Bottom navigation and fragments | MainActivity uses BottomNavigationView and FragmentManager with Dashboard, Timesheet, Reports, Documents and Profile fragments. |
| 7 | RecyclerView, Adapter, ViewHolder, CardView, ScrollView | Attendance, report, document, leave and cloud-profile RecyclerViews; MaterialCardView list items; ScrollView/NestedScrollView forms and profile. |
| 8 | Intent data passing and SharedPreferences | Signup welcome data and selected leave record are passed to destination screens with Intent extras; SessionManager stores session, dark-mode and reminder preferences. |
| 9 | Firebase Realtime Database | RealtimeActivityLogger records SIGN_UP, LOGIN and LOGOUT under activity_logs/{uid}; successful persistence still needs verification in the target Firebase project. |
| 10 | Firestore setup, save/read/live listener | CloudProfileRepository writes profile data, reads documents and uses addSnapshotListener for live updates. |
| 11 | Firebase Authentication | Email/password registration and login, startup current-user check, logout and Firestore profile integration. |
| 12 | Firestore CRUD, delete confirmation and query/filter | CloudProfilesActivity supports current-user profile create/read/update/delete with confirmation and name filtering; local leave requests also have SQLite CRUD. |

See [PROJECT_DOCUMENTATION.md](PROJECT_DOCUMENTATION.md) for the detailed use cases, architecture, data model and coverage discussion. See [SUBMISSION_CHECKLIST.md](SUBMISSION_CHECKLIST.md) for the remaining hand-in checks.

## Security and project notes

- Never commit `app/google-services.json` if it contains project configuration you do not want public; keep it out of public repositories where appropriate.
- Never store real employee passwords in SQLite or source code. Firebase Authentication should handle real account passwords.
- The SQLite database includes seeded demo users for local/offline demonstration. Demo credential values are stored as SHA-256 hashes, and cloud-user passwords are not persisted in SQLite. Treat demo accounts as evaluation-only and do not use them in production.
- Apply and test Firebase Security Rules before storing real employee information.
- The in-app Admin Portal displays all employee accounts, according to the project owner. Direct Firestore profile access remains governed by UID-scoped rules; do not weaken those rules to public access.
- Remove test/demo data and review privacy requirements before production use.
- The project currently targets SDK 34 and uses Java 21 compatibility; use a compatible Android Studio/JDK/SDK setup.
- The course guideline's suggested repository naming convention is `CS02310-<AppName>-<Section>`; the existing public repository URL has been retained to avoid disrupting the team's current link. Rename it manually only if the instructor strictly requires the convention.
- The visible Git history currently shows commits from one GitHub account. Each team member must add their own genuine contribution commits; no contributor history should be fabricated.

## Repository

[View the TekXAI Tracker source code on GitHub](https://github.com/abdullahchouhan49411-commits/-TekXAI-Tracker)
