package com.tekxai.tracker.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ImageView;
import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.tekxai.tracker.cloud.RealtimeActivityLogger;
import com.tekxai.tracker.cloud.FirebaseReady;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;

import com.tekxai.tracker.LoginActivity;
import com.tekxai.tracker.CloudProfilesActivity;
import com.tekxai.tracker.R;
import com.tekxai.tracker.db.DatabaseHelper;
import com.tekxai.tracker.model.User;
import com.tekxai.tracker.util.NotificationHelper;
import com.tekxai.tracker.util.ReminderScheduler;
import com.tekxai.tracker.util.SessionManager;

public class ProfileFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_profile, container, false);
        SessionManager session = new SessionManager(requireContext());
        User user = DatabaseHelper.getInstance(requireContext()).getUser(session.getUserId());

        if (user != null) {
            ((TextView) v.findViewById(R.id.tvAvatar)).setText(user.initials());
            ImageView onlinePhoto = v.findViewById(R.id.ivOnlineTeamPhoto);
            Glide.with(this).load("https://images.unsplash.com/photo-1521737711867-e3b97375f902?w=640")
                    .placeholder(R.drawable.ic_launcher).error(R.drawable.ic_launcher).centerCrop().into(onlinePhoto);
            ((TextView) v.findViewById(R.id.tvName)).setText(user.name);
            ((TextView) v.findViewById(R.id.tvRole)).setText(user.role);
            ((TextView) v.findViewById(R.id.tvEmail)).setText(user.email);
            ((TextView) v.findViewById(R.id.tvDept)).setText(user.department);
            ((TextView) v.findViewById(R.id.tvShift)).setText(
                    user.shiftName + "  (" + user.shiftStart + " – " + user.shiftEnd + ")");
        }

        SwitchCompat switchDark = v.findViewById(R.id.switchDark);
        switchDark.setChecked(session.isDark());
        switchDark.setOnCheckedChangeListener((button, checked) -> {
            session.setDark(checked);
            AppCompatDelegate.setDefaultNightMode(
                    checked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        });

        SwitchCompat switchRem = v.findViewById(R.id.switchReminders);
        switchRem.setChecked(session.isRemindersEnabled());
        switchRem.setOnCheckedChangeListener((button, checked) -> {
            session.setRemindersEnabled(checked);
            if (user != null && !user.isAdmin()) {
                if (checked) ReminderScheduler.scheduleAll(requireContext(), user);
                else ReminderScheduler.cancelAll(requireContext());
            }
            Toast.makeText(requireContext(),
                    checked ? "Reminders turned on" : "Reminders turned off", Toast.LENGTH_SHORT).show();
        });

        v.findViewById(R.id.btnTestNotif).setOnClickListener(x -> {
            boolean shown = NotificationHelper.show(requireContext(), 3001, "TekXAI Tracker",
                    "Reminders are working. You will be notified before your shift and when it ends.");
            if (!shown) {
                Toast.makeText(requireContext(),
                        "Notifications are blocked. Please allow them in the app settings.",
                        Toast.LENGTH_LONG).show();
            }
        });

        v.findViewById(R.id.btnCloudProfiles).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), CloudProfilesActivity.class)));

        v.findViewById(R.id.btnLogout).setOnClickListener(x -> {
            if (FirebaseReady.isReady(requireContext()) && FirebaseAuth.getInstance().getCurrentUser() != null) {
                String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
                RealtimeActivityLogger.log(requireContext(), uid, "LOGOUT", "Employee signed out");
                FirebaseAuth.getInstance().signOut();
            }
            session.logout();
            Intent i = new Intent(requireContext(), LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
        return v;
    }
}
