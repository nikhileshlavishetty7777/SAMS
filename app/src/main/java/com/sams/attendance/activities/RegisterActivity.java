package com.sams.attendance.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.sams.attendance.R;
import com.sams.attendance.models.User;
import com.sams.attendance.utils.Constants;
import com.sams.attendance.utils.FirebaseManager;

public class RegisterActivity extends AppCompatActivity {

    private MaterialCardView cardStudent, cardTeacher;

    private TextInputEditText etName, etEmail, etPassword, etPhone, etRollNo;
    private TextInputLayout tilRollNo;
    private AutoCompleteTextView ddDepartment;
    private MaterialButton btnRegister;
    private View progressOverlay;

    private String selectedRole = Constants.ROLE_STUDENT;
    private FirebaseManager firebaseManager;

    private final String[] departments = {
            "Computer Science", "Information Technology", "Electronics",
            "Mechanical", "Civil", "Chemical", "Mathematics", "Physics"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        firebaseManager = FirebaseManager.getInstance();
        initViews();
        setupRoleToggle();
        setupDepartmentDropdown();
        setupClickListeners();
    }

    private void initViews() {
        cardStudent = findViewById(R.id.cardStudent);
        cardTeacher = findViewById(R.id.cardTeacher);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etPhone = findViewById(R.id.etPhone);
        etRollNo = findViewById(R.id.etRollNo);
        tilRollNo = findViewById(R.id.tilRollNo);
        ddDepartment = findViewById(R.id.ddDepartment);
        btnRegister = findViewById(R.id.btnRegister);
        progressOverlay = findViewById(R.id.progressOverlay);

        // Back button
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void setupRoleToggle() {
        if (cardStudent == null || cardTeacher == null ) {
            throw new RuntimeException("Role cards not initialized. Check findViewById()");
        }
        cardStudent.setOnClickListener(v -> {
            selectedRole = Constants.ROLE_STUDENT;
            cardStudent.setStrokeWidth(3);
            cardTeacher.setStrokeWidth(0);
            tilRollNo.setVisibility(View.VISIBLE);
        });
        cardTeacher.setOnClickListener(v -> {
            selectedRole = Constants.ROLE_TEACHER;
            cardTeacher.setStrokeWidth(3);
            cardStudent.setStrokeWidth(0);
            tilRollNo.setVisibility(View.GONE);
        });
        cardStudent.setStrokeWidth(3);
    }

    private void setupDepartmentDropdown() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, R.layout.dropdown_item, departments);
        ddDepartment.setAdapter(adapter);
    }

    private void setupClickListeners() {
        btnRegister.setOnClickListener(v -> attemptRegister());
    }

    private void attemptRegister() {
        String name = getTextFrom(etName);
        String email = getTextFrom(etEmail);
        String password = getTextFrom(etPassword);
        String phone = getTextFrom(etPhone);
        String rollNo = getTextFrom(etRollNo);
        String department = ddDepartment.getText().toString().trim();
        String role;

// AUTO ADMIN CHECK
        if (email.equals("admin@gmail.com")) {
            role = Constants.ROLE_ADMIN;
        } else {
            role = selectedRole;
        }


        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) ||
                TextUtils.isEmpty(password) || TextUtils.isEmpty(department)) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }
        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(true);

        firebaseManager.getAuth().createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String uid = firebaseManager.getCurrentUserId();
                        User user = new User(uid, name, email, role);
                        user.setPhone(phone);
                        user.setDepartment(department);
                        if (selectedRole.equals(Constants.ROLE_STUDENT)) {
                            user.setRollNo(rollNo);
                        }

                        firebaseManager.getDb()
                                .collection(FirebaseManager.COLLECTION_USERS)
                                .document(uid)
                                .set(user)
                                .addOnSuccessListener(aVoid -> {
                                    showLoading(false);
                                    Toast.makeText(this, "Registration successful!", Toast.LENGTH_SHORT).show();
                                    // Go to login
                                    Intent intent = new Intent(this, LoginActivity.class);
                                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                    startActivity(intent);
                                    finish();
                                })
                                .addOnFailureListener(e -> {
                                    showLoading(false);
                                    Toast.makeText(this, "Failed to save profile: " + e.getMessage(),
                                            Toast.LENGTH_SHORT).show();
                                });
                    } else {
                        showLoading(false);
                        String error = task.getException() != null ?
                                task.getException().getMessage() : "Registration failed";
                        Toast.makeText(this, error, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private String getTextFrom(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private void showLoading(boolean show) {
        progressOverlay.setVisibility(show ? View.VISIBLE : View.GONE);
        btnRegister.setEnabled(!show);
    }
}
