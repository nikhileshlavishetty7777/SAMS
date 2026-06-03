package com.sams.attendance.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.sams.attendance.R;
import com.sams.attendance.models.AttendanceSummary;
import java.util.List;

public class LowAttendanceAdapter extends RecyclerView.Adapter<LowAttendanceAdapter.ViewHolder> {
    private final List<AttendanceSummary> summaries;

    public LowAttendanceAdapter(List<AttendanceSummary> summaries) { this.summaries = summaries; }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_low_attendance, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AttendanceSummary s = summaries.get(position);
        holder.tvName.setText(s.getStudentName() != null ? s.getStudentName() : s.getStudentId());
        holder.tvClass.setText(s.getClassName() != null ? s.getClassName() : s.getClassId());
        holder.tvPercent.setText(String.format("%.1f%%", s.getPercentage()));
        holder.tvPresent.setText(s.getPresentCount() + "/" + s.getTotalClasses());
        holder.progressBar.setProgress((int) s.getPercentage());
        holder.tvPercent.setTextColor(s.getAttendanceColor());

        // Warning badge
        holder.tvWarning.setVisibility(s.getPercentage() < 60 ? View.VISIBLE : View.GONE);
    }

    @Override public int getItemCount() { return summaries.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvClass, tvPercent, tvPresent, tvWarning;
        ProgressBar progressBar;
        ViewHolder(View v) {
            super(v);
            tvName = v.findViewById(R.id.tvStudentName);
            tvClass = v.findViewById(R.id.tvClassName);
            tvPercent = v.findViewById(R.id.tvPercentage);
            tvPresent = v.findViewById(R.id.tvPresent);
            tvWarning = v.findViewById(R.id.tvWarning);
            progressBar = v.findViewById(R.id.progressBar);
        }
    }
}
