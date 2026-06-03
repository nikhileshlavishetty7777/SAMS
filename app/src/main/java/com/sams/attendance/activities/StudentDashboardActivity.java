package com.sams.attendance.activities;

import android.content.Intent;
import android.graphics.Color;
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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.mikhaellopez.circularprogressbar.CircularProgressBar;
import com.sams.attendance.R;
import com.sams.attendance.adapters.SubjectAttendanceAdapter;
import com.sams.attendance.models.AttendanceSummary;
import com.sams.attendance.utils.AnimationUtils;
import com.sams.attendance.utils.Constants;
import com.sams.attendance.utils.FirebaseManager;
import com.sams.attendance.utils.SessionManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StudentDashboardActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;
    private CircularProgressBar overallProgressBar;
    private TextView tvOverallPercent, tvTotalPresent, tvTotalAbsent, tvTotalClasses;
    private TextView tvStudentName, tvRollNo, tvDepartment;
    private PieChart pieChart;
    private RecyclerView rvSubjects;
    private View shimmerLayout;

    private FirebaseManager firebaseManager;
    private SessionManager sessionManager;
    private SubjectAttendanceAdapter adapter;
    private List<AttendanceSummary> summaryList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

        firebaseManager = FirebaseManager.getInstance();
        sessionManager = SessionManager.getInstance(this);

        initViews();
        setupNavDrawer();
        setStudentInfo();
        loadAttendanceData();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        overallProgressBar = findViewById(R.id.overallProgressBar);
        tvOverallPercent = findViewById(R.id.tvOverallPercent);
        tvTotalPresent = findViewById(R.id.tvTotalPresent);
        tvTotalAbsent = findViewById(R.id.tvTotalAbsent);
        tvTotalClasses = findViewById(R.id.tvTotalClasses);
        tvStudentName = findViewById(R.id.tvStudentName);
        tvRollNo = findViewById(R.id.tvRollNo);
        tvDepartment = findViewById(R.id.tvDepartment);
        pieChart = findViewById(R.id.pieChart);
        rvSubjects = findViewById(R.id.rvSubjects);
        shimmerLayout = findViewById(R.id.shimmerLayout);

        rvSubjects.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SubjectAttendanceAdapter(summaryList, summary -> {
            Intent intent = new Intent(this, AttendanceCalendarActivity.class);
            intent.putExtra(Constants.KEY_CLASS_ID, summary.getClassId());
            intent.putExtra(Constants.KEY_CLASS_NAME, summary.getClassName());
            startActivity(intent);
        });
        rvSubjects.setAdapter(adapter);

        // Quick action buttons
        findViewById(R.id.btnViewCalendar).setOnClickListener(v ->
                startActivity(new Intent(this, AttendanceCalendarActivity.class)));
        findViewById(R.id.btnViewProfile).setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));
        findViewById(R.id.btnNotifications).setOnClickListener(v ->
                startActivity(new Intent(this, NotificationsActivity.class)));
    }

    private void setupNavDrawer() {
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.nav_open, R.string.nav_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
        navigationView.setNavigationItemSelectedListener(this);

        // Set header info
        View header = navigationView.getHeaderView(0);
        TextView navName = header.findViewById(R.id.tvNavName);
        TextView navEmail = header.findViewById(R.id.tvNavEmail);
        navName.setText(sessionManager.getUserName());
        navEmail.setText(sessionManager.getUserEmail());
    }

    private void setStudentInfo() {
        tvStudentName.setText("Hello, " + sessionManager.getUserName().split(" ")[0] + "! 👋");
        tvRollNo.setText("Roll No: " + sessionManager.getRollNo());
        tvDepartment.setText(sessionManager.getDepartment());

        // Staggered animation
        View[] views = {tvStudentName, tvRollNo, tvDepartment};
        AnimationUtils.staggeredFadeIn(views, 300, 100);
    }

    private void loadAttendanceData() {
        shimmerLayout.setVisibility(View.VISIBLE);
        rvSubjects.setVisibility(View.GONE);

        String studentId = sessionManager.getUserId();

        firebaseManager.getDb()
                .collection(FirebaseManager.COLLECTION_ATTENDANCE)
                .whereEqualTo("studentId", studentId)
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null || snapshots == null) return;

                    Map<String, AttendanceSummary> summaryMap = new HashMap<>();

                    for (QueryDocumentSnapshot doc : snapshots) {
                        String classId = doc.getString("classId");
                        String className = doc.getString("className");
                        String status = doc.getString("status");

                        if (classId == null) continue;

                        AttendanceSummary summary = summaryMap.getOrDefault(classId, new AttendanceSummary(studentId, classId));
                        summary.setClassName(className);
                        summary.setStudentId(studentId);
                        summary.setTotalClasses(summary.getTotalClasses() + 1);

                        if ("present".equals(status)) {
                            summary.setPresentCount(summary.getPresentCount() + 1);
                        } else if ("absent".equals(status)) {
                            summary.setAbsentCount(summary.getAbsentCount() + 1);
                        }
                        summaryMap.put(classId, summary);
                    }

                    summaryList.clear();
                    int totalPresent = 0, totalAbsent = 0, totalClasses = 0;

                    for (AttendanceSummary s : summaryMap.values()) {
                        s.calculate();
                        summaryList.add(s);
                        totalPresent += s.getPresentCount();
                        totalAbsent += s.getAbsentCount();
                        totalClasses += s.getTotalClasses();
                    }

                    updateUI(totalPresent, totalAbsent, totalClasses);
                    updatePieChart(totalPresent, totalAbsent);
                    adapter.notifyDataSetChanged();

                    shimmerLayout.setVisibility(View.GONE);
                    rvSubjects.setVisibility(View.VISIBLE);
                    AnimationUtils.fadeIn(rvSubjects, 400);
                });
    }

    private void updateUI(int present, int absent, int total) {
        tvTotalPresent.setText(String.valueOf(present));
        tvTotalAbsent.setText(String.valueOf(absent));
        tvTotalClasses.setText(String.valueOf(total));

        double percentage = total > 0 ? (present * 100.0 / total) : 0;

        // Animate circular progress
        overallProgressBar.setProgressWithAnimation((float) percentage, 1500L);
        overallProgressBar.setProgressBarColor(getProgressColor(percentage));

        // Animate text counter
        AnimationUtils.animateNumber(0, (int) percentage, 1500, animation -> {
            tvOverallPercent.setText(animation.getAnimatedValue() + "%");
        });

        // Animate stat cards
        View[] statViews = {tvTotalPresent, tvTotalAbsent, tvTotalClasses};
        AnimationUtils.staggeredFadeIn(statViews, 500, 150);
    }

    private int getProgressColor(double percentage) {
        if (percentage >= 90) return getColor(R.color.status_excellent);
        if (percentage >= 75) return getColor(R.color.status_good);
        if (percentage >= 60) return getColor(R.color.status_average);
        return getColor(R.color.status_poor);
    }

    private void updatePieChart(int present, int absent) {
        List<PieEntry> entries = new ArrayList<>();
        if (present > 0) entries.add(new PieEntry(present, "Present"));
        if (absent > 0) entries.add(new PieEntry(absent, "Absent"));

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(
                getColor(R.color.chart_present),
                getColor(R.color.chart_absent)
        );
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(12f);
        dataSet.setSliceSpace(3f);

        PieData data = new PieData(dataSet);
        pieChart.setData(data);
        pieChart.setHoleRadius(60f);
        pieChart.setTransparentCircleRadius(65f);
        pieChart.setHoleColor(getColor(R.color.surface));
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawEntryLabels(false);
        pieChart.getLegend().setTextColor(getColor(R.color.text_primary));
        pieChart.getLegend().setTextSize(12f);
        pieChart.animateXY(1000, 1000);
        pieChart.invalidate();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_dashboard) {
            // Already here
        } else if (id == R.id.nav_attendance) {
            startActivity(new Intent(this, StudentAttendanceActivity.class));
        } else if (id == R.id.nav_calendar) {
            startActivity(new Intent(this, AttendanceCalendarActivity.class));
        } else if (id == R.id.nav_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
        } else if (id == R.id.nav_logout) {
            logout();
        }
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void logout() {
        firebaseManager.signOut();
        sessionManager.clearSession();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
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
