package com.sams.attendance.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.sams.attendance.R;
import com.sams.attendance.adapters.ManageUsersAdapter;
import com.sams.attendance.models.User;
import com.sams.attendance.utils.Constants;
import com.sams.attendance.utils.FirebaseManager;

import java.util.ArrayList;
import java.util.List;

public class ManageTeachersActivity extends AppCompatActivity {

    private RecyclerView rvTeachers;
    private View loadingView, emptyState;
    private FirebaseManager firebaseManager;
    private ManageUsersAdapter adapter;
    private List<User> teacherList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_students); // Reuse same layout

        firebaseManager = FirebaseManager.getInstance();

        rvTeachers = findViewById(R.id.rvStudents);
        loadingView = findViewById(R.id.loadingView);
        emptyState = findViewById(R.id.emptyState);

        rvTeachers.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ManageUsersAdapter(teacherList, new ManageUsersAdapter.UserActionListener() {
            @Override public void onEdit(User user) {
                Toast.makeText(ManageTeachersActivity.this, "Edit: " + user.getName(), Toast.LENGTH_SHORT).show();
            }
            @Override public void onDelete(User user) {
                firebaseManager.getDb()
                        .collection(FirebaseManager.COLLECTION_USERS)
                        .document(user.getUserId())
                        .delete();
            }
        });
        rvTeachers.setAdapter(adapter);

        if (getSupportActionBar() != null) getSupportActionBar().setTitle("Manage Teachers");
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        loadTeachers();
    }

    private void loadTeachers() {
        loadingView.setVisibility(View.VISIBLE);
        firebaseManager.getDb()
                .collection(FirebaseManager.COLLECTION_USERS)
                .whereEqualTo("role", Constants.ROLE_TEACHER)
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null || snapshots == null) { loadingView.setVisibility(View.GONE); return; }
                    teacherList.clear();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        teacherList.add(doc.toObject(User.class));
                    }
                    adapter.notifyDataSetChanged();
                    loadingView.setVisibility(View.GONE);
                    emptyState.setVisibility(teacherList.isEmpty() ? View.VISIBLE : View.GONE);
                });
    }
}
