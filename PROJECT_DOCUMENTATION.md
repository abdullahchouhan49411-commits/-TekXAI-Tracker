# TekXAI Tracker — Project Document

> **Submission draft:** prepared against the University of Lahore CS02310 Semester Project Guidelines (Fall 2026). Confirm the instructor name and insert the actual running-app screenshots in the final PDF before uploading to SLATE.

## 1. Title

**Project:** TekXAI Tracker — Employee Management and HR Tracking Android Application  
**Course:** Mobile Application Development (CS02310)  
**Programme:** BS Software Engineering, 7th Semester, Fall 2026  
**Section:** 7W  
**Department:** Department of Software Engineering  
**Faculty:** Faculty of Information Technology  
**University:** The University of Lahore  
**Instructor:** [Instructor name to be confirmed]  
**GitHub repository:** https://github.com/abdullahchouhan49411-commits/-TekXAI-Tracker  
**Platform:** Native Android (Java), minimum Android API 24  
**Application ID:** `com.tekxai.tracker`

### Team members

| No. | Team member | SAP ID |
|---:|---|---:|
| 1 | Abdullah Khan Chouhan | 70147347 |
| 2 | Muhammad Saad Hashmi | 70146346 |
| 3 | Hamza Abid | 70147536 |

The application logo is maintained as the custom vector resource `app/src/main/res/drawable/ic_launcher.xml` and is referenced by the Android manifest.

## 2. Introduction

Small businesses need a consistent way to record employee attendance, review working hours, collect daily work reports, manage leave requests and provide employees with HR information. Paper registers and disconnected spreadsheets make it difficult to keep records consistent, review attendance history and communicate employee requests.

TekXAI Tracker is a native Android employee-management application designed around this workflow. Employees can register and sign in, record attendance, manage breaks, prepare daily agendas and reports, review timesheets, submit leave requests and view HR documents. Administrators have dashboard views for employee attendance, submitted reports and leave approvals. A profile/settings area stores local preferences and provides logout.

Android is an appropriate platform because employees and managers can access the workflow from a phone, receive reminders, view records while on the move and use local persistent storage. The application combines SQLite for operational tracker records, SharedPreferences for preferences/session state, Firebase Authentication for cloud accounts, Cloud Firestore for employee profile documents and Firebase Realtime Database for activity events.

The repository includes the Java source, XML layouts, Firebase rules, screenshots, README and a presentation file. Firebase configuration is environment-specific and is intentionally excluded from the public repository.

## 3. Aim of Project

To develop a complete native Android employee-management application that streamlines attendance, timesheet, daily reporting and leave-management workflows through persistent local storage and Firebase-backed account services.

The application aims to provide employees and administrators with a connected, mobile-first interface for recording, reviewing and managing essential workplace information.

## 4. Objectives of Project

- **Develop** a native Android application with a coherent flow from animated splash screen to authentication, home navigation and logout.
- **Implement** validated employee registration and login using Firebase Authentication.
- **Store** attendance, break, idle-time, report, leave and HR-document records persistently in SQLite.
- **Provide** create, read, update and delete operations for employee leave requests, including confirmation before deletion.
- **Integrate** Firebase Cloud Firestore for employee profile create/read/update/delete operations and live snapshot updates.
- **Record** account activity events in Firebase Realtime Database under authenticated user-specific paths.
- **Display** attendance, timesheet, report and leave information through RecyclerView-based screens and administrator views.
- **Save** session and interface preferences with SharedPreferences and provide reminders and PDF report export.

## 5. Scope of Project

### In scope

- Animated splash screen and custom launcher icon.
- Firebase email/password registration, login and logout, with a local demo-login path for offline demonstration.
- Main activity with BottomNavigationView and five fragments: Dashboard, Timesheet, Reports, Documents and Profile.
- Attendance check-in/check-out, break tracking, idle-time calculations and weekly/monthly timesheet views.
- Daily agenda and work-report submission and history.
- Leave request creation, viewing, editing and deletion while pending; administrator approval/rejection.
- HR document listing.
- Profile and settings, including dark mode and reminder preferences.
- Firebase employee-profile operations and Realtime Database activity logging.
- Local reminders/notifications and PDF report generation.

### Out of scope

- Payroll processing, salary disbursement and tax calculations.
- Biometric attendance hardware integration.
- A production web-based HR administration console.
- Enterprise-grade multi-tenant role administration and centralized audit analytics.
- Guaranteed offline synchronization of Firebase data.

### Target users

- Employees who record attendance, breaks, daily agendas, reports and leave requests.
- Managers/administrators who review attendance, reports and leave decisions.

### Platform and storage

| Item | Implementation |
|---|---|
| Android minimum | API 24 (Android 7.0) |
| Compile / target SDK | 34 |
| Language | Java |
| UI | XML layouts, AndroidX and Material Components |
| Local database | SQLite via `SQLiteOpenHelper` |
| Preferences | SharedPreferences |
| Authentication | Firebase Authentication (Email/Password) |
| Cloud profiles | Cloud Firestore collection `employee_profiles` |
| Activity events | Realtime Database path `activity_logs/{uid}` |
| Image loading | Glide |
| Build | Gradle / Android Gradle Plugin |

### Known limitations and verification status

- The owner confirms that the in-app Admin Portal displays all employee accounts. This owner-confirmed portal behavior must not be confused with direct Firestore authorization: the supplied Firestore rules and the profile-list query in `CloudProfileRepository` are UID-scoped.
- Firebase configuration (`app/google-services.json`) must be supplied for the intended Firebase project before cloud features can run. It is not committed to the public repository.
- Realtime Database activity-log persistence was previously reported as not visible in the Firebase Console. The logger has explicit success/failure callbacks, but a fresh device test is still required.
- The application source and new CI workflow must complete a successful build before the APK can be considered build-verified.
- The repository contains demo SQLite users. Their credentials are for demonstration only. Firebase passwords are not written to local SQLite by the updated registration path; a database upgrade clears legacy cloud-user password values while retaining the seeded demo logins.
- Runtime behavior on a physical device, Firebase rules and every workflow must be checked before final hand-in.

## 6. Use Cases

### Use case diagram

Editable draw.io source: [Diagrams/Use_Case_Diagram.drawio](Diagrams/Use_Case_Diagram.drawio). The diagram shows the primary actors and the main application use cases. Firebase Authentication, Firestore and Realtime Database are external services used by the Android application.

```mermaid
flowchart LR
  Employee([Employee])
  Admin([Administrator])
  Auth([Firebase Authentication])
  Firestore[(Cloud Firestore)]
  RTDB[(Realtime Database)]
  SQLite[(SQLite Database)]
  Prefs[(SharedPreferences)]

  Employee --> UC1((Register / Login))
  Employee --> UC2((Manage Attendance))
  Employee --> UC3((View Timesheet))
  Employee --> UC4((Submit Daily Report))
  Employee --> UC5((Manage Leave Request))
  Employee --> UC6((View HR Documents))
  Employee --> UC7((Manage Profile / Preferences))
  Employee --> UC8((Logout))
  Admin --> UC9((Review Team / Reports))
  Admin --> UC10((Approve / Reject Leave))
  UC1 --> Auth
  UC1 --> Firestore
  UC2 --> SQLite
  UC3 --> SQLite
  UC4 --> SQLite
  UC5 --> SQLite
  UC6 --> SQLite
  UC7 --> Prefs
  UC8 --> Auth
  UC1 --> RTDB
  UC8 --> RTDB
```

### Use case descriptions

#### Use case 1 — Register

| Field | Description |
|---|---|
| Actor | New employee |
| Precondition | App is installed and Firebase is configured for the app package. |
| Main flow | 1. User opens Sign Up. 2. Enters name, email, password and department. 3. App validates required fields and email/password format. 4. Firebase Authentication creates the account. 5. App writes the employee profile to Firestore and attempts to log a SIGN_UP event in Realtime Database. 6. Local employee/session data is prepared and the home screen opens. |
| Alternate flow | Invalid input or Firebase failure: show validation or error feedback; do not continue as a successful registration. |
| Postcondition | Firebase account and employee profile are created when the respective cloud operations succeed. |

#### Use case 2 — Login and Logout

| Field | Description |
|---|---|
| Actor | Employee |
| Precondition | User has a demo account or a registered Firebase account. |
| Main flow | 1. User enters email and password. 2. App checks the local demo path or signs in with Firebase Authentication. 3. App retrieves the Firebase profile when using cloud login. 4. Session is saved in SharedPreferences. 5. User accesses the home screen. 6. On logout, app clears the local session and signs out of Firebase. |
| Alternate flow | Invalid credentials or missing cloud profile: show an error and remain on the login screen. |
| Postcondition | The user is signed in or signed out and the local session state reflects the action. |

#### Use case 3 — Record Attendance

| Field | Description |
|---|---|
| Actor | Logged-in employee |
| Precondition | Employee has an active local session. |
| Main flow | 1. Employee opens Dashboard. 2. Taps Check In. 3. App records the current timestamp in SQLite. 4. Employee may start/end breaks and check out. 5. Dashboard and Timesheet calculate working, break and productive time. |
| Alternate flow | An attendance entry already exists for today: app reuses the current entry and prevents duplicate check-in. |
| Postcondition | Attendance record persists in SQLite and is available in the timesheet. |

#### Use case 4 — Submit Daily Report

| Field | Description |
|---|---|
| Actor | Logged-in employee |
| Precondition | Employee is on the Reports fragment. |
| Main flow | 1. Employee submits an agenda. 2. App validates the text. 3. At the end of the work period, employee enters a summary and selects activities. 4. App saves the report in SQLite and displays a Toast. |
| Alternate flow | Required text is empty: show a validation error and do not save. |
| Postcondition | The daily agenda/report appears in report history. |

#### Use case 5 — Manage Leave Request (CRUD)

| Field | Description |
|---|---|
| Actor | Logged-in employee |
| Precondition | Employee opens Leave Requests from Dashboard. |
| Main flow | 1. Employee submits a leave type, start date, end date and reason (Create). 2. App lists the employee's requests (Read). 3. Employee opens Edit on a pending request; selected record fields are passed to the edit activity using Intent extras; changes are validated and saved (Update). 4. Employee taps Delete; app asks for confirmation and removes the pending request (Delete). |
| Alternate flow | Missing reason or end date earlier than start date: show an error. Approved/rejected requests cannot be edited or deleted by the employee. |
| Postcondition | SQLite contains the updated request state and the list refreshes. |

#### Use case 6 — Administer Leave

| Field | Description |
|---|---|
| Actor | Administrator |
| Precondition | Administrator is signed into the local admin demo session and opens Leave Approvals. |
| Main flow | 1. App displays all leave requests with pending items first. 2. Administrator selects Approve or Reject. 3. App updates the SQLite status and refreshes the list. |
| Alternate flow | No requests exist: show the empty-list message. |
| Postcondition | The request status is saved and visible to the employee. |

#### Use case 7 — Manage Cloud Profile

| Field | Description |
|---|---|
| Actor | Authenticated employee |
| Precondition | Firebase Authentication is configured and the user is signed in. |
| Main flow | 1. Open Cloud Profile Management. 2. App reads the current user's profile with a live snapshot listener. 3. User creates/updates name and department. 4. User may delete their own profile after confirmation. 5. App shows success/failure feedback. |
| Alternate flow | Missing Firebase configuration, no signed-in user or Firestore permission failure: show a message and do not claim success. |
| Postcondition | The current user's Firestore profile is created, updated or deleted. |

## 7. Complete Architecture Diagram

### Architecture and data flow

Editable draw.io source: [Diagrams/Architecture_Diagram.drawio](Diagrams/Architecture_Diagram.drawio).

```mermaid
flowchart TB
  subgraph Screens[Presentation Layer — Activities and Fragments]
    Splash[SplashActivity]
    Login[LoginActivity]
    Signup[SignupActivity]
    Main[MainActivity]
    Dash[DashboardFragment]
    Time[TimesheetFragment]
    Reports[ReportsFragment]
    Docs[DocumentsFragment]
    Profile[ProfileFragment]
    Leave[LeaveActivity / LeaveEditActivity]
    Cloud[CloudProfilesActivity]
  end

  subgraph UI[UI Components]
    Recycler[RecyclerView + Adapters + ViewHolders]
    Layouts[XML Layouts + MaterialCardView]
  end

  subgraph Logic[Application / Domain Layer]
    Models[User, Attendance, Report, Leave, HrDocument]
    Repo[CloudProfileRepository]
    Logger[RealtimeActivityLogger]
    Session[SessionManager]
    Utils[TimeUtils, ReminderScheduler, PdfReportGenerator]
  end

  subgraph Storage[Persistence and Cloud Services]
    SQLite[(SQLite: users, attendance, reports, leaves, documents)]
    Shared[(SharedPreferences: session, theme, reminders)]
    Auth[(Firebase Authentication)]
    Firestore[(Cloud Firestore: employee_profiles)]
    RTDB[(Realtime Database: activity_logs)]
  end

  Splash --> Login
  Splash --> Main
  Login --> Auth
  Signup --> Auth
  Signup --> Repo
  Main --> Dash
  Main --> Time
  Main --> Reports
  Main --> Docs
  Main --> Profile
  Dash --> Leave
  Leave --> SQLite
  Time --> SQLite
  Reports --> SQLite
  Docs --> SQLite
  Cloud --> Repo
  Repo --> Firestore
  Logger --> RTDB
  Login --> Session
  Profile --> Session
  Session --> Shared
  Logic --> Models
  Screens --> UI
  UI --> SQLite
  Utils --> SQLite
```

### Architecture explanation

The app follows a layered Android structure. Activities manage entry, authentication, main navigation, leave requests and cloud profiles. MainActivity hosts five fragments through BottomNavigationView. XML layouts define the screens, while RecyclerView adapters and ViewHolders render attendance, reports, documents and leave records in card-based lists.

Model classes represent users, attendance, reports, leave requests and HR documents. DatabaseHelper encapsulates SQLite schema creation, seed data and local persistence. SessionManager wraps SharedPreferences for local session and preference state. CloudProfileRepository performs Firestore profile CRUD and live snapshot listening. RealtimeActivityLogger writes user-scoped activity events. Utility classes handle time calculations, reminders, notifications and PDF generation.

### Main data model

| Entity / collection | Fields |
|---|---|
| users (SQLite) | id, name, email, SHA-256 demo-password hash or blank for Firebase-authenticated users, role, department, shift_name, shift_start, shift_end |
| attendance (SQLite) | id, user_id, date, check_in, check_out, break_ms, break_start, idle_ms |
| reports (SQLite) | id, user_id, date, agenda, notes, activities, hours_ms, status |
| leaves (SQLite) | id, user_id, start_date, end_date, type, reason, status |
| documents (SQLite) | id, title, category, content |
| employee_profiles (Firestore) | uid, name, email, role, department, updatedAt |
| activity_logs (Realtime Database) | event, details, createdAt |
| SharedPreferences | user_id, dark_mode, reminders |

## 8. Screenshots of the Project

The repository contains 18 screenshots in the `Screenshots/` folder. They are preserved as uploaded source evidence. The final PDF must embed the actual image files and identify the exact screen represented by each image; do not invent screen labels if the screenshot is unclear.

| Figure | Repository image |
|---:|---|
| 1 | `Screenshots/WhatsApp Image 2026-12-20 at 11.03.19 PM.jpeg` |
| 2 | `Screenshots/WhatsApp Image 2026-12-20 at 11.03.20 PM.jpeg` |
| 3 | `Screenshots/WhatsApp Image 2026-12-20 at 11.03.21 PM.jpeg` |
| 4 | `Screenshots/WhatsApp Image 2026-12-20 at 11.03.22 PM.jpeg` |
| 5 | `Screenshots/WhatsApp Image 2026-12-20 at 11.03.23 PM.jpeg` |
| 6 | `Screenshots/WhatsApp Image 2026-12-20 at 11.03.24 PM.jpeg` |
| 7 | `Screenshots/WhatsApp Image 2026-12-20 at 11.03.24 PM (1).jpeg` |
| 8 | `Screenshots/WhatsApp Image 2026-12-20 at 11.03.25 PM.jpeg` |
| 9 | `Screenshots/WhatsApp Image 2026-12-20 at 11.03.25 PM (1).jpeg` |
| 10 | `Screenshots/WhatsApp Image 2026-12-20 at 11.03.26 PM.jpeg` |
| 11 | `Screenshots/WhatsApp Image 2026-12-20 at 11.03.26 PM (1).jpeg` |
| 12 | `Screenshots/WhatsApp Image 2026-12-20 at 11.03.27 PM.jpeg` |
| 13 | `Screenshots/WhatsApp Image 2026-12-20 at 11.03.28 PM.jpeg` |
| 14 | `Screenshots/WhatsApp Image 2026-12-20 at 11.03.32 PM.jpeg` |
| 15 | `Screenshots/WhatsApp Image 2026-12-20 at 11.03.32 PM (1).jpeg` |
| 16 | `Screenshots/WhatsApp Image 2026-12-20 at 11.03.36 PM.jpeg` |
| 17 | `Screenshots/Screenshot 2026-12-21 143844.png` |
| 18 | `Screenshots/Screenshot 2026-12-21 143937.png` |

The final PDF should place each screenshot in the sequence followed by the user journey: Splash → Login/Sign Up → Dashboard → Timesheet → Reports → Documents → Profile → Leave Requests → Cloud Profile Management. Add a one- or two-line caption for each image after confirming the visible screen.

## Lab 1–12 Coverage Matrix

| Lab | Required practice | TekXAI Tracker evidence / status |
|---|---|---|
| 1–2 | Java concepts, OOP models, collections, exception handling | Java model classes now include constructors and accessors; SQLite uses structured model mapping and collections. Review exception handling in every database/network path during final code review. |
| 3 | Android project, XML, TextView/EditText/Button, findViewById, listeners, Toast | Native Java Activities/Fragments and XML layouts use view lookup, click listeners, validation and Toasts. |
| 4 | ImageView, local/online images, Glide, Intents, lifecycle, wave UI | Profile uses ImageView and Glide for an online team image; vector drawable assets provide local images/icons; wave header is used on Login; fragments refresh in onResume; signup passes welcome name to MainActivity via Intent. |
| 5 | Animated splash, launcher icon, Sign Up/Sign In, validation, Intent extras | SplashActivity runs a scale animation; manifest references custom ic_launcher; LoginActivity and SignupActivity validate inputs; registration name is sent with putExtra and read with getStringExtra. |
| 6 | Bottom navigation and at least three fragments | MainActivity hosts Dashboard, Timesheet, Reports, Documents and Profile fragments via FragmentManager. |
| 7 | RecyclerView, Adapter, ViewHolder, CardView, ScrollView | Attendance, report, document, leave and cloud-profile lists use RecyclerView adapters/ViewHolders; list item layouts use MaterialCardView; long forms/profile screens use ScrollView/NestedScrollView. |
| 8 | Intent data passing and SharedPreferences | Signup-to-home welcome data and leave-record-to-edit-screen extras; SessionManager stores login session, dark-mode and reminder settings. |
| 9 | Firebase Realtime Database | RealtimeActivityLogger records SIGN_UP, LOGIN and LOGOUT events under activity_logs/{uid}; write persistence still needs a fresh Firebase Console verification. |
| 10 | Firestore save/read/live listener | CloudProfileRepository saves profile fields, reads profile documents and uses addSnapshotListener for live updates. |
| 11 | Firebase Authentication | Email/password account creation and sign-in, current-user startup check, sign-out and Firestore employee profile integration. |
| 12 | Firestore CRUD, delete confirmation and filter | CloudProfilesActivity provides current-user profile create/read/update/delete with confirmation and name-prefix filtering; leave requests also provide local SQLite CRUD. |

## Final implementation and verification notes

- The leave request UI now exposes Edit and Delete actions for pending employee requests. Delete requires confirmation. The selected leave record is passed to LeaveEditActivity through Intent extras.
- The Firestore name filter was corrected: the server query remains scoped to the signed-in UID and the name-prefix filter is applied to the returned profile data rather than incorrectly applying a name prefix to the UID field.
- Firebase account passwords are no longer stored by the cloud employee registration path in SQLite. The SQLite schema upgrade clears legacy cloud-user password values while retaining the fixed seeded demo accounts.
- The GitHub Actions workflow is configured to compile a debug APK, generate the eight-section PDF with the repository screenshot gallery, generate a 20-slide presentation, and package the full Android project, README and APK into the required project ZIP. The workflow uploads the three correctly named SLATE files as one artifact. The app source has compiled successfully in CI and the PDF/PPTX generator has produced the three-file artifact. The APK is a compile-tested debug build, not Firebase-runtime-verified, because the client config file is not in the public repository.
- The final running-app screenshots must be embedded and labelled in the PDF. The instructor name must be filled in before submission.

## Repository

https://github.com/abdullahchouhan49411-commits/-TekXAI-Tracker
