package com.sams.attendance.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mikhaellopez.circularprogressbar.CircularProgressBar;
import com.sams.attendance.R;
import com.sams.attendance.models.AttendanceSummary;
import com.sams.attendance.utils.AnimationUtils;

import java.util.List;

public class SubjectAttendanceAdapter extends RecyclerView.Adapter<SubjectAttendanceAdapter.ViewHolder> {

    public interface OnSubjectClickListener {
        void onSubjectClicked(AttendanceSummary summary);
    }

    private final List<AttendanceSummary> summaries;
    private final OnSubjectClickListener listener;

    public SubjectAttendanceAdapter(List<AttendanceSummary> summaries, OnSubjectClickListener listener) {
        this.summaries = summaries;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_subject_attendance, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AttendanceSummary summary = summaries.get(position);

        holder.tvClassName.setText(summary.getClassName() != null ? summary.getClassName() : "Unknown");
        holder.tvPresent.setText(summary.getPresentCount() + " / " + summary.getTotalClasses());
        holder.tvStatus.setText(summary.getAttendanceStatus());
        holder.tvPercentage.setText(String.format("%.1f%%", summary.getPercentage()));

        // Color by status
        int color = summary.getAttendanceColor();
        holder.tvStatus.setTextColor(color);
        holder.tvPercentage.setTextColor(color);

        // Low attendance warning
        holder.tvWarning.setVisibility(summary.isLowAttendance() ? View.VISIBLE : View.GONE);

        // Progress bar
        holder.progressBar.setProgressBarColor(color);
        holder.progressBar.setProgressWithAnimation((float) summary.getPercentage(), 1000L);

        // Slide in animation
        AnimationUtils.slideInFromLeft(holder.itemView, 300 + (position * 50L));

        holder.itemView.setOnClickListener(v -> {
            AnimationUtils.pulse(holder.itemView);
            listener.onSubjectClicked(summary);
        });
    }

    @Override
    public int getItemCount() { return summaries.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvClassName, tvPresent, tvStatus, tvPercentage, tvWarning;
        CircularProgressBar progressBar;

        ViewHolder(View itemView) {
            super(itemView);
            tvClassName = itemView.findViewById(R.id.tvClassName);
            tvPresent = itemView.findViewById(R.id.tvPresent);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvPercentage = itemView.findViewById(R.id.tvPercentage);
            tvWarning = itemView.findViewById(R.id.tvWarning);
            progressBar = itemView.findViewById(R.id.progressBar);
        }
    }
}
