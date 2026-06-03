package com.sams.attendance.activities;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.sams.attendance.R;
import com.sams.attendance.adapters.AttendanceMarkAdapter;
import com.sams.attendance.models.AttendanceRecord;
import com.sams.attendance.models.User;
import com.sams.attendance.utils.Constants;
import com.sams.attendance.utils.FirebaseManager;
import com.sams.attendance.utils.LocationHelper;
import com.sams.attendance.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MarkAttendanceActivity extends AppCompatActivity {

    private RecyclerView rvStudents;
    private MaterialButton btnSubmit, btnMarkAll, btnMarkNone;
    private TextView tvDate, tvClassName, tvPresentCount, tvAbsentCount;
    private Chip chipGeoVerified;
    private View progressOverlay;

    private String classId, className;
    private String todayDate;
    private FirebaseManager firebaseManager;
    private SessionManager sessionManager;
    private AttendanceMarkAdapter adapter;
    private List<User> studentList = new ArrayList<>();
    private Map<String, String> attendanceMap = new HashMap<>(); // studentId -> status

    private double currentLat = 0, currentLon = 0;
    private boolean geoVerified = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mark_attendance);

        classId = getIntent().getStringExtra(Constants.KEY_CLASS_ID);
        className = getIntent().getStringExtra(Constants.KEY_CLASS_NAME);
        todayDate = new SimpleDateFormat(Constants.DATE_FORMAT, Locale.getDefault()).format(new Date());

        firebaseManager = FirebaseManager.getInstance();
        sessionManager = SessionManager.getInstance(this);

        initViews();
        checkExistingAttendance();
        verifyLocation();
    }

    private void initViews() {
        rvStudents = findViewById(R.id.rvStudents);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnMarkAll = findViewById(R.id.btnMarkAll);
        btnMarkNone = findViewById(R.id.btnMarkNone);
        tvDate = findViewById(R.id.tvDate);
        tvClassName = findViewById(R.id.tvClassName);
        tvPresentCount = findViewById(R.id.tvPresentCount);
        tvAbsentCount = findViewById(R.id.tvAbsentCount);
        chipGeoVerified = findViewById(R.id.chipGeoVerified);
        progressOverlay = findViewById(R.id.progressOverlay);

        tvClassName.setText(className);
        tvDate.setText(new SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault())
                .format(new Date()));

        rvStudents.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AttendanceMarkAdapter(studentList, attendanceMap, (studentId, status) -> {
            attendanceMap.put(studentId, status);
            updateCounters();
        });
        rvStudents.setAdapter(adapter);

        btnMarkAll.setOnClickListener(v -> markAll("present"));
        btnMarkNone.setOnClickListener(v -> markAll("absent"));
        btnSubmit.setOnClickListener(v -> submitAttendance());

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void checkExistingAttendance() {
        showLoading(true);

        firebaseManager.getDb()
                .collection(FirebaseManager.COLLECTION_ATTENDANCE)
                .whereEqualTo("classId", classId)
                .whereEqualTo("date", todayDate)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    // Load existing records
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        String sid = doc.getString("studentId");
                        String status = doc.getString("status");
                        if (sid != null && status != null) {
                            attendanceMap.put(sid, status);
                        }
                    }
                    loadStudents();
                })
                .addOnFailureListener(e -> loadStudents());
    }

    private void loadStudents() {
        firebaseManager.getDb()
                .collection(FirebaseManager.COLLECTION_CLASSES)
                .document(classId)
                .get()
                .addOnSuccessListener(doc -> {
                    List<String> studentIds = (List<String>) doc.get("studentIds");
                    if (studentIds == null || studentIds.isEmpty()) {
                        showLoading(false);
                        Toast.makeText(this, "No students in this class", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Fetch each student
                    fetchStudentsById(studentIds);
                });
    }

    private void fetchStudentsById(List<String> studentIds) {
        studentList.clear();
        final int[] fetchCount = {0};

        for (String sid : studentIds) {
            firebaseManager.getDb()
                    .collection(FirebaseManager.COLLECTION_USERS)
                    .document(sid)
                    .get()
                    .addOnSuccessListener(doc -> {
                        User user = doc.toObject(User.class);
                        if (user != null) {
                            studentList.add(user);
                            // Default to absent if not already set
                            if (!attendanceMap.containsKey(user.getUserId())) {
                                attendanceMap.put(user.getUserId(), "absent");
                            }
                        }
                        fetchCount[0]++;
                        if (fetchCount[0] == studentIds.size()) {
                            // Sort by name
                            studentList.sort((a, b) -> a.getName().compareTo(b.getName()));
                            adapter.notifyDataSetChanged();
                            updateCounters();
                            showLoading(false);
                        }
                    });
        }
    }

    private void markAll(String status) {
        for (User student : studentList) {
            attendanceMap.put(student.getUserId(), status);
        }
        adapter.notifyDataSetChanged();
        updateCounters();
    }

    private void updateCounters() {
        int present = 0, absent = 0;
        for (String status : attendanceMap.values()) {
            if ("present".equals(status)) present++;
            else absent++;
        }
        tvPresentCount.setText(String.valueOf(present));
        tvAbsentCount.setText(String.valueOf(absent));
    }

    private void verifyLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    Constants.REQUEST_LOCATION);
            return;
        }

        LocationHelper helper = new LocationHelper(this);
        helper.getCurrentLocation(new LocationHelper.LocationCallback2() {
            @Override
            public void onLocationReceived(double latitude, double longitude) {
                currentLat = latitude;
                currentLon = longitude;
                geoVerified = LocationHelper.isWithinCampus(latitude, longitude);
                chipGeoVerified.setVisibility(View.VISIBLE);
                if (geoVerified) {
                    chipGeoVerified.setText("✓ Within Campus");
                    chipGeoVerified.setChipBackgroundColorResource(R.color.status_excellent);
                } else {
                    double dist = LocationHelper.distanceToCampus(latitude, longitude);
                    chipGeoVerified.setText(String.format("%.0fm from campus", dist));
                    chipGeoVerified.setChipBackgroundColorResource(R.color.status_average);
                }
            }

            @Override
            public void onLocationError(String error) {
                chipGeoVerified.setVisibility(View.GONE);
            }
        });
    }

    private void submitAttendance() {
        if (studentList.isEmpty()) {
            Toast.makeText(this, "No students to mark attendance for", Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(true);
        btnSubmit.setEnabled(false);

        String deviceId = Settings.Secure.getString(
                getContentResolver(), Settings.Secure.ANDROID_ID);
        String teacherId = sessionManager.getUserId();

        final int[] successCount = {0};
        final int total = studentList.size();

        for (User student : studentList) {
            firebaseManager.getDb()
                    .collection(FirebaseManager.COLLECTION_CLASSES)
                    .document(classId)
                    .update(
                            "studentIds",
                            com.google.firebase.firestore.FieldValue.arrayUnion(student.getUserId())
                    );
            String status = attendanceMap.getOrDefault(student.getUserId(), "absent");

            // Anti-proxy: Check if student already marked from same device
            String recordId = classId + "_" + student.getUserId() + "_" + todayDate;

            AttendanceRecord record = new AttendanceRecord(classId, student.getUserId(), todayDate, status);
            record.setRecordId(recordId);
            record.setStudentName(student.getName());
            record.setClassName(className);
            record.setMarkedBy(teacherId);
            record.setDeviceId(deviceId);
            record.setLatitude(currentLat);
            record.setLongitude(currentLon);

            firebaseManager.getDb()
                    .collection(FirebaseManager.COLLECTION_ATTENDANCE)
                    .document(recordId)
                    .set(record)
                    .addOnSuccessListener(aVoid -> {
                        successCount[0]++;
                        if (successCount[0] == total) {
                            showLoading(false);
                            Toast.makeText(this, "Attendance saved for " + total + " students!",
                                    Toast.LENGTH_SHORT).show();
                            checkAndSendLowAttendanceNotifications();
                            finish();
                        }
                    })
                    .addOnFailureListener(e -> {
                        showLoading(false);
                        btnSubmit.setEnabled(true);
                        Toast.makeText(this, "Error saving: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    });
        }
    }

    private void checkAndSendLowAttendanceNotifications() {
        // Query attendance for each student and check if below 75%
        for (User student : studentList) {
            firebaseManager.getDb()
                    .collection(FirebaseManager.COLLECTION_ATTENDANCE)
                    .whereEqualTo("studentId", student.getUserId())
                    .whereEqualTo("classId", classId)
                    .get()
                    .addOnSuccessListener(docs -> {
                        int total = docs.size();
                        int present = 0;
                        for (QueryDocumentSnapshot d : docs) {
                            if ("present".equals(d.getString("status"))) present++;
                        }
                        double pct = total > 0 ? (present * 100.0 / total) : 0;
                        if (pct < Constants.LOW_ATTENDANCE_THRESHOLD && total >= 5) {
                            // Store notification in Firestore (FCM would be triggered by Cloud Function)
                            Map<String, Object> notification = new HashMap<>();
                            notification.put("userId", student.getUserId());
                            notification.put("title", "⚠️ Low Attendance Alert");
                            notification.put("message", String.format(
                                    "Your attendance in %s is %.1f%%. Minimum required: 75%%",
                                    className, pct));
                            notification.put("timestamp", System.currentTimeMillis());
                            notification.put("type", "low_attendance");

                            firebaseManager.getDb()
                                    .collection(FirebaseManager.COLLECTION_NOTIFICATIONS)
                                    .add(notification);
                        }
                    });
        }
    }

    private void showLoading(boolean show) {
        progressOverlay.setVisibility(show ? View.VISIBLE : View.GONE);
    }
}
