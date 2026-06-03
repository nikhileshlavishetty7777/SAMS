package com.sams.attendance.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.sams.attendance.R;
import com.sams.attendance.adapters.LowAttendanceAdapter;
import com.sams.attendance.models.AttendanceSummary;
import com.sams.attendance.utils.ExportHelper;
import com.sams.attendance.utils.FirebaseManager;
import com.sams.attendance.utils.SessionManager;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AttendanceReportsActivity extends AppCompatActivity {

    private RecyclerView rvReports;
    private View loadingView;
    private FirebaseManager firebaseManager;
    private SessionManager sessionManager;
    private LowAttendanceAdapter adapter;
    private List<AttendanceSummary> summaryList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance_reports);

        firebaseManager = FirebaseManager.getInstance();
        sessionManager = SessionManager.getInstance(this);

        rvReports = findViewById(R.id.rvReports);
        loadingView = findViewById(R.id.loadingView);

        rvReports.setLayoutManager(new LinearLayoutManager(this));
        adapter = new LowAttendanceAdapter(summaryList);
        rvReports.setAdapter(adapter);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnExportPDF).setOnClickListener(v -> exportPDF());
        findViewById(R.id.btnAnalytics).setOnClickListener(v ->
                startActivity(new Intent(this, AnalyticsActivity.class)));

        loadReports();
    }

    private void loadReports() {
        loadingView.setVisibility(View.VISIBLE);
        firebaseManager.getDb()
                .collection(FirebaseManager.COLLECTION_ATTENDANCE)
                .get()
                .addOnSuccessListener(snapshots -> {
                    Map<String, AttendanceSummary> map = new HashMap<>();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        String studentId = doc.getString("studentId");
                        String classId = doc.getString("classId");
                        String status = doc.getString("status");
                        String studentName = doc.getString("studentName");
                        String className = doc.getString("className");
                        if (studentId == null || classId == null) continue;

                        String key = studentId + "_" + classId;
                        AttendanceSummary s = map.getOrDefault(key, new AttendanceSummary(studentId, classId));
                        s.setStudentName(studentName);
                        s.setClassName(className);
                        s.setTotalClasses(s.getTotalClasses() + 1);
                        if ("present".equals(status)) s.setPresentCount(s.getPresentCount() + 1);
                        else s.setAbsentCount(s.getAbsentCount() + 1);
                        map.put(key, s);
                    }
                    summaryList.clear();
                    for (AttendanceSummary s : map.values()) {
                        s.calculate();
                        summaryList.add(s);
                    }
                    summaryList.sort((a, b) -> Double.compare(a.getPercentage(), b.getPercentage()));
                    adapter.notifyDataSetChanged();
                    loadingView.setVisibility(View.GONE);
                });
    }

    private void exportPDF() {
        if (summaryList.isEmpty()) {
            Toast.makeText(this, "No data to export", Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(this, "Generating PDF...", Toast.LENGTH_SHORT).show();
        ExportHelper.exportToPDF(this, summaryList, "Full Attendance Report",
                new ExportHelper.ExportCallback() {
                    @Override
                    public void onSuccess(File file) {
                        Toast.makeText(AttendanceReportsActivity.this,
                                "PDF saved: " + file.getName(), Toast.LENGTH_LONG).show();
                        // Open PDF
                        try {
                            Uri uri = FileProvider.getUriForFile(AttendanceReportsActivity.this,
                                    getPackageName() + ".fileprovider", file);
                            Intent intent = new Intent(Intent.ACTION_VIEW);
                            intent.setDataAndType(uri, "application/pdf");
                            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            startActivity(intent);
                        } catch (Exception e) {
                            Toast.makeText(AttendanceReportsActivity.this,
                                    "Open a PDF viewer to view the file", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onError(String error) {
                        Toast.makeText(AttendanceReportsActivity.this,
                                "Export failed: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
