package com.sams.attendance.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.storage.StorageReference;
import com.sams.attendance.R;
import com.sams.attendance.utils.FirebaseManager;
import com.sams.attendance.utils.SessionManager;

import de.hdodenhof.circleimageview.CircleImageView;

public class ProfileActivity extends AppCompatActivity {

    private CircleImageView ivProfile;
    private TextInputEditText etName, etPhone, etDepartment;
    private TextView tvEmail, tvRole, tvRollNo;
    private MaterialButton btnSave, btnChangePhoto;

    private FirebaseManager firebaseManager;
    private SessionManager sessionManager;
    private Uri selectedImageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        firebaseManager = FirebaseManager.getInstance();
        sessionManager = SessionManager.getInstance(this);

        initViews();
        loadProfile();
    }

    private void initViews() {
        ivProfile = findViewById(R.id.ivProfile);
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etDepartment = findViewById(R.id.etDepartment);
        tvEmail = findViewById(R.id.tvEmail);
        tvRole = findViewById(R.id.tvRole);
        tvRollNo = findViewById(R.id.tvRollNo);
        btnSave = findViewById(R.id.btnSave);
        btnChangePhoto = findViewById(R.id.btnChangePhoto);

        btnSave.setOnClickListener(v -> saveProfile());
        btnChangePhoto.setOnClickListener(v -> pickImage());
        ivProfile.setOnClickListener(v -> pickImage());
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void loadProfile() {
        String userId = sessionManager.getUserId();
        tvEmail.setText(sessionManager.getUserEmail());
        tvRole.setText(capitalizeFirst(sessionManager.getUserRole()));
        tvRollNo.setText(sessionManager.getRollNo());

        firebaseManager.getDb()
                .collection(FirebaseManager.COLLECTION_USERS)
                .document(userId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        String name = doc.getString("name");
                        String phone = doc.getString("phone");
                        String dept = doc.getString("department");
                        String imgUrl = doc.getString("profileImageUrl");

                        if (name != null) etName.setText(name);
                        if (phone != null) etPhone.setText(phone);
                        if (dept != null) etDepartment.setText(dept);

                        if (imgUrl != null && !imgUrl.isEmpty()) {
                            Glide.with(this).load(imgUrl).into(ivProfile);
                        }
                    }
                });
    }

    private ActivityResultLauncher<String> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    ivProfile.setImageURI(uri);
                }
            });

    private void pickImage() {
        imagePickerLauncher.launch("image/*");
    }

    private void saveProfile() {
        String name = etName.getText() != null ? etName.getText().toString().trim() : "";
        String phone = etPhone.getText() != null ? etPhone.getText().toString().trim() : "";
        String dept = etDepartment.getText() != null ? etDepartment.getText().toString().trim() : "";
        String userId = sessionManager.getUserId();

        btnSave.setEnabled(false);
        btnSave.setText("Saving...");

        if (selectedImageUri != null) {
            // Upload image first
            StorageReference ref = firebaseManager.getStorage()
                    .getReference("profiles/" + userId + ".jpg");
            ref.putFile(selectedImageUri)
                    .continueWithTask(task -> ref.getDownloadUrl())
                    .addOnSuccessListener(uri -> {
                        updateFirestoreProfile(userId, name, phone, dept, uri.toString());
                    })
                    .addOnFailureListener(e -> {
                        updateFirestoreProfile(userId, name, phone, dept, null);
                    });
        } else {
            updateFirestoreProfile(userId, name, phone, dept, null);
        }
    }

    private void updateFirestoreProfile(String userId, String name, String phone,
                                          String dept, String imgUrl) {
        java.util.Map<String, Object> updates = new java.util.HashMap<>();
        updates.put("name", name);
        updates.put("phone", phone);
        updates.put("department", dept);
        if (imgUrl != null) updates.put("profileImageUrl", imgUrl);

        firebaseManager.getDb()
                .collection(FirebaseManager.COLLECTION_USERS)
                .document(userId)
                .update(updates)
                .addOnSuccessListener(v -> {
                    sessionManager.setDepartment(dept);
                    btnSave.setEnabled(true);
                    btnSave.setText("Save Changes");
                    Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    btnSave.setEnabled(true);
                    btnSave.setText("Save Changes");
                    Toast.makeText(this, "Update failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private String capitalizeFirst(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
