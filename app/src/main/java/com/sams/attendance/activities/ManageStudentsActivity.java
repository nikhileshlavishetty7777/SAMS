package com.sams.attendance.activities;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.sams.attendance.R;
import com.sams.attendance.adapters.ManageUsersAdapter;
import com.sams.attendance.models.User;
import com.sams.attendance.utils.Constants;
import com.sams.attendance.utils.FirebaseManager;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ManageStudentsActivity extends AppCompatActivity {

    private RecyclerView rvStudents;
    private TextInputEditText etSearch;
    private View loadingView, emptyState;

    private FirebaseManager firebaseManager;
    private ManageUsersAdapter adapter;
    private List<User> allStudents = new ArrayList<>();
    private List<User> filteredStudents = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_students);

        firebaseManager = FirebaseManager.getInstance();
        initViews();
        loadStudents();
    }

    private void initViews() {
        rvStudents = findViewById(R.id.rvStudents);
        etSearch = findViewById(R.id.etSearch);
        loadingView = findViewById(R.id.loadingView);
        emptyState = findViewById(R.id.emptyState);

        rvStudents.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ManageUsersAdapter(filteredStudents, new ManageUsersAdapter.UserActionListener() {
            @Override
            public void onEdit(User user) {
                showEditDialog(user);
            }

            @Override
            public void onDelete(User user) {
                showDeleteConfirm(user);
            }
        });
        rvStudents.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filterStudents(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void loadStudents() {
        loadingView.setVisibility(View.VISIBLE);

        firebaseManager.getDb()
                .collection(FirebaseManager.COLLECTION_USERS)
                .whereEqualTo("role", Constants.ROLE_STUDENT)
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null || snapshots == null) {
                        loadingView.setVisibility(View.GONE);
                        return;
                    }
                    allStudents.clear();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        User user = doc.toObject(User.class);
                        allStudents.add(user);
                    }
                    filterStudents(etSearch.getText() != null ? etSearch.getText().toString() : "");
                    loadingView.setVisibility(View.GONE);
                });
    }

    private void filterStudents(String query) {
        filteredStudents.clear();
        if (query.isEmpty()) {
            filteredStudents.addAll(allStudents);
        } else {
            String q = query.toLowerCase();
            for (User u : allStudents) {
                if ((u.getName() != null && u.getName().toLowerCase().contains(q)) ||
                        (u.getRollNo() != null && u.getRollNo().toLowerCase().contains(q)) ||
                        (u.getEmail() != null && u.getEmail().toLowerCase().contains(q))) {
                    filteredStudents.add(u);
                }
            }
        }
        adapter.notifyDataSetChanged();
        emptyState.setVisibility(filteredStudents.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showDeleteConfirm(User user) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Student")
                .setMessage("Are you sure you want to delete " + user.getName() + "?")
                .setPositiveButton("Delete", (d, w) -> deleteStudent(user))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteStudent(User user) {
        firebaseManager.getDb()
                .collection(FirebaseManager.COLLECTION_USERS)
                .document(user.getUserId())
                .delete()
                .addOnSuccessListener(v ->
                        Toast.makeText(this, user.getName() + " deleted", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void showEditDialog(User user) {
        // Launch profile edit
        Toast.makeText(this, "Edit: " + user.getName(), Toast.LENGTH_SHORT).show();
    }
}
