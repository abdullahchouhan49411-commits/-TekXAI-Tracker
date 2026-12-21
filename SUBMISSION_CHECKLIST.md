# TekXAI Tracker — Final Submission Checklist

This checklist is a practical handover guide for the current repository. It is not a substitute for the instructor's official rubric. Mark an item complete only after the corresponding check has actually been performed.

## Repository contents

- [x] Android Java application source and XML resources are committed.
- [x] Firebase Firestore and Realtime Database security rules are included.
- [x] README and project documentation are included.
- [x] Application screenshots are included in `Screenshots/`.
- [x] Project presentation is included at the repository root.
- [x] GitHub Actions Android debug-build workflow is included.

## Required owner / Firebase setup before demonstration

- [ ] Confirm the Firebase project used for the demonstration is the intended project.
- [ ] Confirm the Android Firebase app uses package `com.tekxai.tracker`.
- [ ] Add the matching `app/google-services.json` to the local build environment. Do not commit it to a public repository if it exposes project-specific configuration.
- [ ] Enable Firebase Email/Password Authentication, Cloud Firestore and Realtime Database.
- [ ] Publish `firestore.rules` and `database.rules.json` to their matching Firebase services.
- [ ] Keep database rules UID-scoped; do not make employee data public to bypass permission errors.

## Final app verification on a real device or emulator

- [ ] Build and install the latest source (not an older installed APK).
- [x] Employee account registration and login were reported as tested by the project owner.
- [x] The project owner confirms the in-app Admin Portal displays all employee accounts.
- [ ] Verify a newly registered account's profile is present in the intended Firebase project.
- [ ] Verify a new `activity_logs/{uid}` record appears in Realtime Database after registration. The logger has success/failure callbacks, but persistence must be checked in the configured project.
- [ ] Verify logout and session restoration.
- [ ] Verify attendance check-in/check-out and timesheet calculations.
- [ ] Verify daily reports and report history.
- [ ] Verify leave request create/edit/delete/status flows.
- [ ] Verify HR documents and profile/settings screens.
- [ ] Verify reminders/notifications and PDF export.
- [ ] Verify app behavior with network unavailable and restored, where applicable.

## Build artifact and submission

- [ ] Open the GitHub Actions tab and confirm the latest **Android build** workflow completed successfully.
- [ ] Download the `tekxai-tracker-debug-apk` artifact from the successful workflow run.
- [ ] Install that APK and do a final smoke test before sharing it.
- [ ] Submit the repository URL, APK (if requested), presentation and any required report through the instructor's official submission channel.
- [ ] Confirm the instructor's exact rubric, naming convention, deadline and required submission format.

## Important limitations

- A successful compile proves that source code compiles; it does not prove Firebase connectivity, security-rule correctness or all runtime workflows.
- A GitHub commit does not update an APK already installed on a phone.
- The current repository does not include a release-signing keystore. The CI artifact is a debug APK for evaluation/testing, not a signed production release.
- The official coursework rubric was not present in the materials available during this repository review. Coursework mapping in the README is therefore a best-effort project map, not a verified grading checklist.
