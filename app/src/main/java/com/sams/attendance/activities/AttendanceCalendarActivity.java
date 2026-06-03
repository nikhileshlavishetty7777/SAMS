package com.sams.attendance.activities;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import java.util.Calendar;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.prolificinteractive.materialcalendarview.CalendarDay;
import com.prolificinteractive.materialcalendarview.MaterialCalendarView;
import com.prolificinteractive.materialcalendarview.OnDateSelectedListener;
import com.sams.attendance.R;
import com.sams.attendance.utils.Constants;
import com.sams.attendance.utils.FirebaseManager;
import com.sams.attendance.utils.SessionManager;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AttendanceCalendarActivity extends AppCompatActivity {

    private MaterialCalendarView calendarView;
    private TextView tvSelectedDate, tvSelectedStatus, tvClassName;
    private TextView tvPresentDays, tvAbsentDays, tvPercentage;
    private View loadingView;

    private String classId, className;
    private FirebaseManager firebaseManager;
    private SessionManager sessionManager;
    private Map<String, String> dateStatusMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance_calendar);

        classId = getIntent().getStringExtra(Constants.KEY_CLASS_ID);
        className = getIntent().getStringExtra(Constants.KEY_CLASS_NAME);

        firebaseManager = FirebaseManager.getInstance();
        sessionManager = SessionManager.getInstance(this);

        initViews();
        loadCalendarData();
    }

    private void initViews() {
        calendarView = findViewById(R.id.calendarView);
        tvSelectedDate = findViewById(R.id.tvSelectedDate);
        tvSelectedStatus = findViewById(R.id.tvSelectedStatus);
        tvClassName = findViewById(R.id.tvClassName);
        tvPresentDays = findViewById(R.id.tvPresentDays);
        tvAbsentDays = findViewById(R.id.tvAbsentDays);
        tvPercentage = findViewById(R.id.tvPercentage);
        loadingView = findViewById(R.id.loadingView);

        tvClassName.setText(className != null ? className : "All Classes");

        calendarView.setOnDateChangedListener((widget, day, selected) -> {
            if (selected) {
                String dateKey = String.format("%04d-%02d-%02d",
                        day.getYear(), day.getMonth(), day.getDay());
                String status = dateStatusMap.get(dateKey);
                updateSelectedDateUI(dateKey, status);
            }
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void loadCalendarData() {
        loadingView.setVisibility(View.VISIBLE);
        String studentId = sessionManager.getUserId();

        com.google.firebase.firestore.Query query = firebaseManager.getDb()
                .collection(FirebaseManager.COLLECTION_ATTENDANCE)
                .whereEqualTo("studentId", studentId);

        if (classId != null && !classId.isEmpty()) {
            query = query.whereEqualTo("classId", classId);
        }

        query.get().addOnSuccessListener(snapshots -> {
            dateStatusMap.clear();
            List<CalendarDay> presentDays = new ArrayList<>();
            List<CalendarDay> absentDays = new ArrayList<>();

            for (QueryDocumentSnapshot doc : snapshots) {
                String date = doc.getString("date");
                String status = doc.getString("status");
                if (date == null || status == null) continue;

                dateStatusMap.put(date, status);

                try {
                    Date parsed = new SimpleDateFormat(Constants.DATE_FORMAT, Locale.getDefault()).parse(date);
                    if (parsed != null) {
                        java.util.Calendar cal = java.util.Calendar.getInstance();
                        cal.setTime(parsed);
                        CalendarDay day = CalendarDay.from(
                                cal.get(Calendar.YEAR),
                                cal.get(Calendar.MONTH) + 1,
                                cal.get(Calendar.DAY_OF_MONTH)
                        );
                        if ("present".equals(status)) presentDays.add(day);
                        else absentDays.add(day);
                    }
                } catch (ParseException ignored) {}
            }

            // Decorate calendar
            calendarView.addDecorator(new CalendarDecorator(
                    getColor(R.color.status_excellent), presentDays));
            calendarView.addDecorator(new CalendarDecorator(
                    getColor(R.color.status_poor), absentDays));

            int total = presentDays.size() + absentDays.size();
            double pct = total > 0 ? (presentDays.size() * 100.0 / total) : 0;

            tvPresentDays.setText(String.valueOf(presentDays.size()));
            tvAbsentDays.setText(String.valueOf(absentDays.size()));
            tvPercentage.setText(String.format("%.1f%%", pct));
            tvPercentage.setTextColor(pct >= 75 ? getColor(R.color.status_excellent)
                    : getColor(R.color.status_poor));

            loadingView.setVisibility(View.GONE);
        });
    }

    private void updateSelectedDateUI(String dateKey, String status) {
        tvSelectedDate.setText(dateKey);
        if (status == null) {
            tvSelectedStatus.setText("No class");
            tvSelectedStatus.setTextColor(getColor(R.color.text_secondary));
        } else if ("present".equals(status)) {
            tvSelectedStatus.setText("✅ Present");
            tvSelectedStatus.setTextColor(getColor(R.color.status_excellent));
        } else {
            tvSelectedStatus.setText("❌ Absent");
            tvSelectedStatus.setTextColor(getColor(R.color.status_poor));
        }
    }

    // Inner decorator class for calendar coloring
    private static class CalendarDecorator implements com.prolificinteractive.materialcalendarview.DayViewDecorator {
        private final int color;
        private final List<CalendarDay> days;

        CalendarDecorator(int color, List<CalendarDay> days) {
            this.color = color;
            this.days = days;
        }

        @Override
        public boolean shouldDecorate(CalendarDay day) {
            return days.contains(day);
        }

        @Override
        public void decorate(com.prolificinteractive.materialcalendarview.DayViewFacade view) {
            view.addSpan(new com.prolificinteractive.materialcalendarview.spans.DotSpan(8f, color));
        }
    }
}
