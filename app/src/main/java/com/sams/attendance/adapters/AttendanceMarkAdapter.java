package com.sams.attendance.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButtonToggleGroup;
import com.sams.attendance.R;
import com.sams.attendance.models.User;

import java.util.List;
import java.util.Map;

public class AttendanceMarkAdapter extends RecyclerView.Adapter<AttendanceMarkAdapter.ViewHolder> {

    public interface OnStatusChangeListener {
        void onStatusChanged(String studentId, String status);
    }

    private final List<User> students;
    private final Map<String, String> attendanceMap;
    private final OnStatusChangeListener listener;

    public AttendanceMarkAdapter(List<User> students, Map<String, String> attendanceMap,
                                  OnStatusChangeListener listener) {
        this.students = students;
        this.attendanceMap = attendanceMap;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_attendance_mark, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        User student = students.get(position);
        holder.tvName.setText(student.getName());
        holder.tvRollNo.setText(student.getRollNo() != null ? student.getRollNo() : "");
        holder.tvInitial.setText(student.getName() != null && !student.getName().isEmpty()
                ? String.valueOf(student.getName().charAt(0)).toUpperCase() : "?");

        String currentStatus = attendanceMap.getOrDefault(student.getUserId(), "absent");

        // Set toggle state without triggering listener
        holder.toggleGroup.clearChecked();
        if ("present".equals(currentStatus)) {
            holder.toggleGroup.check(R.id.btnPresent);
        } else {
            holder.toggleGroup.check(R.id.btnAbsent);
        }

        // Update card background color
        updateCardColor(holder, currentStatus);

        holder.toggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            String status = checkedId == R.id.btnPresent ? "present" : "absent";
            attendanceMap.put(student.getUserId(), status);
            updateCardColor(holder, status);
            listener.onStatusChanged(student.getUserId(), status);
        });
    }

    private void updateCardColor(ViewHolder holder, String status) {
        int color = "present".equals(status)
                ? holder.itemView.getContext().getColor(R.color.present_bg)
                : holder.itemView.getContext().getColor(R.color.absent_bg);
        holder.itemView.setBackgroundColor(color);
    }

    @Override
    public int getItemCount() { return students.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvRollNo, tvInitial;
        MaterialButtonToggleGroup toggleGroup;

        ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvRollNo = itemView.findViewById(R.id.tvRollNo);
            tvInitial = itemView.findViewById(R.id.tvInitial);
            toggleGroup = itemView.findViewById(R.id.toggleGroup);
        }
    }
}
