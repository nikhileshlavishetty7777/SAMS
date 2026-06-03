package com.sams.attendance.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.sams.attendance.R;
import com.sams.attendance.models.AttendanceRecord;
import java.util.List;

public class AttendanceHistoryAdapter extends RecyclerView.Adapter<AttendanceHistoryAdapter.ViewHolder> {
    private final List<AttendanceRecord> records;

    public AttendanceHistoryAdapter(List<AttendanceRecord> records) { this.records = records; }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_attendance_history, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AttendanceRecord r = records.get(position);
        holder.tvDate.setText(r.getDate());
        holder.tvStudent.setText(r.getStudentName() != null ? r.getStudentName() : r.getStudentId());
        holder.tvStatus.setText(r.isPresent() ? "Present" : r.isLate() ? "Late" : "Absent");
        holder.tvStatus.setTextColor(holder.itemView.getContext().getColor(
                r.isPresent() ? R.color.status_excellent :
                        r.isLate() ? R.color.status_average : R.color.status_poor));

        int bgColor = r.isPresent() ? R.color.present_bg : R.color.absent_bg;
        holder.statusIndicator.setBackgroundColor(holder.itemView.getContext().getColor(bgColor));
    }

    @Override public int getItemCount() { return records.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvStudent, tvStatus;
        View statusIndicator;
        ViewHolder(View v) {
            super(v);
            tvDate = v.findViewById(R.id.tvDate);
            tvStudent = v.findViewById(R.id.tvStudentName);
            tvStatus = v.findViewById(R.id.tvStatus);
            statusIndicator = v.findViewById(R.id.statusIndicator);
        }
    }
}
