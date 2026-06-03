package com.sams.attendance.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.sams.attendance.R;
import com.sams.attendance.models.User;
import java.util.List;

public class ManageUsersAdapter extends RecyclerView.Adapter<ManageUsersAdapter.ViewHolder> {

    public interface UserActionListener {
        void onEdit(User user);
        void onDelete(User user);
    }

    private final List<User> users;
    private final UserActionListener listener;

    public ManageUsersAdapter(List<User> users, UserActionListener listener) {
        this.users = users;
        this.listener = listener;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_manage_user, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        User user = users.get(position);
        holder.tvName.setText(user.getName());
        holder.tvEmail.setText(user.getEmail());
        holder.tvRollOrDept.setText(
                user.getRollNo() != null && !user.getRollNo().isEmpty()
                        ? "Roll: " + user.getRollNo()
                        : user.getDepartment() != null ? user.getDepartment() : "");
        holder.tvInitial.setText(user.getName() != null && !user.getName().isEmpty()
                ? String.valueOf(user.getName().charAt(0)).toUpperCase() : "?");

        holder.btnEdit.setOnClickListener(v -> listener.onEdit(user));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(user));
    }

    @Override public int getItemCount() { return users.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvEmail, tvRollOrDept, tvInitial;
        MaterialButton btnEdit, btnDelete;
        ViewHolder(View v) {
            super(v);
            tvName = v.findViewById(R.id.tvName);
            tvEmail = v.findViewById(R.id.tvEmail);
            tvRollOrDept = v.findViewById(R.id.tvRollOrDept);
            tvInitial = v.findViewById(R.id.tvInitial);
            btnEdit = v.findViewById(R.id.btnEdit);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
}
