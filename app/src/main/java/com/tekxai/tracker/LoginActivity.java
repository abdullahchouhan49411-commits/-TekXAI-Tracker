package com.tekxai.tracker;

import android.content.Intent;
import android.widget.TextView;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.tekxai.tracker.db.DatabaseHelper;
import com.tekxai.tracker.model.User;
import com.tekxai.tracker.util.SessionManager;
import com.google.firebase.auth.FirebaseAuth;
import com.tekxai.tracker.cloud.FirebaseReady;
import com.tekxai.tracker.cloud.CloudProfileRepository;
import com.tekxai.tracker.cloud.RealtimeActivityLogger;

public class LoginActivity extends AppCompatActivity {

    private SessionManager session;
    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        session = new SessionManager(this);
        if (session.isLoggedIn()) {
            openMain();
            return;
        }
        setContentView(R.layout.activity_login);

        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        Button btnLogin = findViewById(R.id.btnLogin);
        findViewById(R.id.btnGoSignup).setOnClickListener(v -> startActivity(new Intent(this, SignupActivity.class)));
        btnLogin.setOnClickListener(v -> attemptLogin());

        findViewById(R.id.btnDemoEmployee).setOnClickListener(v -> {
            etEmail.setText("saad@tekxai.com");
            etPassword.setText("");
            Toast.makeText(this, "Enter the demo password shared by your project team.", Toast.LENGTH_SHORT).show();
        });
        findViewById(R.id.btnDemoAdmin).setOnClickListener(v -> {
            etEmail.setText("admin@tekxai.com");
            etPassword.setText("");
            Toast.makeText(this, "Enter the demo password shared by your project team.", Toast.LENGTH_SHORT).show();
        });
    }

    private void attemptLogin() {
        String email = String.valueOf(etEmail.getText()).trim().toLowerCase();
        String pass = String.valueOf(etPassword.getText());
        tilEmail.setError(null);
        tilPassword.setError(null);

        if (email.isEmpty()) {
            tilEmail.setError("Email is required");
            return;
        }
        if (pass.isEmpty()) {
            tilPassword.setError("Password is required");
            return;
        }
        DatabaseHelper localDb = DatabaseHelper.getInstance(this);
        User demoUser = localDb.login(email, pass);
        if (demoUser != null && (email.equals("saad@tekxai.com") || email.equals("ayesha@tekxai.com") || email.equals("admin@tekxai.com"))) {
            session.login(demoUser.id);
            openMain();
            return;
        }
        if (!FirebaseReady.isReady(this)) {
            Toast.makeText(this, "Firebase is not configured yet. Add app/google-services.json.", Toast.LENGTH_LONG).show();
            return;
        }
        FirebaseAuth.getInstance().signInWithEmailAndPassword(email, pass)
                .addOnCompleteListener(this, task -> {
                    if (!task.isSuccessful() || task.getResult().getUser() == null) {
                        Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String uid = task.getResult().getUser().getUid();
                    CloudProfileRepository.read(uid, profile -> {
                        if (profile == null) {
                            FirebaseAuth.getInstance().signOut();
                            Toast.makeText(this, "Employee profile not found in Firestore.", Toast.LENGTH_LONG).show();
                            return;
                        }
                        long id = localDb.registerEmployee(profile.name, profile.email, pass, profile.department);
                        User local = localDb.findUserByEmail(email);
                        if (local == null) {
                            FirebaseAuth.getInstance().signOut();
                            Toast.makeText(this, "Could not create local employee session.", Toast.LENGTH_LONG).show();
                            return;
                        }
                        session.login(local.id);
                        RealtimeActivityLogger.log(this, uid, "LOGIN", "Employee signed in");
                        openMain();
                    });
                });
    }

    private void openMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
