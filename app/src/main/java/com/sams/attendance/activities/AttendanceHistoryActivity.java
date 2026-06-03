package com.sams.attendance.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.sams.attendance.R;
import com.sams.attendance.adapters.AttendanceHistoryAdapter;
import com.sams.attendance.models.AttendanceRecord;
import com.sams.attendance.utils.Constants;
import com.sams.attendance.utils.FirebaseManager;
import com.sams.attendance.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class AttendanceHistoryActivity extends AppCompatActivity {

    private RecyclerView rvHistory;
    private TextView tvClassName, tvTotalSessions, tvPresentSessions;
    private View loadingView, emptyState;

    private String classId, className;
    private FirebaseManager firebaseManager;
    private SessionManager sessionManager;
    private AttendanceHistoryAdapter adapter;
    private List<AttendanceRecord> recordList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance_history);

        classId = getIntent().getStringExtra(Constants.KEY_CLASS_ID);
        className = getIntent().getStringExtra(Constants.KEY_CLASS_NAME);

        firebaseManager = FirebaseManager.getInstance();
        sessionManager = SessionManager.getInstance(this);

        initViews();
        loadHistory();
    }

    private void initViews() {
        rvHistory = findViewById(R.id.rvHistory);
        tvClassName = findViewById(R.id.tvClassName);
        tvTotalSessions = findViewById(R.id.tvTotalSessions);
        tvPresentSessions = findViewById(R.id.tvPresentSessions);
        loadingView = findViewById(R.id.loadingView);
        emptyState = findViewById(R.id.emptyState);

        tvClassName.setText(className != null ? className : "Attendance History");

        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AttendanceHistoryAdapter(recordList);
        rvHistory.setAdapter(adapter);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void loadHistory() {
        loadingView.setVisibility(View.VISIBLE);

        Query query = firebaseManager.getDb()
                .collection(FirebaseManager.COLLECTION_ATTENDANCE)
                .whereEqualTo("classId", classId)
                .orderBy("date", Query.Direction.DESCENDING);

        // If student, filter by their ID
        if (sessionManager.isStudent()) {
            query = query.whereEqualTo("studentId", sessionManager.getUserId());
        }

        query.addSnapshotListener((snapshots, e) -> {
            if (e != null || snapshots == null) {
                loadingView.setVisibility(View.GONE);
                return;
            }

            recordList.clear();
            int presentCount = 0;

            for (QueryDocumentSnapshot doc : snapshots) {
                AttendanceRecord record = doc.toObject(AttendanceRecord.class);
                recordList.add(record);
                if (record.isPresent()) presentCount++;
            }

            adapter.notifyDataSetChanged();
            loadingView.setVisibility(View.GONE);

            tvTotalSessions.setText(String.valueOf(recordList.size()));
            tvPresentSessions.setText(String.valueOf(presentCount));

            emptyState.setVisibility(recordList.isEmpty() ? View.VISIBLE : View.GONE);
            rvHistory.setVisibility(recordList.isEmpty() ? View.GONE : View.VISIBLE);
        });
    }
}
