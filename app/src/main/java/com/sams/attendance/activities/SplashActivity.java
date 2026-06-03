package com.sams.attendance.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.airbnb.lottie.LottieAnimationView;
import com.sams.attendance.R;
import com.sams.attendance.utils.Constants;
import com.sams.attendance.utils.FirebaseManager;
import com.sams.attendance.utils.SessionManager;

public class SplashActivity extends AppCompatActivity {

    private LottieAnimationView lottieView;
    private TextView tvAppName, tvTagline;
    private ImageView ivLogo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        lottieView = findViewById(R.id.lottieAnimation);
        tvAppName = findViewById(R.id.tvAppName);
        tvTagline = findViewById(R.id.tvTagline);

        // Play Lottie animation
        lottieView.playAnimation();

        // Animate text
        android.view.animation.Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        android.view.animation.Animation slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up);

        tvAppName.startAnimation(fadeIn);
        tvTagline.startAnimation(slideUp);

        new Handler().postDelayed(this::navigateNext, Constants.ANIM_SPLASH);
    }

    private void navigateNext() {
        Intent intent;

        if (FirebaseManager.getInstance().isLoggedIn() &&
                SessionManager.getInstance(this).isLoggedIn()) {
            // User is already logged in, go to appropriate dashboard
            String role = SessionManager.getInstance(this).getUserRole();
            switch (role) {
                case Constants.ROLE_ADMIN:
                    intent = new Intent(this, AdminDashboardActivity.class);
                    break;
                case Constants.ROLE_TEACHER:
                    intent = new Intent(this, TeacherDashboardActivity.class);
                    break;
                default:
                    intent = new Intent(this, StudentDashboardActivity.class);
                    break;
            }
        } else {
            intent = new Intent(this, LoginActivity.class);
        }

        startActivity(intent);
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        finish();
    }
}
