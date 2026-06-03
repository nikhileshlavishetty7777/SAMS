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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.sams.attendance.R;
import com.sams.attendance.adapters.ClassCardAdapter;
import com.sams.attendance.models.ClassModel;
import com.sams.attendance.utils.AnimationUtils;
import com.sams.attendance.utils.Constants;
import com.sams.attendance.utils.FirebaseManager;
import com.sams.attendance.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class TeacherDashboardActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private RecyclerView rvClasses;
    private TextView tvTeacherName, tvTotalClasses, tvTodayClasses;
    private ExtendedFloatingActionButton fabCreateClass;
    private View emptyState;

    private FirebaseManager firebaseManager;
    private SessionManager sessionManager;
    private ClassCardAdapter adapter;
    private List<ClassModel> classList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_dashboard);

        firebaseManager = FirebaseManager.getInstance();
        sessionManager = SessionManager.getInstance(this);

        initViews();
        setupNavDrawer();
        loadTeacherClasses();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        rvClasses = findViewById(R.id.rvClasses);
        tvTeacherName = findViewById(R.id.tvTeacherName);
        tvTotalClasses = findViewById(R.id.tvTotalClasses);
        tvTodayClasses = findViewById(R.id.tvTodayClasses);
        fabCreateClass = findViewById(R.id.fabCreateClass);
        emptyState = findViewById(R.id.emptyState);

        tvTeacherName.setText("Welcome, " + sessionManager.getUserName().split(" ")[0] + "!");

        rvClasses.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ClassCardAdapter(classList, new ClassCardAdapter.ClassActionListener() {
            @Override
            public void onMarkAttendance(ClassModel classModel) {
                Intent intent = new Intent(TeacherDashboardActivity.this, MarkAttendanceActivity.class);
                intent.putExtra(Constants.KEY_CLASS_ID, classModel.getClassId());
                intent.putExtra(Constants.KEY_CLASS_NAME, classModel.getClassName());
                startActivity(intent);
            }

            @Override
            public void onViewHistory(ClassModel classModel) {
                Intent intent = new Intent(TeacherDashboardActivity.this, AttendanceHistoryActivity.class);
                intent.putExtra(Constants.KEY_CLASS_ID, classModel.getClassId());
                intent.putExtra(Constants.KEY_CLASS_NAME, classModel.getClassName());
                startActivity(intent);
            }

            @Override
            public void onQRAttendance(ClassModel classModel) {
                Intent intent = new Intent(TeacherDashboardActivity.this, QRAttendanceActivity.class);
                intent.putExtra(Constants.KEY_CLASS_ID, classModel.getClassId());
                startActivity(intent);
            }

            @Override
            public void onFaceAttendance(ClassModel classModel) {
                Intent intent = new Intent(TeacherDashboardActivity.this, FaceAttendanceActivity.class);
                intent.putExtra(Constants.KEY_CLASS_ID, classModel.getClassId());
                startActivity(intent);
            }
        });
        rvClasses.setAdapter(adapter);

        fabCreateClass.setOnClickListener(v ->
                startActivity(new Intent(this, CreateClassActivity.class)));

        // Quick stats cards animation
        View[] statCards = {
                findViewById(R.id.cardTotalClasses),
                findViewById(R.id.cardStudents),
                findViewById(R.id.cardAttendanceRate)
        };
        AnimationUtils.staggeredFadeIn(statCards, 300, 150);
    }

    private void setupNavDrawer() {

        Toolbar toolbar = findViewById(R.id.toolbar);

        ActionBarDrawerToggle toggle =
                new ActionBarDrawerToggle(
                        this,
                        drawerLayout,
                        toolbar,
                        R.string.nav_open,
                        R.string.nav_close
                );

        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(this);
    }

    private void loadTeacherClasses() {
        String teacherId = sessionManager.getUserId();

        firebaseManager.getDb()
                .collection(FirebaseManager.COLLECTION_CLASSES)
                .whereEqualTo("teacherId", teacherId)
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null || snapshots == null) return;

                    classList.clear();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        ClassModel classModel = doc.toObject(ClassModel.class);
                        classList.add(classModel);
                    }

                    adapter.notifyDataSetChanged();
                    tvTotalClasses.setText(String.valueOf(classList.size()));
                    emptyState.setVisibility(classList.isEmpty() ? View.VISIBLE : View.GONE);
                    rvClasses.setVisibility(classList.isEmpty() ? View.GONE : View.VISIBLE);
                });
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_create_class) {
            startActivity(new Intent(this, CreateClassActivity.class));
        } else if (id == R.id.nav_analytics) {
            startActivity(new Intent(this, AnalyticsActivity.class));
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
    protected void onResume() {
        super.onResume();
        loadTeacherClasses();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    public TextView getTvTodayClasses() {
        return tvTodayClasses;
    }

    public void setTvTodayClasses(TextView tvTodayClasses) {
        this.tvTodayClasses = tvTodayClasses;
    }
}
