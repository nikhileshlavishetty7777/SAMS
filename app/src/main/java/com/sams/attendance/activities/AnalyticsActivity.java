package com.sams.attendance.activities;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.sams.attendance.R;
import com.sams.attendance.adapters.LowAttendanceAdapter;
import com.sams.attendance.models.AttendanceSummary;
import com.sams.attendance.utils.FirebaseManager;
import com.sams.attendance.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class AnalyticsActivity extends AppCompatActivity {

    private PieChart pieChartOverall;
    private LineChart lineChartTrend;
    private RecyclerView rvLowAttendance;
    private TextView tvAvgAttendance, tvTotalStudents, tvLowCount;
    private View loadingView;

    private FirebaseManager firebaseManager;
    private SessionManager sessionManager;
    private List<AttendanceSummary> lowAttendanceList = new ArrayList<>();
    private LowAttendanceAdapter lowAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analytics);

        firebaseManager = FirebaseManager.getInstance();
        sessionManager = SessionManager.getInstance(this);

        initViews();
        loadAnalyticsData();
    }

    private void initViews() {
        pieChartOverall = findViewById(R.id.pieChartOverall);
        lineChartTrend = findViewById(R.id.lineChartTrend);
        rvLowAttendance = findViewById(R.id.rvLowAttendance);
        tvAvgAttendance = findViewById(R.id.tvAvgAttendance);
        tvTotalStudents = findViewById(R.id.tvTotalStudents);
        tvLowCount = findViewById(R.id.tvLowCount);
        loadingView = findViewById(R.id.loadingView);

        rvLowAttendance.setLayoutManager(new LinearLayoutManager(this));
        lowAdapter = new LowAttendanceAdapter(lowAttendanceList);
        rvLowAttendance.setAdapter(lowAdapter);

        setupCharts();

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void setupCharts() {
        // Pie chart style
        pieChartOverall.setHoleRadius(55f);
        pieChartOverall.setTransparentCircleRadius(60f);
        pieChartOverall.getDescription().setEnabled(false);
        pieChartOverall.setDrawEntryLabels(true);
        pieChartOverall.setEntryLabelColor(Color.WHITE);
        pieChartOverall.setEntryLabelTextSize(11f);
        pieChartOverall.getLegend().setTextColor(getColor(R.color.text_primary));

        // Line chart style
        lineChartTrend.getDescription().setEnabled(false);
        lineChartTrend.setDrawGridBackground(false);
        lineChartTrend.getAxisRight().setEnabled(false);
        lineChartTrend.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        lineChartTrend.getXAxis().setTextColor(getColor(R.color.text_secondary));
        lineChartTrend.getAxisLeft().setTextColor(getColor(R.color.text_secondary));
        lineChartTrend.getAxisLeft().setAxisMinimum(0f);
        lineChartTrend.getAxisLeft().setAxisMaximum(100f);
        lineChartTrend.getLegend().setTextColor(getColor(R.color.text_primary));
    }

    private void loadAnalyticsData() {
        loadingView.setVisibility(View.VISIBLE);

        // Get teacher's class IDs if teacher, or all if admin
        String scope = sessionManager.isTeacher() ? sessionManager.getUserId() : null;

        // Fetch all attendance records
        firebaseManager.getDb()
                .collection(FirebaseManager.COLLECTION_ATTENDANCE)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    int totalPresent = 0, totalAbsent = 0;
                    Map<String, Map<String, int[]>> studentClassMap = new HashMap<>();
                    // monthKey -> [present, total]
                    Map<String, int[]> monthlyData = new TreeMap<>();

                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        String studentId = doc.getString("studentId");
                        String classId = doc.getString("classId");
                        String status = doc.getString("status");
                        String date = doc.getString("date");
                        String className = doc.getString("className");

                        if (studentId == null || classId == null) continue;
                        if (scope != null) {
                            // Teacher: only their classes
                            String markedBy = doc.getString("markedBy");
                        }

                        boolean isPresent = "present".equals(status);
                        if (isPresent) totalPresent++;
                        else totalAbsent++;

                        // Per-student per-class
                        Map<String, int[]> classMap = studentClassMap.getOrDefault(studentId, new HashMap<>());
                        int[] counts = classMap.getOrDefault(classId, new int[]{0, 0, 0}); // [present, total, className]
                        counts[1]++;
                        if (isPresent) counts[0]++;
                        classMap.put(classId, counts);
                        studentClassMap.put(studentId, classMap);

                        // Monthly trend
                        if (date != null && date.length() >= 7) {
                            String monthKey = date.substring(0, 7); // "yyyy-MM"
                            int[] monthly = monthlyData.getOrDefault(monthKey, new int[]{0, 0});
                            monthly[1]++;
                            if (isPresent) monthly[0]++;
                            monthlyData.put(monthKey, monthly);
                        }
                    }

                    // Build summary for low attendance detection
                    lowAttendanceList.clear();
                    for (Map.Entry<String, Map<String, int[]>> studentEntry : studentClassMap.entrySet()) {
                        String studentId = studentEntry.getKey();
                        for (Map.Entry<String, int[]> classEntry : studentEntry.getValue().entrySet()) {
                            int[] counts = classEntry.getValue();
                            double pct = counts[1] > 0 ? (counts[0] * 100.0 / counts[1]) : 0;
                            if (pct < 75.0 && counts[1] >= 3) {
                                AttendanceSummary summary = new AttendanceSummary(studentId, classEntry.getKey());
                                summary.setPresentCount(counts[0]);
                                summary.setTotalClasses(counts[1]);
                                summary.setAbsentCount(counts[1] - counts[0]);
                                summary.calculate();
                                lowAttendanceList.add(summary);
                            }
                        }
                    }

                    // Sort by percentage ascending
                    lowAttendanceList.sort((a, b) -> Double.compare(a.getPercentage(), b.getPercentage()));

                    // Fetch student names
                    fetchStudentNames(lowAttendanceList, () -> {
                        lowAdapter.notifyDataSetChanged();
                        tvLowCount.setText(String.valueOf(lowAttendanceList.size()));
                    });

                    int grandTotal = totalPresent + totalAbsent;
                    double avgPct = grandTotal > 0 ? (totalPresent * 100.0 / grandTotal) : 0;
                    tvAvgAttendance.setText(String.format("%.1f%%", avgPct));
                    tvTotalStudents.setText(String.valueOf(studentClassMap.size()));

                    updatePieChart(totalPresent, totalAbsent);
                    updateLineChart(monthlyData);

                    loadingView.setVisibility(View.GONE);
                });
    }

    private void fetchStudentNames(List<AttendanceSummary> summaries, Runnable onDone) {
        if (summaries.isEmpty()) { onDone.run(); return; }
        final int[] count = {0};
        for (AttendanceSummary s : summaries) {
            firebaseManager.getDb()
                    .collection(FirebaseManager.COLLECTION_USERS)
                    .document(s.getStudentId())
                    .get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            s.setStudentName(doc.getString("name"));
                        }
                        count[0]++;
                        if (count[0] == summaries.size()) onDone.run();
                    })
                    .addOnFailureListener(e -> {
                        count[0]++;
                        if (count[0] == summaries.size()) onDone.run();
                    });
        }
    }

    private void updatePieChart(int present, int absent) {
        List<PieEntry> entries = new ArrayList<>();
        if (present > 0) entries.add(new PieEntry(present, "Present"));
        if (absent > 0) entries.add(new PieEntry(absent, "Absent"));

        PieDataSet ds = new PieDataSet(entries, "Overall Attendance");
        ds.setColors(0xFF4CAF50, 0xFFF44336);
        ds.setValueTextColor(Color.WHITE);
        ds.setValueTextSize(13f);
        ds.setSliceSpace(4f);

        pieChartOverall.setData(new PieData(ds));
        pieChartOverall.setHoleColor(getColor(R.color.surface));
        pieChartOverall.animateXY(1200, 1200);
        pieChartOverall.invalidate();
    }

    private void updateLineChart(Map<String, int[]> monthlyData) {
        List<Entry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        int i = 0;

        for (Map.Entry<String, int[]> entry : monthlyData.entrySet()) {
            int[] counts = entry.getValue();
            float pct = counts[1] > 0 ? (counts[0] * 100f / counts[1]) : 0;
            entries.add(new Entry(i, pct));
            // Format month label
            try {
                String[] parts = entry.getKey().split("-");
                Calendar cal = Calendar.getInstance();
                cal.set(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) - 1, 1);
                labels.add(new SimpleDateFormat("MMM", Locale.getDefault()).format(cal.getTime()));
            } catch (Exception e) {
                labels.add(entry.getKey());
            }
            i++;
        }

        LineDataSet ds = new LineDataSet(entries, "Attendance %");
        ds.setColor(getColor(R.color.primary));
        ds.setCircleColor(getColor(R.color.primary));
        ds.setLineWidth(2.5f);
        ds.setCircleRadius(4f);
        ds.setDrawFilled(true);
        ds.setFillColor(getColor(R.color.primary_light));
        ds.setFillAlpha(60);
        ds.setValueTextColor(getColor(R.color.text_primary));
        ds.setValueTextSize(9f);
        ds.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        lineChartTrend.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        lineChartTrend.getXAxis().setGranularity(1f);
        lineChartTrend.setData(new LineData(ds));
        lineChartTrend.animateX(1500);
        lineChartTrend.invalidate();
    }
}
