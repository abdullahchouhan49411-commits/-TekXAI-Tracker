package com.tekxai.tracker.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.tekxai.tracker.R;
import com.tekxai.tracker.db.DatabaseHelper;
import com.tekxai.tracker.model.Attendance;
import com.tekxai.tracker.model.Report;
import com.tekxai.tracker.model.User;
import com.tekxai.tracker.util.Constants;
import com.tekxai.tracker.util.PdfReportGenerator;
import com.tekxai.tracker.util.SessionManager;
import com.tekxai.tracker.util.TimeUtils;
import com.tekxai.tracker.util.UiUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ReportsFragment extends Fragment {

    private DatabaseHelper db;
    private User user;
    private TextView tvHeaderTitle, tvHeaderSub;
    private MaterialButton btnAction;
    private LinearLayout statsContainer;
    private RecyclerView rvReports;
    private TextView tvEmpty;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_reports, container, false);
        db = DatabaseHelper.getInstance(requireContext());
        user = db.getUser(new SessionManager(requireContext()).getUserId());

        tvHeaderTitle = v.findViewById(R.id.tvHeaderTitle);
        tvHeaderSub = v.findViewById(R.id.tvHeaderSub);
        btnAction = v.findViewById(R.id.btnAction);
        statsContainer = v.findViewById(R.id.statsContainer);
        rvReports = v.findViewById(R.id.rvReports);
        tvEmpty = v.findViewById(R.id.tvEmpty);
        rvReports.setLayoutManager(new LinearLayoutManager(requireContext()));
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        if (!isAdded() || user == null) return;
        String today = TimeUtils.today();

        if (user.isAdmin()) {
            if (tvHeaderTitle != null) tvHeaderTitle.setText("Employee Performance & Audit");
            if (tvHeaderSub != null) tvHeaderSub.setText("Review team daily reports, agendas, & export consolidated PDF");

            btnAction.setText("Export Consolidated PDF Report");
            btnAction.setEnabled(true);
            btnAction.setOnClickListener(v -> exportAdminPdf());

            List<User> employees = db.getEmployees();
            List<Report> allReports = db.getAllReports();
            int totalSubmitted = 0;
            for (Report r : allReports) {
                if (r.isSubmitted()) totalSubmitted++;
            }

            UiUtils.renderStats(requireContext(), statsContainer,
                    new UiUtils.StatItem(R.drawable.ic_person, String.valueOf(employees.size()), "Total Team"),
                    new UiUtils.StatItem(R.drawable.ic_check, String.valueOf(totalSubmitted), "Total Submitted"),
                    new UiUtils.StatItem(R.drawable.ic_report, String.valueOf(allReports.size()), "Total Entries"),
                    new UiUtils.StatItem(R.drawable.ic_document, "100%", "Audit Status"));

            rvReports.setAdapter(new ReportAdapter(allReports, db, (report, emp) -> showAdminReviewDialog(report, emp)));
            tvEmpty.setVisibility(allReports.isEmpty() ? View.VISIBLE : View.GONE);
            return;
        }

        // Standard Employee Flow
        if (tvHeaderTitle != null) tvHeaderTitle.setText("Daily Report");
        if (tvHeaderSub != null) tvHeaderSub.setText("Start your day with an agenda, close it out with a report");

        Report todayReport = db.getReport(user.id, today);
        Attendance att = db.getAttendance(user.id, today);

        boolean agendaDone = todayReport != null;
        boolean reportDone = todayReport != null && todayReport.isSubmitted();

        if (!agendaDone) {
            btnAction.setText("Submit Today's Agenda");
            btnAction.setEnabled(true);
            btnAction.setOnClickListener(v -> showDialog(false));
        } else if (!reportDone) {
            btnAction.setText("Submit Daily Report");
            btnAction.setEnabled(true);
            btnAction.setOnClickListener(v -> showDialog(true));
        } else {
            btnAction.setText("Today's Report Submitted");
            btnAction.setEnabled(false);
        }

        List<Report> history = db.getReports(user.id);
        UiUtils.renderStats(requireContext(), statsContainer,
                new UiUtils.StatItem(R.drawable.ic_report, agendaDone ? "Submitted" : "Pending",
                        "Today's Agenda"),
                new UiUtils.StatItem(R.drawable.ic_document, reportDone ? "Done" : "Pending",
                        "Daily Report"),
                new UiUtils.StatItem(R.drawable.ic_clock,
                        att == null ? "0h 0m" : TimeUtils.duration(att.workedMs()), "Hours Today"),
                new UiUtils.StatItem(R.drawable.ic_check, String.valueOf(db.countSubmitted(user.id)),
                        "Reports History"));

        rvReports.setAdapter(new ReportAdapter(history));
        tvEmpty.setVisibility(history.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void exportAdminPdf() {
        List<User> employees = db.getEmployees();
        if (employees.isEmpty()) {
            Toast.makeText(requireContext(), "No employee records found for PDF export", Toast.LENGTH_SHORT).show();
            return;
        }
        User targetUser = employees.get(0);
        String[] range = TimeUtils.monthRange(0);
        try {
            File pdf = PdfReportGenerator.generate(requireContext(), targetUser, range[0], range[1]);
            Uri uri = FileProvider.getUriForFile(requireContext(),
                    requireContext().getPackageName() + ".fileprovider", pdf);
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("application/pdf");
            send.putExtra(Intent.EXTRA_STREAM, uri);
            send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(send, "Export & Share Monthly PDF Report"));
        } catch (Exception e) {
            Toast.makeText(requireContext(), "PDF export failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void showAdminReviewDialog(Report r, User emp) {
        String empName = emp != null ? emp.name : "Employee";
        String details = "Employee: " + empName + "\n"
                + "Date: " + TimeUtils.formatDay(r.date) + "\n"
                + "Status: " + (r.isSubmitted() ? "Report Submitted" : "Agenda Submitted") + "\n"
                + "Hours Worked: " + TimeUtils.duration(r.hoursMs) + "\n\n"
                + "Agenda: " + (r.agenda == null || r.agenda.isEmpty() ? "--" : r.agenda) + "\n\n"
                + "Notes: " + (r.notes == null || r.notes.isEmpty() ? "--" : r.notes) + "\n\n"
                + "Activities: " + (r.activities == null || r.activities.isEmpty() ? "--" : r.activities);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Audit Employee Report - " + empName)
                .setMessage(details)
                .setPositiveButton("Approve & Acknowledge", (d, w) ->
                        Toast.makeText(requireContext(), "Report acknowledged for " + empName, Toast.LENGTH_SHORT).show())
                .setNegativeButton("Close", null)
                .show();
    }

    private void showDialog(boolean isReport) {
        View v = getLayoutInflater().inflate(R.layout.dialog_report, null);
        TextInputLayout til = v.findViewById(R.id.til);
        TextInputEditText et = v.findViewById(R.id.etText);
        TextView label = v.findViewById(R.id.tvActLabel);
        LinearLayout box = v.findViewById(R.id.activityContainer);
        List<CheckBox> checks = new ArrayList<>();

        if (isReport) {
            til.setHint("Work summary");
            for (String act : Constants.SALES_ACTIVITIES) {
                CheckBox cb = new CheckBox(requireContext());
                cb.setText(act);
                box.addView(cb);
                checks.add(cb);
            }
        } else {
            til.setHint("Today's agenda / plan");
            label.setVisibility(View.GONE);
            box.setVisibility(View.GONE);
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(isReport ? "Submit Daily Report" : "Submit Today's Agenda")
                .setView(v)
                .setPositiveButton("Submit", null)
                .setNegativeButton("Cancel", null)
                .create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(x -> {
            String text = String.valueOf(et.getText()).trim();
            if (text.isEmpty()) {
                til.setError("This field is required");
                return;
            }
            String today = TimeUtils.today();
            if (isReport) {
                StringBuilder acts = new StringBuilder();
                for (CheckBox cb : checks) {
                    if (cb.isChecked()) {
                        if (acts.length() > 0) acts.append(",");
                        acts.append(cb.getText());
                    }
                }
                Attendance att = db.getAttendance(user.id, today);
                db.submitReport(user.id, today, text, acts.toString(), att == null ? 0 : att.workedMs());
                Toast.makeText(requireContext(), "Daily report submitted", Toast.LENGTH_SHORT).show();
            } else {
                db.saveAgenda(user.id, today, text);
                Toast.makeText(requireContext(), "Agenda submitted", Toast.LENGTH_SHORT).show();
            }
            dialog.dismiss();
            load();
        });
    }
}
