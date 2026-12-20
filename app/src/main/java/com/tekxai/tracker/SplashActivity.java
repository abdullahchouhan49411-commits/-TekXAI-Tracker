package com.tekxai.tracker;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.tekxai.tracker.cloud.FirebaseReady;
import com.tekxai.tracker.util.SessionManager;

/** Animated entry point; routes both existing local demo sessions and Firebase sessions. */
public class SplashActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        ImageView logo = findViewById(R.id.splashLogo);
        ScaleAnimation pulse = new ScaleAnimation(.72f, 1f, .72f, 1f,
                Animation.RELATIVE_TO_SELF, .5f, Animation.RELATIVE_TO_SELF, .5f);
        pulse.setDuration(650);
        pulse.setInterpolator(new AccelerateDecelerateInterpolator());
        logo.startAnimation(pulse);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            boolean firebaseSession = FirebaseReady.isReady(this) && FirebaseAuth.getInstance().getCurrentUser() != null;
            boolean localSession = new SessionManager(this).isLoggedIn();
            Class<?> destination = (firebaseSession || localSession) ? MainActivity.class : LoginActivity.class;
            startActivity(new Intent(this, destination));
            finish();
        }, 900);
    }
}
