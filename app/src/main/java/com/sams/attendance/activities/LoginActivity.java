package com.sams.attendance.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.sams.attendance.R;
import com.sams.attendance.models.User;
import com.sams.attendance.utils.FirebaseManager;
import com.sams.attendance.utils.SessionManager;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin;
    private TextView btnForgotPassword, btnRegister;
    private View progressOverlay;

    private FirebaseManager firebaseManager;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        firebaseManager = FirebaseManager.getInstance();
        sessionManager = SessionManager.getInstance(this);

        initViews();
        setupClickListeners();
    }

    private void initViews() {

        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        btnLogin = findViewById(R.id.btnLogin);

        btnForgotPassword = findViewById(R.id.btnForgotPassword);
        btnRegister = findViewById(R.id.btnRegister);

        progressOverlay = findViewById(R.id.progressOverlay);
    }

    private void setupClickListeners() {

        btnLogin.setOnClickListener(v -> attemptLogin());

        btnForgotPassword.setOnClickListener(v ->
                startActivity(new Intent(this, ForgotPasswordActivity.class)));

        btnRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void attemptLogin() {

        String email = etEmail.getText() != null
                ? etEmail.getText().toString().trim()
                : "";

        String password = etPassword.getText() != null
                ? etPassword.getText().toString().trim()
                : "";

        if (TextUtils.isEmpty(email)) {
            tilEmail.setError("Email is required");
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Enter valid email");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            tilPassword.setError("Password is required");
            return;
        }

        tilEmail.setError(null);
        tilPassword.setError(null);

        showLoading(true);

        firebaseManager.getAuth()
                .signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        String uid = firebaseManager.getCurrentUserId();
                        fetchUserAndNavigate(uid);

                    } else {

                        showLoading(false);

                        String error = task.getException() != null
                                ? task.getException().getMessage()
                                : "Login Failed";

                        Toast.makeText(
                                LoginActivity.this,
                                error,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    private void fetchUserAndNavigate(String uid) {

        firebaseManager.getDb()
                .collection(FirebaseManager.COLLECTION_USERS)
                .document(uid)
                .get()
                .addOnSuccessListener(doc -> {

                    showLoading(false);

                    if (!doc.exists()) {

                        Toast.makeText(
                                this,
                                "User profile not found",
                                Toast.LENGTH_LONG
                        ).show();

                        FirebaseAuth.getInstance().signOut();
                        return;
                    }

                    User user = doc.toObject(User.class);

                    if (user == null) {
                        return;
                    }

                    sessionManager.saveSession(
                            user.getUserId(),
                            user.getName(),
                            user.getEmail(),
                            user.getRole()
                    );

                    if (user.getRollNo() != null) {
                        sessionManager.setRollNo(user.getRollNo());
                    }

                    if (user.getDepartment() != null) {
                        sessionManager.setDepartment(user.getDepartment());
                    }

                    navigateToDashboard(user.getRole());
                })
                .addOnFailureListener(e -> {

                    showLoading(false);

                    Toast.makeText(
                            this,
                            e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void navigateToDashboard(String role) {

        Intent intent;

        if ("admin".equalsIgnoreCase(role)) {

            intent = new Intent(
                    this,
                    AdminDashboardActivity.class
            );

        } else if ("teacher".equalsIgnoreCase(role)) {

            intent = new Intent(
                    this,
                    TeacherDashboardActivity.class
            );

        } else {

            intent = new Intent(
                    this,
                    StudentDashboardActivity.class
            );
        }

        intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    private void showLoading(boolean show) {

        progressOverlay.setVisibility(
                show ? View.VISIBLE : View.GONE
        );

        btnLogin.setEnabled(!show);

        btnLogin.setText(
                show ? "Signing In..." : "Sign In"
        );
    }
}