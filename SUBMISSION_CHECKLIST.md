# CS02310 — Final Submission Checklist

**Project:** TekXAI Tracker  
**Section:** 7W  
**Course:** Mobile Application Development (CS02310), Fall 2026  
**Repository:** https://github.com/abdullahchouhan49411-commits/-TekXAI-Tracker

This checklist follows the University of Lahore semester-project guidelines supplied by the team. It deliberately separates source-code evidence, owner-confirmed behavior and checks that still require a real device/Firebase run.

## Team details

| Team member | SAP ID |
|---|---:|
| Abdullah Khan Chouhan | 70147347 |
| Muhammad Saad Hashmi | 70146346 |
| Hamza Abid | 70147536 |

**Instructor:** Add the instructor's full name to the final PDF title page and slide 1.

## A. Application requirements

- [x] Native Android application with animated splash screen and custom vector launcher icon.
- [x] Firebase email/password Sign Up and Login screens with input validation.
- [x] Logout option and startup routing based on saved session / Firebase current user.
- [x] Main screen with BottomNavigationView and five fragments (Dashboard, Timesheet, Reports, Documents, Profile).
- [x] RecyclerView-based lists with adapters/ViewHolders and MaterialCardView list items.
- [x] Profile/settings screen saves dark-mode and reminder preferences using SharedPreferences.
- [x] Intent data passing: signup welcome name and selected leave record passed to destination screens.
- [x] Toasts, field validation and delete confirmation dialogs are implemented for leave deletion and cloud profile deletion.
- [x] Material-based UI, vector/local assets, online image loading with Glide, and a wave header.
- [x] More than eight distinct Activity/Fragment screens are present in source (six Activities including LeaveEditActivity, plus five main fragments).
- [ ] Run every screen on an emulator/physical device and confirm no crashes.

## B. CRUD and persistence

- [x] Main operational record: leave request (id, user, date range, type, reason and status) is stored in SQLite.
- [x] Create leave request with validation and Toast.
- [x] Read/list leave requests and show an empty-list message.
- [x] Update a pending leave request in a dedicated edit Activity; selected record is passed using Intent extras.
- [x] Delete a pending leave request only after confirmation.
- [x] Local SQLite persistence is implemented through SQLiteOpenHelper.
- [x] Firebase Firestore profile create/read/update/delete is implemented for the authenticated user's own profile, including delete confirmation and live snapshot listener.
- [ ] Verify leave CRUD and persistence after closing/reopening the app on a device.
- [ ] Verify Firestore CRUD against the target Firebase project and published security rules.

## C. Lab 1–12 coverage

- [x] Labs 1–2: Java model classes, constructors/accessors and collections; SQLite leave CRUD catches database exceptions and Firebase operations expose success/failure callbacks. Review remaining DB calls during final code review.
- [x] Lab 3: Android project structure, XML controls, view lookup, listeners, validation and Toasts.
- [x] Lab 4: ImageView, Glide, local vector resources, Intents, lifecycle refresh and wave UI.
- [x] Lab 5: Animated splash, custom launcher icon, validated Sign Up/Sign In and Intent extras.
- [x] Lab 6: Bottom navigation and five fragments loaded through FragmentManager.
- [x] Lab 7: RecyclerView, Adapter, ViewHolder, MaterialCardView and ScrollView/NestedScrollView.
- [x] Lab 8: Intent data passing and SharedPreferences session/preferences.
- [x] Lab 9: Realtime Database activity logger for SIGN_UP, LOGIN and LOGOUT.
- [x] Lab 10: Firestore profile persistence, reads and addSnapshotListener.
- [x] Lab 11: Firebase Authentication registration/login/logout and startup current-user check.
- [x] Lab 12: Firestore profile CRUD with confirmation and name-prefix filter; SQLite leave CRUD also available.
- [ ] Confirm Realtime Database activity_logs/{uid} records appear in the intended Firebase Console after a fresh installed build.

## D. GitHub repository

- [x] Public GitHub repository contains Android source, resources, Gradle files, Firebase rules, README and screenshots.
- [x] README includes app description, team/SAP details, screenshots, tools, run steps and lab mapping.
- [x] .gitignore excludes build output, Gradle state, local.properties, Firebase project config and signing keys.
- [x] README and detailed project document are committed.
- [ ] Every team member must make their own genuine contribution commits. The visible history currently shows commits under one GitHub account only; do not fabricate commits or attribute work to teammates.
- [ ] Confirm the repository remains public through result announcement.

## E. Exactly three files for SLATE

Upload exactly these three files to SLATE (not the GitHub repository itself):

1. **Project ZIP:** `CS02310_MAD_7W_TekXAITracker_Project.zip`  
   Must contain complete Android Studio project, APK and README. GitHub Actions is configured to build and package it. Download the artifact only after the workflow succeeds.
2. **Slides PPTX:** `CS02310_MAD_7W_TekXAITracker_Slides.pptx`  
   At least 18 slides. Must include all eight required sections and the GitHub link on slide 1.
3. **Document PDF:** `CS02310_MAD_7W_TekXAITracker_Document.pdf`  
   Must include a title page, table of contents, page numbers and all eight required sections. GitHub link and all team names/SAP IDs must be on the title page.

All three files must show the same team names, SAP IDs and section. The instructor name must be filled in on the PDF title page and slide 1.

## F. Document and slides content

- [x] Project document source now contains the eight required sections, use-case descriptions, use-case diagram, architecture diagram, database design and screenshot index.
- [x] Editable draw.io diagram sources are included under `Diagrams/`.
- [ ] Embed the actual running-app screenshots in the PDF and identify each figure with an accurate caption.
- [ ] Confirm instructor name and fill it in on document title page and slide 1.
- [ ] Export the final document as PDF with table of contents and page numbers.
- [ ] Confirm presentation has at least 18 slides and covers all eight required items.
- [ ] Confirm the GitHub repository link is on the first slide.
- [ ] Confirm every team member's name and SAP ID appears in all three submission files.
- [ ] Every team member prepares to present and answer individual viva questions in English.

## G. Build and final demonstration

- [ ] GitHub Actions run completes successfully.
- [ ] Download the generated project ZIP and debug APK artifact.
- [ ] Open the ZIP and confirm it contains the Android Studio project, APK and README.
- [ ] Install the APK and test signup, login, logout, attendance, timesheet, reports, leave CRUD, profile settings and cloud profiles.
- [ ] Supply the Android client config file `app/google-services.json` for the correct Firebase project. The current CI artifact excludes this file, so Firebase cloud features will not initialize in that APK until the config is supplied to the build.
- [ ] Confirm Firebase Authentication, Firestore and Realtime Database are enabled and the correct rules are published.
- [ ] Confirm Realtime Database activity logging with a newly installed build.
- [ ] Perform a clean build and final smoke test before upload.
- [ ] Upload exactly three files to SLATE before the deadline.

## Important

A source-code implementation is not proof of successful runtime behavior. A successful CI compile is not proof of Firebase connectivity or crash-free use. Do not mark the unchecked runtime, screenshot, instructor, teammate-contribution or SLATE items complete until they have actually been completed.
