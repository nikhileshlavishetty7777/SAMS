package com.sams.attendance.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.sams.attendance.R;
import com.sams.attendance.utils.FirebaseManager;

public class ForgotPasswordActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        TextInputEditText etEmail = findViewById(R.id.etEmail);
        MaterialButton btnReset = findViewById(R.id.btnReset);
        View progressOverlay = findViewById(R.id.progressOverlay);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        btnReset.setOnClickListener(v -> {
            String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
            if (TextUtils.isEmpty(email)) {
                Toast.makeText(this, "Enter your email address", Toast.LENGTH_SHORT).show();
                return;
            }
            progressOverlay.setVisibility(View.VISIBLE);
            btnReset.setEnabled(false);
            FirebaseManager.getInstance().getAuth()
                    .sendPasswordResetEmail(email)
                    .addOnCompleteListener(task -> {
                        progressOverlay.setVisibility(View.GONE);
                        btnReset.setEnabled(true);
                        if (task.isSuccessful()) {
                            Toast.makeText(this, "Password reset email sent!", Toast.LENGTH_LONG).show();
                            finish();
                        } else {
                            String error = task.getException() != null ?
                                    task.getException().getMessage() : "Failed to send reset email";
                            Toast.makeText(this, error, Toast.LENGTH_LONG).show();
                        }
                    });
        });
    }
}
