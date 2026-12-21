package com.tekxai.tracker;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.tekxai.tracker.cloud.CloudProfileRepository;
import com.tekxai.tracker.cloud.RealtimeActivityLogger;
import com.tekxai.tracker.cloud.FirebaseReady;
import com.tekxai.tracker.db.DatabaseHelper;
import com.tekxai.tracker.model.User;

/** Firebase email/password registration with a Firestore employee profile. */
public class SignupActivity extends AppCompatActivity {
    private TextInputLayout nameLayout, emailLayout, passwordLayout, departmentLayout;
    private TextInputEditText nameInput, emailInput, passwordInput, departmentInput;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_signup);
        nameLayout = findViewById(R.id.tilSignupName);
        emailLayout = findViewById(R.id.tilSignupEmail);
        passwordLayout = findViewById(R.id.tilSignupPassword);
        departmentLayout = findViewById(R.id.tilSignupDepartment);
        nameInput = findViewById(R.id.etSignupName);
        emailInput = findViewById(R.id.etSignupEmail);
        passwordInput = findViewById(R.id.etSignupPassword);
        departmentInput = findViewById(R.id.etSignupDepartment);
        findViewById(R.id.btnCreateAccount).setOnClickListener(v -> register());
        findViewById(R.id.btnBackToLogin).setOnClickListener(v -> finish());
    }

    private void register() {
        String name = value(nameInput), email = value(emailInput).toLowerCase(), password = value(passwordInput);
        String department = value(departmentInput);
        clearErrors();
        if (name.isEmpty()) { nameLayout.setError("Name is required"); return; }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { emailLayout.setError("Enter a valid email"); return; }
        if (password.length() < 6) { passwordLayout.setError("Password must contain at least 6 characters"); return; }
        if (department.isEmpty()) { departmentLayout.setError("Department is required"); return; }

        if (!FirebaseReady.isReady(this)) {
            Toast.makeText(this, "Add your Firebase google-services.json inside app/ and sync Gradle first.", Toast.LENGTH_LONG).show();
            return;
        }
        findViewById(R.id.btnCreateAccount).setEnabled(false);
        FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (!task.isSuccessful() || task.getResult().getUser() == null) {
                        findViewById(R.id.btnCreateAccount).setEnabled(true);
                        Toast.makeText(this, task.getException() == null ? "Registration failed" :
                                task.getException().getLocalizedMessage(), Toast.LENGTH_LONG).show();
                        return;
                    }
                    String uid = task.getResult().getUser().getUid();
                    CloudProfileRepository.Profile profile = new CloudProfileRepository.Profile(
                            uid, name, email, "EMPLOYEE", department);
                    CloudProfileRepository.createOrUpdate(profile, result -> {
                        if (!result) {
                            Toast.makeText(this, "Account created, but profile sync failed. Check Firestore rules.", Toast.LENGTH_LONG).show();
                        }
                        RealtimeActivityLogger.log(this, uid, "SIGN_UP", "New employee account registered");
                        // Keep the local SQLite employee list in sync for existing offline attendance screens.
                        DatabaseHelper localDb = DatabaseHelper.getInstance(this);
                        long localId = localDb.registerEmployee(name, email, password, department);
                        User local = localDb.findUserByEmail(email);
                        if (local != null) new com.tekxai.tracker.util.SessionManager(this).login(local.id);
                        Toast.makeText(this, "Account created successfully", Toast.LENGTH_SHORT).show();
                        Intent home = new Intent(this, MainActivity.class);
                        home.putExtra(MainActivity.EXTRA_WELCOME_NAME, name);
                        startActivity(home);
                        finishAffinity();
                    });
                });
    }

    private String value(TextInputEditText input) { return String.valueOf(input.getText()).trim(); }
    private void clearErrors() {
        nameLayout.setError(null); emailLayout.setError(null);
        passwordLayout.setError(null); departmentLayout.setError(null);
    }
}
