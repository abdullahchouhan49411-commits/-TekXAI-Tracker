package com.tekxai.tracker;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.tekxai.tracker.db.DatabaseHelper;
import com.tekxai.tracker.util.SessionManager;
import com.tekxai.tracker.util.TimeUtils;

import java.util.Locale;

/** Edit screen receives the selected leave record through Intent extras. */
public class LeaveEditActivity extends AppCompatActivity {
    public static final String EXTRA_ID = "leave_id";
    public static final String EXTRA_START = "leave_start";
    public static final String EXTRA_END = "leave_end";
    public static final String EXTRA_TYPE = "leave_type";
    public static final String EXTRA_REASON = "leave_reason";

    private final String[] types = {"Sick Leave", "Casual Leave", "Annual Leave"};
    private String startDate, endDate;
    private Spinner type;
    private MaterialButton from, to;
    private TextInputLayout reasonLayout;
    private TextInputEditText reason;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_leave_edit);
        int id = getIntent().getIntExtra(EXTRA_ID, -1);
        if (id < 0) { finish(); return; }

        startDate = getIntent().getStringExtra(EXTRA_START);
        endDate = getIntent().getStringExtra(EXTRA_END);
        type = findViewById(R.id.spType);
        from = findViewById(R.id.btnFrom);
        to = findViewById(R.id.btnTo);
        reasonLayout = findViewById(R.id.tilReason);
        reason = findViewById(R.id.etReason);

        type.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, types));
        String currentType = getIntent().getStringExtra(EXTRA_TYPE);
        for (int i = 0; i < types.length; i++) if (types[i].equals(currentType)) type.setSelection(i);
        reason.setText(getIntent().getStringExtra(EXTRA_REASON));
        updateDateLabels();

        from.setOnClickListener(v -> pickDate(true));
        to.setOnClickListener(v -> pickDate(false));
        findViewById(R.id.btnCancelLeaveEdit).setOnClickListener(v -> finish());
        findViewById(R.id.btnSaveLeaveEdit).setOnClickListener(v -> save(id));
    }

    private void updateDateLabels() {
        from.setText("From: " + TimeUtils.formatLongDay(startDate));
        to.setText("To: " + TimeUtils.formatLongDay(endDate));
    }

    private void pickDate(boolean isStart) {
        String current = isStart ? startDate : endDate;
        String[] p = current.split("-");
        new DatePickerDialog(this, (view, year, month, day) -> {
            String chosen = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day);
            if (isStart) startDate = chosen; else endDate = chosen;
            updateDateLabels();
        }, Integer.parseInt(p[0]), Integer.parseInt(p[1]) - 1, Integer.parseInt(p[2])).show();
    }

    private void save(int id) {
        String note = String.valueOf(reason.getText()).trim();
        if (note.isEmpty()) { reasonLayout.setError("Please enter a reason"); return; }
        if (endDate.compareTo(startDate) < 0) {
            Toast.makeText(this, "End date cannot be before start date", Toast.LENGTH_SHORT).show();
            return;
        }
        int userId = new SessionManager(this).getUserId();
        boolean updated = DatabaseHelper.getInstance(this).updateLeave(
                id, userId, startDate, endDate, types[type.getSelectedItemPosition()], note);
        Toast.makeText(this, updated ? "Leave request updated" :
                "Only your pending requests can be edited", Toast.LENGTH_SHORT).show();
        if (updated) finish();
    }
}
