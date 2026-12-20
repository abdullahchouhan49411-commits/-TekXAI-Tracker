package com.tekxai.tracker;

import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.ListenerRegistration;
import com.tekxai.tracker.cloud.CloudProfileRepository;
import com.tekxai.tracker.cloud.FirebaseReady;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Firestore profile CRUD screen: live read/filter, create, update and confirmed delete. */
public class CloudProfilesActivity extends AppCompatActivity {
    private final List<CloudProfileRepository.Profile> profiles = new ArrayList<>();
    private ProfileAdapter adapter;
    private ListenerRegistration listener;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_cloud_profiles);
        if (!FirebaseReady.isReady(this) || FirebaseAuth.getInstance().getCurrentUser() == null) {
            Toast.makeText(this, "Sign in with a configured Firebase account first.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        RecyclerView list = findViewById(R.id.cloudProfilesList);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProfileAdapter();
        list.setAdapter(adapter);
        findViewById(R.id.btnCreateCloudProfile).setOnClickListener(v -> editProfile(null));
        findViewById(R.id.btnCloudProfilesBack).setOnClickListener(v -> finish());
        EditText search = findViewById(R.id.etCloudProfileSearch);
        findViewById(R.id.btnSearchCloudProfiles).setOnClickListener(v -> listen(search.getText().toString()));
        listen("");
    }

    private void listen(String filter) {
        if (listener != null) listener.remove();
        listener = CloudProfileRepository.listenProfiles(filter, result -> {
            profiles.clear(); profiles.addAll(result); adapter.notifyDataSetChanged();
            if (profiles.isEmpty()) Toast.makeText(this, "No cloud profiles found.", Toast.LENGTH_SHORT).show();
        });
    }

    private void editProfile(CloudProfileRepository.Profile old) {
        FirebaseUser current = FirebaseAuth.getInstance().getCurrentUser();
        if (current == null) return;
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        int pad = (int)(20 * getResources().getDisplayMetrics().density);
        form.setPadding(pad, pad, pad, 0);
        EditText name = field("Full name", old == null ? "" : old.name, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        EditText department = field("Department", old == null ? "" : old.department, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        form.addView(name); form.addView(department);
        new MaterialAlertDialogBuilder(this).setTitle(old == null ? "Create profile" : "Edit profile")
                .setView(form).setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {
                    String n = name.getText().toString().trim(), d = department.getText().toString().trim();
                    if (n.isEmpty() || d.isEmpty()) { Toast.makeText(this, "Name and department are required.", Toast.LENGTH_SHORT).show(); return; }
                    CloudProfileRepository.Profile profile = new CloudProfileRepository.Profile(
                            current.getUid(), n, current.getEmail(), old == null ? "EMPLOYEE" : old.role, d);
                    CloudProfileRepository.createOrUpdate(profile, ok ->
                            Toast.makeText(this, ok ? "Profile saved." : "Could not save profile.", Toast.LENGTH_SHORT).show());
                }).show();
    }

    private EditText field(String hint, String value, int inputType) {
        EditText edit = new EditText(this); edit.setHint(hint); edit.setSingleLine(true);
        edit.setInputType(inputType); edit.setText(value); return edit;
    }

    private void confirmDelete(CloudProfileRepository.Profile profile) {
        FirebaseUser current = FirebaseAuth.getInstance().getCurrentUser();
        if (current == null || !current.getUid().equals(profile.uid)) {
            Toast.makeText(this, "You can only delete your own profile.", Toast.LENGTH_SHORT).show(); return;
        }
        new MaterialAlertDialogBuilder(this).setTitle("Delete profile?")
                .setMessage("This removes your Firestore profile document. Your Firebase login remains active.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (d, w) -> CloudProfileRepository.delete(profile.uid, ok ->
                        Toast.makeText(this, ok ? "Profile deleted." : "Delete failed.", Toast.LENGTH_SHORT).show()))
                .show();
    }

    @Override protected void onStop() { super.onStop(); if (listener != null) listener.remove(); }

    private class ProfileAdapter extends RecyclerView.Adapter<ProfileHolder> {
        @Override public ProfileHolder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
            android.widget.TextView row = new android.widget.TextView(CloudProfilesActivity.this);
            int pad = (int)(18 * getResources().getDisplayMetrics().density);
            row.setPadding(pad, pad, pad, pad); row.setTextSize(16);
            row.setBackgroundResource(com.google.android.material.R.drawable.m3_card_foreground);
            return new ProfileHolder(row);
        }
        @Override public void onBindViewHolder(ProfileHolder holder, int position) {
            CloudProfileRepository.Profile p = profiles.get(position);
            holder.text.setText(p.name + "\n" + p.email + " · " + p.department + "\nTap to edit · Long press to delete");
            holder.text.setOnClickListener(v -> editProfile(p));
            holder.text.setOnLongClickListener(v -> { confirmDelete(p); return true; });
        }
        @Override public int getItemCount() { return profiles.size(); }
    }
    private static class ProfileHolder extends RecyclerView.ViewHolder {
        final android.widget.TextView text;
        ProfileHolder(android.widget.TextView view) { super(view); text = view; }
    }
}
