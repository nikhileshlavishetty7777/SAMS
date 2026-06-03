package com.sams.attendance.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.sams.attendance.R;
import com.sams.attendance.models.ClassModel;
import com.sams.attendance.utils.AnimationUtils;

import java.util.List;

public class ClassCardAdapter extends RecyclerView.Adapter<ClassCardAdapter.ViewHolder> {

    public interface ClassActionListener {
        void onMarkAttendance(ClassModel classModel);
        void onViewHistory(ClassModel classModel);
        void onQRAttendance(ClassModel classModel);
        void onFaceAttendance(ClassModel classModel);
    }

    private final List<ClassModel> classes;
    private final ClassActionListener listener;

    public ClassCardAdapter(List<ClassModel> classes, ClassActionListener listener) {
        this.classes = classes;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_class_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        ClassModel cls = classes.get(position);

        holder.tvClassName.setText(cls.getClassName());
        holder.tvSubject.setText(cls.getSubject());
        holder.tvRoom.setText(cls.getRoom() != null ? "Room: " + cls.getRoom() : "");
        holder.tvSchedule.setText(cls.getSchedule() != null ? cls.getSchedule() : "");
        holder.tvSemester.setText(cls.getSemester() != null ? cls.getSemester() : "");

        int studentCount = cls.getStudentIds() != null ? cls.getStudentIds().size() : 0;
        holder.tvStudentCount.setText(studentCount + " students");

        holder.btnMarkAttendance.setOnClickListener(v -> {
            AnimationUtils.pulse(v);
            listener.onMarkAttendance(cls);
        });
        holder.btnViewHistory.setOnClickListener(v -> listener.onViewHistory(cls));
        holder.btnQR.setOnClickListener(v -> listener.onQRAttendance(cls));
        holder.btnFace.setOnClickListener(v -> listener.onFaceAttendance(cls));

        AnimationUtils.slideInFromBottom(holder.itemView, 250 + (position * 80L));
        android.util.Log.d(
                "STUDENT_COUNT",
                "Class: " + cls.getClassName() +
                        " StudentIds: " + cls.getStudentIds()
        );
    }


    @Override
    public int getItemCount() { return classes.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvClassName, tvSubject, tvRoom, tvSchedule, tvSemester, tvStudentCount;
        MaterialButton btnMarkAttendance, btnViewHistory, btnQR, btnFace;

        ViewHolder(View itemView) {
            super(itemView);
            tvClassName = itemView.findViewById(R.id.tvClassName);
            tvSubject = itemView.findViewById(R.id.tvSubject);
            tvRoom = itemView.findViewById(R.id.tvRoom);
            tvSchedule = itemView.findViewById(R.id.tvSchedule);
            tvSemester = itemView.findViewById(R.id.tvSemester);
            tvStudentCount = itemView.findViewById(R.id.tvStudentCount);
            btnMarkAttendance = itemView.findViewById(R.id.btnMarkAttendance);
            btnViewHistory = itemView.findViewById(R.id.btnViewHistory);
            btnQR = itemView.findViewById(R.id.btnQR);
            btnFace = itemView.findViewById(R.id.btnFace);
        }
    }
}
