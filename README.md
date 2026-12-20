# TekXAI Tracker - Employee Tracking & Reporting App (Java, Android)

## Open in Android Studio
1. Unzip the project.
2. Android Studio -> File -> Open -> select the `TekTracker` folder (the one with settings.gradle).
3. Wait for Gradle Sync (internet needed the first time). Use JDK 17 (Android Studio's bundled JDK is fine).
   If it asks to update the Android Gradle Plugin, click "Update" / accept.
4. Press Run on an emulator or a real phone.

## Demo logins
| Role     | Email             | Password |
|----------|-------------------|----------|
| Employee | saad@tekxai.com   | 123456   |
| Employee | ayesha@tekxai.com | 123456   |
| Admin    | admin@tekxai.com  | admin123 |

(Login screen has quick-fill buttons for Employee / Admin.)

## Features
- Login with session handling + role based home (Employee / Admin)
- Dashboard: live time tracker (HH:MM:SS), Check In / Take Break / Check Out, 8h progress, stats, recent timesheet
- Timesheet: shift info, working days, late count/minutes, weekly & monthly view with prev/next,
  total / break / idle / productive hours
- Daily Report: submit agenda, then submit report with sales activities (chips), report history
- HR Documents: employment documents with viewer dialog
- Admin: Team Overview (who is working / on break / completed / absent today)
- Leave Requests: employee applies (type, dates, reason); admin approves / rejects (pending count on dashboard)
- Monthly PDF report: Timesheet -> "Export Monthly Report (PDF)" (summary + daily table, share/save)
- Reminders & notifications: check-in reminder before shift, check-out + daily-report reminder at shift end
  (toggle + "Send test notification" in Profile; Android 13+ asks notification permission)
- Profile, Dark mode toggle, Logout
- Local SQLite database with seeded demo data

## Structure (MVC-style)
- `model/`  User, Attendance, Report, HrDocument
- `db/`     DatabaseHelper (SQLiteOpenHelper)
- `ui/`     Fragments + RecyclerView adapters
- `util/`   TimeUtils, SessionManager, UiUtils, Constants
- `LoginActivity`, `MainActivity` (BottomNavigationView + Fragments)

## Tech
Java 17, AndroidX, Material Components 3, RecyclerView, SQLite. minSdk 24, targetSdk 34.
