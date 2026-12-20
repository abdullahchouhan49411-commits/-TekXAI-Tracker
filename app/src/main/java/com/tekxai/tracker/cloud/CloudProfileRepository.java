package com.tekxai.tracker.cloud;

import androidx.annotation.NonNull;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.HashMap;
import java.util.Map;

/** Firestore profile CRUD and live query used for Lab 10 and Lab 12. */
public final class CloudProfileRepository {
    private static final String COLLECTION = "employee_profiles";
    private CloudProfileRepository() {}

    public static class Profile {
        public String uid, name, email, role, department;
        public Profile() {}
        public Profile(String uid, String name, String email, String role, String department) {
            this.uid=uid; this.name=name; this.email=email; this.role=role; this.department=department;
        }
        Map<String,Object> toMap() {
            Map<String,Object> data = new HashMap<>();
            data.put("uid", uid); data.put("name", name); data.put("email", email);
            data.put("role", role); data.put("department", department);
            data.put("updatedAt", System.currentTimeMillis());
            return data;
        }
        static Profile from(DocumentSnapshot d) {
            return new Profile(d.getString("uid"), d.getString("name"), d.getString("email"),
                    d.getString("role"), d.getString("department"));
        }
    }

    public interface Result { void onComplete(boolean success); }
    public interface ProfileResult { void onComplete(Profile profile); }
    public interface ProfilesResult { void onComplete(java.util.List<Profile> profiles); }

    // CREATE / UPDATE (upsert)
    public static void createOrUpdate(Profile profile, Result callback) {
        FirebaseFirestore.getInstance().collection(COLLECTION).document(profile.uid)
                .set(profile.toMap()).addOnCompleteListener(task -> callback.onComplete(task.isSuccessful()));
    }
    // READ one profile
    public static void read(String uid, ProfileResult callback) {
        FirebaseFirestore.getInstance().collection(COLLECTION).document(uid).get()
                .addOnSuccessListener(doc -> callback.onComplete(doc.exists() ? Profile.from(doc) : null))
                .addOnFailureListener(error -> callback.onComplete(null));
    }
    // UPDATE selected profile fields
    public static void update(String uid, Map<String,Object> fields, Result callback) {
        fields.put("updatedAt", System.currentTimeMillis());
        FirebaseFirestore.getInstance().collection(COLLECTION).document(uid).update(fields)
                .addOnCompleteListener(task -> callback.onComplete(task.isSuccessful()));
    }
    // DELETE after the calling screen confirms with an AlertDialog.
    public static void delete(String uid, Result callback) {
        FirebaseFirestore.getInstance().collection(COLLECTION).document(uid).delete()
                .addOnCompleteListener(task -> callback.onComplete(task.isSuccessful()));
    }
    // Live filtered query: non-empty prefix filters by employee name.
    public static ListenerRegistration listenProfiles(String uid, String namePrefix, ProfilesResult callback) {
        com.google.firebase.firestore.Query query = FirebaseFirestore.getInstance()
                .collection(COLLECTION).whereEqualTo("uid", uid);
        if (namePrefix != null && !namePrefix.trim().isEmpty()) {
            String prefix = namePrefix.trim();
            query = query.startAt(prefix).endAt(prefix + "\uf8ff");
        }
        return query.addSnapshotListener((snapshot, error) -> {
            java.util.List<Profile> profiles = new java.util.ArrayList<>();
            if (snapshot != null) for (DocumentSnapshot doc : snapshot.getDocuments()) {
                Profile profile = Profile.from(doc);
                String prefix = namePrefix == null ? "" : namePrefix.trim().toLowerCase();
                if (prefix.isEmpty() || (profile.name != null && profile.name.toLowerCase().startsWith(prefix))) {
                    profiles.add(profile);
                }
            }
            callback.onComplete(profiles);
        });
    }
}
