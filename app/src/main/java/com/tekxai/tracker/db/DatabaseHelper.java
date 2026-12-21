package com.tekxai.tracker.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.tekxai.tracker.model.Attendance;
import com.tekxai.tracker.model.HrDocument;
import com.tekxai.tracker.model.Leave;
import com.tekxai.tracker.model.Report;
import com.tekxai.tracker.model.User;
import com.tekxai.tracker.util.Constants;
import com.tekxai.tracker.util.TimeUtils;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Local SQLite database for users, attendance (timesheet), daily reports and HR documents.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "tek_tracker.db";
    private static final int DB_VERSION = 5;
    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context ctx) {
        if (instance == null) instance = new DatabaseHelper(ctx.getApplicationContext());
        return instance;
    }

    private DatabaseHelper(Context ctx) {
        super(ctx, DB_NAME, null, DB_VERSION);
    }

    private static final String CREATE_LEAVES = "CREATE TABLE IF NOT EXISTS leaves (id INTEGER PRIMARY KEY AUTOINCREMENT, "
            + "user_id INTEGER, start_date TEXT, end_date TEXT, type TEXT, reason TEXT, status TEXT)";
    private static final String CREATE_CEO_REPORTS = "CREATE TABLE IF NOT EXISTS ceo_reports (id INTEGER PRIMARY KEY AUTOINCREMENT, "
            + "date TEXT UNIQUE, summary TEXT, submitted_at INTEGER, status TEXT)";

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, email TEXT UNIQUE, "
                + "password TEXT, role TEXT, department TEXT, shift_name TEXT, shift_start TEXT, shift_end TEXT)");
        db.execSQL("CREATE TABLE attendance (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER, date TEXT, "
                + "check_in INTEGER, check_out INTEGER DEFAULT 0, break_ms INTEGER DEFAULT 0, "
                + "break_start INTEGER DEFAULT 0, idle_ms INTEGER DEFAULT 0)");
        db.execSQL("CREATE TABLE reports (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER, date TEXT, "
                + "agenda TEXT, notes TEXT, activities TEXT, hours_ms INTEGER DEFAULT 0, status TEXT, "
                + "UNIQUE(user_id, date))");
        db.execSQL("CREATE TABLE documents (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, category TEXT, content TEXT)");
        db.execSQL(CREATE_LEAVES);
        db.execSQL(CREATE_CEO_REPORTS);
        seed(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) db.execSQL(CREATE_LEAVES);
        if (oldVersion < 3) db.execSQL(CREATE_CEO_REPORTS);
        if (oldVersion < 4) {
            db.execSQL("UPDATE users SET password='' WHERE email NOT IN " +
                    "('saad@tekxai.com','ayesha@tekxai.com','admin@tekxai.com')");
        }
        if (oldVersion < 5) {
            // Store only SHA-256 hashes for seeded demo credentials, never plaintext.
            db.execSQL("UPDATE users SET password='8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92' WHERE email IN ('saad@tekxai.com','ayesha@tekxai.com')");
            db.execSQL("UPDATE users SET password='240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9' WHERE email='admin@tekxai.com'");
            db.execSQL("UPDATE users SET password='' WHERE email NOT IN ('saad@tekxai.com','ayesha@tekxai.com','admin@tekxai.com')");
        }
    }

    // ---------------------------------------------------------------- seed data

    private void seed(SQLiteDatabase db) {
        long saad = insertUser(db, "Saad Hashmi", "saad@tekxai.com", "8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92", "EMPLOYEE",
                "Marketing", "Marketing Morning", "04:30", "12:30");
        long ayesha = insertUser(db, "Ayesha Khan", "ayesha@tekxai.com", "8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92", "EMPLOYEE",
                "Sales", "Sales Evening", "14:00", "22:00");
        insertUser(db, "Admin Manager", "admin@tekxai.com", "240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9", "ADMIN",
                "Management", "General", "09:00", "17:00");

        seedHistory(db, saad, 4, 30);
        seedHistory(db, ayesha, 14, 0);
        seedLeaves(db, saad, ayesha);

        insertDocument(db, "Employee NDA", "Employment · Non-Disclosure Agreement",
                "This Non-Disclosure Agreement is between TekXAI and the employee. The employee agrees "
                        + "not to disclose any confidential information, client data, pricing or internal "
                        + "processes during or after employment.");
        insertDocument(db, "Employment Contract", "Employment · Employment Contract",
                "Position: As per offer letter.\nProbation: 3 months.\nWorking hours: 8 hours per day as per "
                        + "assigned shift.\nNotice period: 30 days by either party.");
        insertDocument(db, "Confirmation Letter", "Employment · Confirmation Letter",
                "We are pleased to confirm your employment with TekXAI after successful completion of "
                        + "your probation period. Congratulations and welcome to the team!");
        insertDocument(db, "Job Description", "Job Description · Marketing Executive",
                "Responsibilities: lead generation, follow-ups on calls and email, SMS and social media "
                        + "outreach, quotation and invoice sending, closing deals, and submitting daily reports.");
        insertDocument(db, "Company Policy", "Policies · Attendance & Conduct",
                "Employees must check in on time, record breaks honestly and submit the daily agenda "
                        + "and report every working day.");
    }

    private void seedHistory(SQLiteDatabase db, long userId, int startHour, int startMin) {
        for (int d = 1; d <= 6; d++) {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_YEAR, -d);
            cal.set(Calendar.HOUR_OF_DAY, startHour);
            cal.set(Calendar.MINUTE, startMin);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);

            long checkIn = cal.getTimeInMillis() + (d % 3) * 7 * TimeUtils.MINUTE;
            long worked = 8 * TimeUtils.HOUR + (d % 3) * 10 * TimeUtils.MINUTE;
            long breakMs = 30 * TimeUtils.MINUTE;
            long idle = (d % 4) * 20 * TimeUtils.MINUTE;
            String date = TimeUtils.dateKey(checkIn);

            ContentValues a = new ContentValues();
            a.put("user_id", userId);
            a.put("date", date);
            a.put("check_in", checkIn);
            a.put("check_out", checkIn + worked + breakMs);
            a.put("break_ms", breakMs);
            a.put("break_start", 0);
            a.put("idle_ms", idle);
            db.insert("attendance", null, a);

            StringBuilder acts = new StringBuilder();
            for (int i = 0; i < 4 + (d % 4); i++) {
                if (i > 0) acts.append(",");
                acts.append(Constants.SALES_ACTIVITIES[(i + d) % Constants.SALES_ACTIVITIES.length]);
            }
            ContentValues r = new ContentValues();
            r.put("user_id", userId);
            r.put("date", date);
            r.put("agenda", "Follow up with pending leads and send quotations.");
            r.put("notes", "1 done, 0 pending");
            r.put("activities", acts.toString());
            r.put("hours_ms", worked);
            r.put("status", Report.STATUS_SUBMITTED);
            db.insert("reports", null, r);
        }
    }

    private long insertUser(SQLiteDatabase db, String name, String email, String pass, String role,
                            String dept, String shiftName, String start, String end) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("email", email);
        v.put("password", pass);
        v.put("role", role);
        v.put("department", dept);
        v.put("shift_name", shiftName);
        v.put("shift_start", start);
        v.put("shift_end", end);
        return db.insert("users", null, v);
    }

    private void insertDocument(SQLiteDatabase db, String title, String category, String content) {
        ContentValues v = new ContentValues();
        v.put("title", title);
        v.put("category", category);
        v.put("content", content);
        db.insert("documents", null, v);
    }

    // ------------------------------------------------------------------- users

    public User login(String email, String password) {
        try (Cursor c = getReadableDatabase().query("users", null, "email=? AND password=?",
                new String[]{email, hashPassword(password)}, null, null, null)) {
            return c.moveToFirst() ? mapUser(c) : null;
        }
    }

    private String hashPassword(String raw) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(
                    (raw == null ? "" : raw).getBytes(StandardCharsets.UTF_8));
            StringBuilder out = new StringBuilder();
            for (byte b : digest) out.append(String.format(Locale.US, "%02x", b & 0xff));
            return out.toString();
        } catch (java.security.NoSuchAlgorithmException error) {
            android.util.Log.e("DatabaseHelper", "SHA-256 is unavailable", error);
            return "";
        }
    }

    public User getUser(int id) {
        try (Cursor c = getReadableDatabase().query("users", null, "id=?",
                new String[]{String.valueOf(id)}, null, null, null)) {
            return c.moveToFirst() ? mapUser(c) : null;
        }
    }

    public List<User> getEmployees() {
        List<User> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query("users", null, "role=?",
                new String[]{"EMPLOYEE"}, null, null, "name ASC")) {
            while (c.moveToNext()) list.add(mapUser(c));
        }
        return list;
    }

    private User mapUser(Cursor c) {
        User u = new User();
        u.id = c.getInt(c.getColumnIndexOrThrow("id"));
        u.name = c.getString(c.getColumnIndexOrThrow("name"));
        u.email = c.getString(c.getColumnIndexOrThrow("email"));
        u.role = c.getString(c.getColumnIndexOrThrow("role"));
        u.department = c.getString(c.getColumnIndexOrThrow("department"));
        u.shiftName = c.getString(c.getColumnIndexOrThrow("shift_name"));
        u.shiftStart = c.getString(c.getColumnIndexOrThrow("shift_start"));
        u.shiftEnd = c.getString(c.getColumnIndexOrThrow("shift_end"));
        return u;
    }

    // -------------------------------------------------------------- attendance

    public Attendance getAttendance(int userId, String date) {
        try (Cursor c = getReadableDatabase().query("attendance", null, "user_id=? AND date=?",
                new String[]{String.valueOf(userId), date}, null, null, "id DESC")) {
            return c.moveToFirst() ? mapAttendance(c) : null;
        }
    }

    public Attendance checkIn(int userId) {
        String today = TimeUtils.today();
        Attendance existing = getAttendance(userId, today);
        if (existing != null) {
            return existing;
        }
        Attendance a = new Attendance();
        a.userId = userId;
        a.checkIn = System.currentTimeMillis();
        a.date = today;
        ContentValues v = new ContentValues();
        v.put("user_id", a.userId);
        v.put("date", a.date);
        v.put("check_in", a.checkIn);
        a.id = (int) getWritableDatabase().insert("attendance", null, v);
        return a;
    }

    public void updateAttendance(Attendance a) {
        ContentValues v = new ContentValues();
        v.put("check_out", a.checkOut);
        v.put("break_ms", a.breakMs);
        v.put("break_start", a.breakStart);
        v.put("idle_ms", a.idleMs);
        getWritableDatabase().update("attendance", v, "id=?", new String[]{String.valueOf(a.id)});
    }

    public List<Attendance> getAttendanceRange(int userId, String startDate, String endDate) {
        List<Attendance> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query("attendance", null,
                "user_id=? AND date BETWEEN ? AND ?",
                new String[]{String.valueOf(userId), startDate, endDate}, null, null, "date DESC")) {
            while (c.moveToNext()) list.add(mapAttendance(c));
        }
        return list;
    }

    public List<Attendance> getRecentAttendance(int userId, int limit) {
        List<Attendance> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query("attendance", null, "user_id=?",
                new String[]{String.valueOf(userId)}, null, null, "date DESC", String.valueOf(limit))) {
            while (c.moveToNext()) list.add(mapAttendance(c));
        }
        return list;
    }

    private Attendance mapAttendance(Cursor c) {
        Attendance a = new Attendance();
        a.id = c.getInt(c.getColumnIndexOrThrow("id"));
        a.userId = c.getInt(c.getColumnIndexOrThrow("user_id"));
        a.date = c.getString(c.getColumnIndexOrThrow("date"));
        a.checkIn = c.getLong(c.getColumnIndexOrThrow("check_in"));
        a.checkOut = c.getLong(c.getColumnIndexOrThrow("check_out"));
        a.breakMs = c.getLong(c.getColumnIndexOrThrow("break_ms"));
        a.breakStart = c.getLong(c.getColumnIndexOrThrow("break_start"));
        a.idleMs = c.getLong(c.getColumnIndexOrThrow("idle_ms"));
        return a;
    }

    // ----------------------------------------------------------------- reports

    public Report getReport(int userId, String date) {
        try (Cursor c = getReadableDatabase().query("reports", null, "user_id=? AND date=?",
                new String[]{String.valueOf(userId), date}, null, null, null)) {
            return c.moveToFirst() ? mapReport(c) : null;
        }
    }

    public void saveAgenda(int userId, String date, String agenda) {
        ContentValues v = new ContentValues();
        v.put("agenda", agenda);
        if (getReport(userId, date) == null) {
            v.put("user_id", userId);
            v.put("date", date);
            v.put("notes", "");
            v.put("activities", "");
            v.put("status", Report.STATUS_AGENDA);
            getWritableDatabase().insert("reports", null, v);
        } else {
            getWritableDatabase().update("reports", v, "user_id=? AND date=?",
                    new String[]{String.valueOf(userId), date});
        }
    }

    public void submitReport(int userId, String date, String notes, String activities, long hoursMs) {
        if (getReport(userId, date) == null) saveAgenda(userId, date, "");
        ContentValues v = new ContentValues();
        v.put("notes", notes);
        v.put("activities", activities);
        v.put("hours_ms", hoursMs);
        v.put("status", Report.STATUS_SUBMITTED);
        getWritableDatabase().update("reports", v, "user_id=? AND date=?",
                new String[]{String.valueOf(userId), date});
    }

    public List<Report> getReports(int userId) {
        List<Report> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query("reports", null, "user_id=?",
                new String[]{String.valueOf(userId)}, null, null, "date DESC")) {
            while (c.moveToNext()) list.add(mapReport(c));
        }
        return list;
    }

    public List<Report> getAllReports() {
        List<Report> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query("reports", null, null,
                null, null, null, "date DESC, id DESC")) {
            while (c.moveToNext()) list.add(mapReport(c));
        }
        return list;
    }

    public int countSubmitted(int userId) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM reports WHERE user_id=? AND status=?",
                new String[]{String.valueOf(userId), Report.STATUS_SUBMITTED})) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    private Report mapReport(Cursor c) {
        Report r = new Report();
        r.id = c.getInt(c.getColumnIndexOrThrow("id"));
        r.userId = c.getInt(c.getColumnIndexOrThrow("user_id"));
        r.date = c.getString(c.getColumnIndexOrThrow("date"));
        r.agenda = c.getString(c.getColumnIndexOrThrow("agenda"));
        r.notes = c.getString(c.getColumnIndexOrThrow("notes"));
        r.activities = c.getString(c.getColumnIndexOrThrow("activities"));
        r.hoursMs = c.getLong(c.getColumnIndexOrThrow("hours_ms"));
        r.status = c.getString(c.getColumnIndexOrThrow("status"));
        return r;
    }

    // --------------------------------------------------------------- documents

    public List<HrDocument> getDocuments() {
        List<HrDocument> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query("documents", null, null, null, null, null, "id ASC")) {
            while (c.moveToNext()) {
                HrDocument d = new HrDocument();
                d.id = c.getInt(c.getColumnIndexOrThrow("id"));
                d.title = c.getString(c.getColumnIndexOrThrow("title"));
                d.category = c.getString(c.getColumnIndexOrThrow("category"));
                d.content = c.getString(c.getColumnIndexOrThrow("content"));
                list.add(d);
            }
        }
        return list;
    }

    // ------------------------------------------------------------------ leaves

    private void seedLeaves(SQLiteDatabase db, long saad, long ayesha) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, -20);
        String s1 = TimeUtils.dateKey(c.getTimeInMillis());
        c.add(Calendar.DAY_OF_YEAR, 1);
        String e1 = TimeUtils.dateKey(c.getTimeInMillis());
        insertLeave(db, saad, s1, e1, "Sick Leave", "Fever and flu", Leave.APPROVED);

        c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, 5);
        String s2 = TimeUtils.dateKey(c.getTimeInMillis());
        c.add(Calendar.DAY_OF_YEAR, 1);
        String e2 = TimeUtils.dateKey(c.getTimeInMillis());
        insertLeave(db, ayesha, s2, e2, "Casual Leave", "Family function", Leave.PENDING);
    }

    private void insertLeave(SQLiteDatabase db, long userId, String start, String end,
                             String type, String reason, String status) {
        ContentValues v = new ContentValues();
        v.put("user_id", userId);
        v.put("start_date", start);
        v.put("end_date", end);
        v.put("type", type);
        v.put("reason", reason);
        v.put("status", status);
        db.insert("leaves", null, v);
    }

    public boolean addLeave(int userId, String start, String end, String type, String reason) {
        try {
            ContentValues v = new ContentValues();
            v.put("user_id", userId); v.put("start_date", start); v.put("end_date", end);
            v.put("type", type); v.put("reason", reason); v.put("status", Leave.PENDING);
            return getWritableDatabase().insert("leaves", null, v) != -1;
        } catch (SQLException error) {
            android.util.Log.e("DatabaseHelper", "Could not create leave request", error);
            return false;
        }
    }

    public void updateLeaveStatus(int leaveId, String status) {
        try {
            ContentValues v = new ContentValues();
            v.put("status", status);
            getWritableDatabase().update("leaves", v, "id=?", new String[]{String.valueOf(leaveId)});
        } catch (SQLException error) {
            android.util.Log.e("DatabaseHelper", "Could not update leave status", error);
        }
    }

    /** Update only the owner's pending leave request. */
    public boolean updateLeave(int leaveId, int userId, String start, String end,
                               String type, String reason) {
        ContentValues v = new ContentValues();
        v.put("start_date", start);
        v.put("end_date", end);
        v.put("type", type);
        v.put("reason", reason);
        try {
            int rows = getWritableDatabase().update(
                    "leaves", v,
                    "id=? AND user_id=? AND status=?",
                    new String[]{String.valueOf(leaveId), String.valueOf(userId), Leave.PENDING}
            );
            return rows > 0;
        } catch (SQLException error) {
            android.util.Log.e("DatabaseHelper", "Could not update leave request", error);
            return false;
        }
    }

    /** Delete only the owner's pending leave request. */
    public boolean deleteLeave(int leaveId, int userId) {
        try {
            int rows = getWritableDatabase().delete(
                    "leaves",
                    "id=? AND user_id=? AND status=?",
                    new String[]{String.valueOf(leaveId), String.valueOf(userId), Leave.PENDING}
            );
            return rows > 0;
        } catch (SQLException error) {
            android.util.Log.e("DatabaseHelper", "Could not delete leave request", error);
            return false;
        }
    }

    public List<Leave> getLeaves(int userId) {
        return queryLeaves("SELECT l.*, u.name AS user_name FROM leaves l JOIN users u ON u.id = l.user_id "
                + "WHERE l.user_id = ? ORDER BY l.start_date DESC", new String[]{String.valueOf(userId)});
    }

    /** All employees' requests for the admin; pending ones come first. */
    public List<Leave> getAllLeaves() {
        return queryLeaves("SELECT l.*, u.name AS user_name FROM leaves l JOIN users u ON u.id = l.user_id "
                + "ORDER BY CASE l.status WHEN 'PENDING' THEN 0 ELSE 1 END, l.start_date DESC", null);
    }

    public int countPendingLeaves() {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM leaves WHERE status=?", new String[]{Leave.PENDING})) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    private List<Leave> queryLeaves(String sql, String[] args) {
        List<Leave> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(sql, args)) {
            while (c.moveToNext()) {
                Leave l = new Leave();
                l.id = c.getInt(c.getColumnIndexOrThrow("id"));
                l.userId = c.getInt(c.getColumnIndexOrThrow("user_id"));
                l.userName = c.getString(c.getColumnIndexOrThrow("user_name"));
                l.startDate = c.getString(c.getColumnIndexOrThrow("start_date"));
                l.endDate = c.getString(c.getColumnIndexOrThrow("end_date"));
                l.type = c.getString(c.getColumnIndexOrThrow("type"));
                l.reason = c.getString(c.getColumnIndexOrThrow("reason"));
                l.status = c.getString(c.getColumnIndexOrThrow("status"));
                list.add(l);
            }
        } catch (SQLException error) {
            android.util.Log.e("DatabaseHelper", "Could not read leave requests", error);
        }
        return list;
    }

    // ------------------------------------------------------------- CEO & Admin

    public void submitCeoReport(String date, String summary) {
        ContentValues v = new ContentValues();
        v.put("date", date);
        v.put("summary", summary);
        v.put("submitted_at", System.currentTimeMillis());
        v.put("status", "SUBMITTED");
        getWritableDatabase().insertWithOnConflict("ceo_reports", null, v, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public boolean isCeoReportSubmitted(String date) {
        try (Cursor c = getReadableDatabase().query("ceo_reports", new String[]{"status"}, "date=? AND status=?",
                new String[]{date, "SUBMITTED"}, null, null, null)) {
            return c.moveToFirst();
        }
    }

    public String getCeoReportSummary(String date) {
        try (Cursor c = getReadableDatabase().query("ceo_reports", new String[]{"summary"}, "date=?",
                new String[]{date}, null, null, null)) {
            return c.moveToFirst() ? c.getString(0) : "";
        }
    }

    public List<Report> getAllTodayReports(String date) {
        List<Report> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query("reports", null, "date=?",
                new String[]{date}, null, null, "id DESC")) {
            while (c.moveToNext()) list.add(mapReport(c));
        }
        return list;
    }

    /** Register a local employee record so existing offline attendance screens can use the account. */
    public long registerEmployee(String name, String email, String password, String department) {
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("email", email);
        // Firebase Authentication owns the real credential; never persist it in SQLite.
        values.put("password", "");
        values.put("role", "EMPLOYEE");
        values.put("department", department);
        values.put("shift_name", "General");
        values.put("shift_start", "09:00");
        values.put("shift_end", "17:00");
        return getWritableDatabase().insertWithOnConflict("users", null, values, SQLiteDatabase.CONFLICT_IGNORE);
    }

    public User findUserByEmail(String email) {
        try (Cursor c = getReadableDatabase().query("users", null, "email=?",
                new String[]{email}, null, null, null)) {
            return c.moveToFirst() ? mapUser(c) : null;
        }
    }
}
