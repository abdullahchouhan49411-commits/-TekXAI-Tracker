package com.tekxai.tracker.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.tekxai.tracker.LeaveActivity;
import com.tekxai.tracker.R;
import com.tekxai.tracker.db.DatabaseHelper;
import com.tekxai.tracker.model.Attendance;
import com.tekxai.tracker.model.Report;
import com.tekxai.tracker.model.User;
import com.tekxai.tracker.util.SessionManager;
import com.tekxai.tracker.util.TimeUtils;
import com.tekxai.tracker.util.UiUtils;

import java.util.List;

public class DashboardFragment extends Fragment {

    private DatabaseHelper db;
    private User user;
    private Attendance today;

    private TextView tvGreeting, tvStatus, tvHours, tvMins, tvSecs, tvProgress, tvEmptyRecent;
    private ProgressBar progressDay;
    private Button btnCheckIn, btnBreak, btnCheckOut, btnLeaves;
    private LinearLayout statsContainer, teamContainer, empReportsContainer;
    private View cardTracker, cardRecent, cardTeam, cardCeoReport, cardEmpReports;
    private TextView tvCeoStatus, tvCeoSummaryPreview;
    private MaterialButton btnSubmitCeoReport;
    private RecyclerView rvRecent;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            updateTimer();
            handler.postDelayed(this, 1000);
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_dashboard, container, false);
        db = DatabaseHelper.getInstance(requireContext());

        tvGreeting = v.findViewById(R.id.tvGreeting);
        tvStatus = v.findViewById(R.id.tvStatus);
        tvHours = v.findViewById(R.id.tvHours);
        tvMins = v.findViewById(R.id.tvMins);
        tvSecs = v.findViewById(R.id.tvSecs);
        tvProgress = v.findViewById(R.id.tvProgress);
        tvEmptyRecent = v.findViewById(R.id.tvEmptyRecent);
        progressDay = v.findViewById(R.id.progressDay);
        btnCheckIn = v.findViewById(R.id.btnCheckIn);
        btnBreak = v.findViewById(R.id.btnBreak);
        btnCheckOut = v.findViewById(R.id.btnCheckOut);
        btnLeaves = v.findViewById(R.id.btnLeaves);
        btnLeaves.setOnClickListener(x -> startActivity(new Intent(requireContext(), LeaveActivity.class)));
        statsContainer = v.findViewById(R.id.statsContainer);
        teamContainer = v.findViewById(R.id.teamContainer);
        empReportsContainer = v.findViewById(R.id.empReportsContainer);
        cardTracker = v.findViewById(R.id.cardTracker);
        cardRecent = v.findViewById(R.id.cardRecent);
        cardTeam = v.findViewById(R.id.cardTeam);
        cardCeoReport = v.findViewById(R.id.cardCeoReport);
        cardEmpReports = v.findViewById(R.id.cardEmpReports);
        tvCeoStatus = v.findViewById(R.id.tvCeoStatus);
        tvCeoSummaryPreview = v.findViewById(R.id.tvCeoSummaryPreview);
        btnSubmitCeoReport = v.findViewById(R.id.btnSubmitCeoReport);

        rvRecent = v.findViewById(R.id.rvRecent);
        rvRecent.setLayoutManager(new LinearLayoutManager(requireContext()));

        btnCheckIn.setOnClickListener(x -> {
            if (today == null) {
                today = db.checkIn(user.id);
                Toast.makeText(requireContext(), "Checked in successfully!", Toast.LENGTH_SHORT).show();
            } else if (!today.isOpen()) {
                // Re-open shift if checked out
                today.checkOut = 0;
                db.updateAttendance(today);
                Toast.makeText(requireContext(), "Shift resumed! You are checked in again.", Toast.LENGTH_SHORT).show();
            }
            load();
        });

        btnBreak.setOnClickListener(x -> {
            if (today == null || !today.isOpen()) return;
            if (today.isOnBreak()) {
                today.breakMs += System.currentTimeMillis() - today.breakStart;
                today.breakStart = 0;
                Toast.makeText(requireContext(), "Work resumed from break", Toast.LENGTH_SHORT).show();
            } else {
                today.breakStart = System.currentTimeMillis();
                Toast.makeText(requireContext(), "Break started", Toast.LENGTH_SHORT).show();
            }
            db.updateAttendance(today);
            load();
        });

        btnCheckOut.setOnClickListener(x -> {
            if (today == null) return;

            if (today.isOpen()) {
                if (today.isOnBreak()) {
                    today.breakMs += System.currentTimeMillis() - today.breakStart;
                    today.breakStart = 0;
                }
                today.checkOut = System.currentTimeMillis();
                db.updateAttendance(today);
                Toast.makeText(requireContext(), "Checked out! Shift completed.", Toast.LENGTH_SHORT).show();
                load();
            } else {
                // Already checked out -> Show Final Shift Summary & Re-open option
                showShiftCompletedDialog();
            }
        });

        btnSubmitCeoReport.setOnClickListener(x -> showCeoSubmitDialog());
        return v;
    }

    private void showShiftCompletedDialog() {
        if (today == null) return;
        String details = "Date: " + TimeUtils.formatLongDay(today.date) + "\n"
                + "Check-In: " + TimeUtils.formatTime(today.checkIn) + "\n"
                + "Check-Out: " + TimeUtils.formatTime(today.checkOut) + "\n\n"
                + "Total Worked: " + TimeUtils.duration(today.workedMs()) + "\n"
                + "Total Breaks: " + TimeUtils.duration(today.totalBreakMs()) + "\n"
                + "Productive Hours: " + TimeUtils.duration(today.productiveMs()) + "\n\n"
                + "Status: Shift Completed (Final Checkout)";

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Final Shift Summary")
                .setMessage(details)
                .setPositiveButton("Resume Shift", (dialog, which) -> {
                    today.checkOut = 0;
                    db.updateAttendance(today);
                    Toast.makeText(requireContext(), "Shift resumed! Check-in is active.", Toast.LENGTH_SHORT).show();
                    load();
                })
                .setNeutralButton("Update Checkout Time", (dialog, which) -> {
                    today.checkOut = System.currentTimeMillis();
                    db.updateAttendance(today);
                    Toast.makeText(requireContext(), "Checkout time updated to now.", Toast.LENGTH_SHORT).show();
                    load();
                })
                .setNegativeButton("Close", null)
                .show();
    }

    @Override
    public void onResume() {
        super.onResume();
        load();
        handler.removeCallbacks(ticker);
        handler.post(ticker);
    }

    @Override
    public void onPause() {
        super.onPause();
        handler.removeCallbacks(ticker);
    }

    private void load() {
        if (!isAdded()) return;
        user = db.getUser(new SessionManager(requireContext()).getUserId());
        if (user == null) return;
        today = db.getAttendance(user.id, TimeUtils.today());
        tvGreeting.setText(user.isAdmin() ? "Admin Portal • Welcome " + user.name : "Welcome back, " + user.name);

        if (user.isAdmin()) {
            int pending = db.countPendingLeaves();
            btnLeaves.setText(pending > 0 ? "Review Leave Approvals (" + pending + " pending)" : "Review Leave Approvals");
        } else {
            btnLeaves.setText("Leave Requests");
        }

        if (user.isAdmin()) {
            statsContainer.setVisibility(View.VISIBLE);
            cardTracker.setVisibility(View.GONE);
            cardRecent.setVisibility(View.GONE);
            cardTeam.setVisibility(View.VISIBLE);
            cardCeoReport.setVisibility(View.VISIBLE);
            cardEmpReports.setVisibility(View.VISIBLE);

            loadAdminStats();
            loadTeam();
            loadCeoReport();
            loadEmployeeReports();
            return;
        } else {
            statsContainer.setVisibility(View.VISIBLE);
            cardTracker.setVisibility(View.VISIBLE);
            cardRecent.setVisibility(View.VISIBLE);
            cardTeam.setVisibility(View.GONE);
            cardCeoReport.setVisibility(View.GONE);
            cardEmpReports.setVisibility(View.GONE);
        }

        // employee stats
        String[] month = TimeUtils.monthRange(0);
        List<Attendance> monthList = db.getAttendanceRange(user.id, month[0], month[1]);
        long lateTotal = 0;
        for (Attendance a : monthList) lateTotal += TimeUtils.lateMinutes(a.checkIn, user.shiftStart);
        UiUtils.renderStats(requireContext(), statsContainer,
                new UiUtils.StatItem(R.drawable.ic_timer,
                        today == null ? "--" : TimeUtils.formatTime(today.checkIn), "Latest Check-in"),
                new UiUtils.StatItem(R.drawable.ic_calendar,
                        String.valueOf(monthList.size()), "Working Days (month)"),
                new UiUtils.StatItem(R.drawable.ic_check,
                        String.valueOf(db.countSubmitted(user.id)), "Reports Submitted"),
                new UiUtils.StatItem(R.drawable.ic_clock,
                        lateTotal + " min", "Late Minutes (month)"));

        // recent timesheet
        List<Attendance> recent = db.getRecentAttendance(user.id, 5);
        rvRecent.setAdapter(new AttendanceAdapter(recent, user.shiftStart));
        tvEmptyRecent.setVisibility(recent.isEmpty() ? View.VISIBLE : View.GONE);

        updateButtons();
        updateTimer();
    }

    private void loadAdminStats() {
        List<User> employees = db.getEmployees();
        String todayStr = TimeUtils.today();
        int activeCount = 0;
        int reportsSubmittedToday = 0;
        for (User e : employees) {
            Attendance a = db.getAttendance(e.id, todayStr);
            if (a != null) activeCount++;
            Report r = db.getReport(e.id, todayStr);
            if (r != null && r.isSubmitted()) reportsSubmittedToday++;
        }
        int pendingLeaves = db.countPendingLeaves();

        UiUtils.renderStats(requireContext(), statsContainer,
                new UiUtils.StatItem(R.drawable.ic_person, String.valueOf(employees.size()), "Total Employees"),
                new UiUtils.StatItem(R.drawable.ic_check, activeCount + " / " + employees.size(), "Working Today"),
                new UiUtils.StatItem(R.drawable.ic_report, reportsSubmittedToday + " Submitted", "Reports Today"),
                new UiUtils.StatItem(R.drawable.ic_calendar, String.valueOf(pendingLeaves), "Pending Leaves"));
    }

    private void loadCeoReport() {
        String todayStr = TimeUtils.today();
        boolean submitted = db.isCeoReportSubmitted(todayStr);
        String summary = db.getCeoReportSummary(todayStr);

        if (submitted) {
            tvCeoStatus.setText("SUBMITTED TO CEO");
            tvCeoStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.success));
            tvCeoStatus.setBackgroundResource(R.drawable.bg_chip);
            tvCeoSummaryPreview.setText("✓ " + summary);
            btnSubmitCeoReport.setText("Update Executive Summary to CEO");
        } else {
            tvCeoStatus.setText("READY TO SUBMIT");
            tvCeoStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.warning));
            tvCeoStatus.setBackgroundResource(R.drawable.bg_chip);
            tvCeoSummaryPreview.setText("Executive Summary Pending. Click below to compile and send today's progress to CEO.");
            btnSubmitCeoReport.setText("Submit Consolidated Report to CEO");
        }
    }

    private void showCeoSubmitDialog() {
        String todayStr = TimeUtils.today();
        List<User> employees = db.getEmployees();
        int activeCount = 0;
        int reportsCount = 0;
        StringBuilder reportDetails = new StringBuilder();
        for (User e : employees) {
            Attendance a = db.getAttendance(e.id, todayStr);
            if (a != null) activeCount++;
            Report r = db.getReport(e.id, todayStr);
            if (r != null && r.isSubmitted()) {
                reportsCount++;
                reportDetails.append("\n• ").append(e.name).append(" (").append(e.department).append("): ")
                        .append(r.notes);
            }
        }

        String defaultSummary = db.getCeoReportSummary(todayStr);
        if (defaultSummary.isEmpty()) {
            defaultSummary = "Executive Daily Report - " + TimeUtils.formatLongDay(todayStr) + "\n"
                    + "Total Team: " + employees.size() + " | Active Today: " + activeCount + "\n"
                    + "Reports Received: " + reportsCount + " | Pending Leaves: " + db.countPendingLeaves() + "\n\n"
                    + "Employee Highlights:" + (reportDetails.length() > 0 ? reportDetails.toString() : "\n• All tasks progressing smoothly.") + "\n\n"
                    + "Executive Remarks: Team performance is optimal and deliverables are on schedule.";
        }

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_report, null);
        TextInputLayout til = dialogView.findViewById(R.id.til);
        TextInputEditText etText = dialogView.findViewById(R.id.etText);
        TextView tvActLabel = dialogView.findViewById(R.id.tvActLabel);
        LinearLayout activityContainer = dialogView.findViewById(R.id.activityContainer);

        til.setHint("Executive Report Summary for CEO");
        etText.setText(defaultSummary);
        tvActLabel.setVisibility(View.GONE);
        activityContainer.setVisibility(View.GONE);

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Submit Executive Report to CEO")
                .setView(dialogView)
                .setPositiveButton("Submit to CEO", null)
                .setNegativeButton("Cancel", null)
                .create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(x -> {
            String text = String.valueOf(etText.getText()).trim();
            if (text.isEmpty()) {
                til.setError("Report content cannot be empty");
                return;
            }
            db.submitCeoReport(todayStr, text);
            Toast.makeText(requireContext(), "Executive report submitted to CEO successfully!", Toast.LENGTH_LONG).show();
            dialog.dismiss();
            load();
        });
    }

    private void loadEmployeeReports() {
        empReportsContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        String todayStr = TimeUtils.today();

        for (User e : db.getEmployees()) {
            Report r = db.getReport(e.id, todayStr);
            View row = inflater.inflate(R.layout.item_team_member, empReportsContainer, false);

            ((TextView) row.findViewById(R.id.tvInitials)).setText(e.initials());
            ((TextView) row.findViewById(R.id.tvName)).setText(e.name);

            TextView tvDept = row.findViewById(R.id.tvDept);
            TextView tvState = row.findViewById(R.id.tvState);
            TextView tvHours = row.findViewById(R.id.tvHours);

            if (r == null) {
                tvDept.setText("No report or agenda submitted yet");
                tvState.setText("Pending");
                tvState.setTextColor(ContextCompat.getColor(requireContext(), R.color.warning));
                tvHours.setText("--");
            } else if (r.isSubmitted()) {
                tvDept.setText("Notes: " + (r.notes.isEmpty() ? "Task completed" : r.notes));
                tvState.setText("Submitted");
                tvState.setTextColor(ContextCompat.getColor(requireContext(), R.color.success));
                tvHours.setText(TimeUtils.duration(r.hoursMs));
            } else {
                tvDept.setText("Agenda: " + r.agenda);
                tvState.setText("Agenda Sent");
                tvState.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary));
                tvHours.setText("Agenda Only");
            }
            empReportsContainer.addView(row);
        }
    }

    private void updateButtons() {
        boolean notStarted = today == null;
        boolean open = today != null && today.isOpen();

        if (notStarted) {
            btnCheckIn.setEnabled(true);
            btnCheckIn.setText("Check In");
            btnBreak.setEnabled(false);
            btnBreak.setText("Take Break");
            btnCheckOut.setEnabled(false);
            btnCheckOut.setText("Check Out");
        } else if (open) {
            btnCheckIn.setEnabled(false);
            btnCheckIn.setText("Checked In");
            btnBreak.setEnabled(true);
            btnBreak.setText(today.isOnBreak() ? "Resume Work" : "Take Break");
            btnCheckOut.setEnabled(true);
            btnCheckOut.setText("Check Out");
        } else {
            // Checked Out (Shift Completed) - Flexible Re-open & Summary Options!
            btnCheckIn.setEnabled(true);
            btnCheckIn.setText("Resume Shift");
            btnBreak.setEnabled(false);
            btnBreak.setText("Shift Ended");
            btnCheckOut.setEnabled(true);
            btnCheckOut.setText("Shift Details");
        }
    }

    private void updateTimer() {
        if (!isAdded() || user == null || user.isAdmin()) return;
        long worked = today == null ? 0 : today.workedMs();
        long totalSec = worked / 1000;
        tvHours.setText(TimeUtils.two(totalSec / 3600));
        tvMins.setText(TimeUtils.two((totalSec % 3600) / 60));
        tvSecs.setText(TimeUtils.two(totalSec % 60));

        int pct = (int) Math.min(100, worked * 100 / TimeUtils.SHIFT_TARGET_MS);
        progressDay.setProgress(pct);
        tvProgress.setText(pct + "% of 8h");

        String status;
        int color;
        if (today == null) {
            status = "NOT STARTED";
            color = R.color.text_secondary;
        } else if (!today.isOpen()) {
            status = "COMPLETED";
            color = R.color.success;
        } else if (today.isOnBreak()) {
            status = "ON BREAK";
            color = R.color.warning;
        } else {
            status = "WORKING";
            color = R.color.primary;
        }
        tvStatus.setText(status);
        tvStatus.setTextColor(ContextCompat.getColor(requireContext(), color));
    }

    private void loadTeam() {
        teamContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        for (User e : db.getEmployees()) {
            Attendance a = db.getAttendance(e.id, TimeUtils.today());
            View row = inflater.inflate(R.layout.item_team_member, teamContainer, false);
            ((TextView) row.findViewById(R.id.tvInitials)).setText(e.initials());
            ((TextView) row.findViewById(R.id.tvName)).setText(e.name);
            ((TextView) row.findViewById(R.id.tvDept)).setText(e.department + " • " + e.shiftName);

            String state;
            int color;
            if (a == null) {
                state = "Absent";
                color = R.color.danger;
            } else if (!a.isOpen()) {
                state = "Completed";
                color = R.color.success;
            } else if (a.isOnBreak()) {
                state = "On break";
                color = R.color.warning;
            } else {
                state = "Working";
                color = R.color.primary;
            }
            TextView tvState = row.findViewById(R.id.tvState);
            tvState.setText(state);
            tvState.setTextColor(ContextCompat.getColor(requireContext(), color));
            ((TextView) row.findViewById(R.id.tvHours)).setText(
                    a == null ? "0h 0m" : TimeUtils.duration(a.workedMs()));
            teamContainer.addView(row);
        }
    }
}
