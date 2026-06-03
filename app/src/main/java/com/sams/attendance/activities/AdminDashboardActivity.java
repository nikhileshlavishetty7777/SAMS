package com.sams.attendance.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.firestore.AggregateSource;
import com.sams.attendance.R;
import com.sams.attendance.utils.AnimationUtils;
import com.sams.attendance.utils.Constants;
import com.sams.attendance.utils.FirebaseManager;
import com.sams.attendance.utils.SessionManager;

public class AdminDashboardActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private TextView tvTotalStudents, tvTotalTeachers, tvTotalClasses, tvTodayAttendance;
    private FirebaseManager firebaseManager;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        firebaseManager = FirebaseManager.getInstance();
        sessionManager = SessionManager.getInstance(this);

        initViews();
        loadStats();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawerLayout);
        NavigationView navigationView = findViewById(R.id.navigationView);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.nav_open, R.string.nav_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
        navigationView.setNavigationItemSelectedListener(this);

        tvTotalStudents = findViewById(R.id.tvTotalStudents);
        tvTotalTeachers = findViewById(R.id.tvTotalTeachers);
        tvTotalClasses = findViewById(R.id.tvTotalClasses);
        tvTodayAttendance = findViewById(R.id.tvTodayAttendance);

        // Quick action cards
        MaterialCardView cardStudents = findViewById(R.id.cardStudents);
        MaterialCardView cardTeachers = findViewById(R.id.cardTeachers);
        MaterialCardView cardClasses = findViewById(R.id.cardClasses);
        MaterialCardView cardReports = findViewById(R.id.cardReports);
        MaterialCardView cardAnalytics = findViewById(R.id.cardAnalytics);
        MaterialCardView cardExport = findViewById(R.id.cardExport);

        cardStudents.setOnClickListener(v ->
                startActivity(new Intent(this, ManageStudentsActivity.class)));
        cardTeachers.setOnClickListener(v ->
                startActivity(new Intent(this, ManageTeachersActivity.class)));
        cardReports.setOnClickListener(v ->
                startActivity(new Intent(this, AttendanceReportsActivity.class)));
        cardAnalytics.setOnClickListener(v ->
                startActivity(new Intent(this, AnalyticsActivity.class)));

        // Stagger animate all cards
        View[] cards = {cardStudents, cardTeachers, cardClasses, cardReports, cardAnalytics, cardExport};
        AnimationUtils.staggeredFadeIn(cards, 400, 100);
    }

    private void loadStats() {
        // Count students
        firebaseManager.getDb()
                .collection(FirebaseManager.COLLECTION_USERS)
                .whereEqualTo("role", Constants.ROLE_STUDENT)
                .count()
                .get(AggregateSource.SERVER)
                .addOnSuccessListener(result -> {
                    long count = result.getCount();
                    AnimationUtils.animateNumber(0, (int) count, 1000,
                            animation -> tvTotalStudents.setText(String.valueOf(animation.getAnimatedValue())));
                });

        // Count teachers
        firebaseManager.getDb()
                .collection(FirebaseManager.COLLECTION_USERS)
                .whereEqualTo("role", Constants.ROLE_TEACHER)
                .count()
                .get(AggregateSource.SERVER)
                .addOnSuccessListener(result -> {
                    long count = result.getCount();
                    AnimationUtils.animateNumber(0, (int) count, 1000,
                            animation -> tvTotalTeachers.setText(String.valueOf(animation.getAnimatedValue())));
                });

        // Count classes
        firebaseManager.getDb()
                .collection(FirebaseManager.COLLECTION_CLASSES)
                .count()
                .get(AggregateSource.SERVER)
                .addOnSuccessListener(result -> {
                    long count = result.getCount();
                    AnimationUtils.animateNumber(0, (int) count, 1000,
                            animation -> tvTotalClasses.setText(String.valueOf(animation.getAnimatedValue())));
                });
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_students) {
            startActivity(new Intent(this, ManageStudentsActivity.class));
        } else if (id == R.id.nav_teachers) {
            startActivity(new Intent(this, ManageTeachersActivity.class));
        } else if (id == R.id.nav_reports) {
            startActivity(new Intent(this, AttendanceReportsActivity.class));
        } else if (id == R.id.nav_analytics) {
            startActivity(new Intent(this, AnalyticsActivity.class));
        } else if (id == R.id.nav_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
        } else if (id == R.id.nav_logout) {
            firebaseManager.signOut();
            sessionManager.clearSession();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        }
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}
