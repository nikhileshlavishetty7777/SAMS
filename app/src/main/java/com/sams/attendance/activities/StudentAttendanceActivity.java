package com.sams.attendance.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.sams.attendance.R;
import com.sams.attendance.adapters.SubjectAttendanceAdapter;
import com.sams.attendance.models.AttendanceSummary;
import com.sams.attendance.utils.Constants;
import com.sams.attendance.utils.FirebaseManager;
import com.sams.attendance.utils.SessionManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StudentAttendanceActivity extends AppCompatActivity {
    private RecyclerView rvSubjects;
    private View loadingView;
    private FirebaseManager firebaseManager;
    private SessionManager sessionManager;
    private SubjectAttendanceAdapter adapter;
    private List<AttendanceSummary> summaryList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_attendance);
        firebaseManager = FirebaseManager.getInstance();
        sessionManager = SessionManager.getInstance(this);

        rvSubjects = findViewById(R.id.rvSubjects);
        loadingView = findViewById(R.id.loadingView);

        rvSubjects.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SubjectAttendanceAdapter(summaryList, summary -> {
            Intent intent = new Intent(this, AttendanceCalendarActivity.class);
            intent.putExtra(Constants.KEY_CLASS_ID, summary.getClassId());
            intent.putExtra(Constants.KEY_CLASS_NAME, summary.getClassName());
            startActivity(intent);
        });
        rvSubjects.setAdapter(adapter);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        loadData();
    }

    private void loadData() {
        loadingView.setVisibility(View.VISIBLE);
        String studentId = sessionManager.getUserId();
        firebaseManager.getDb().collection(FirebaseManager.COLLECTION_ATTENDANCE)
                .whereEqualTo("studentId", studentId)
                .get().addOnSuccessListener(snapshots -> {
                    Map<String, AttendanceSummary> map = new HashMap<>();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        String classId = doc.getString("classId");
                        String className = doc.getString("className");
                        String status = doc.getString("status");
                        if (classId == null) continue;
                        AttendanceSummary s = map.getOrDefault(classId, new AttendanceSummary(studentId, classId));
                        s.setClassName(className);
                        s.setTotalClasses(s.getTotalClasses() + 1);
                        if ("present".equals(status)) s.setPresentCount(s.getPresentCount() + 1);
                        else s.setAbsentCount(s.getAbsentCount() + 1);
                        map.put(classId, s);
                    }
                    summaryList.clear();
                    for (AttendanceSummary s : map.values()) { s.calculate(); summaryList.add(s); }
                    summaryList.sort((a, b) -> Double.compare(a.getPercentage(), b.getPercentage()));
                    adapter.notifyDataSetChanged();
                    loadingView.setVisibility(View.GONE);
                });
    }
}
