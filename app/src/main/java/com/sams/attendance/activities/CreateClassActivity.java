package com.sams.attendance.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.sams.attendance.R;
import com.sams.attendance.models.ClassModel;
import com.sams.attendance.utils.FirebaseManager;
import com.sams.attendance.utils.SessionManager;

import java.util.ArrayList;
import java.util.UUID;

public class CreateClassActivity extends AppCompatActivity {

    private TextInputEditText etClassName, etSubject, etRoom, etSchedule;
    private AutoCompleteTextView ddSemester, ddDepartment;
    private MaterialButton btnCreate;
    private View progressOverlay;

    private FirebaseManager firebaseManager;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_class);

        firebaseManager = FirebaseManager.getInstance();
        sessionManager = SessionManager.getInstance(this);

        initViews();
    }

    private void initViews() {
        etClassName = findViewById(R.id.etClassName);
        etSubject = findViewById(R.id.etSubject);
        etRoom = findViewById(R.id.etRoom);
        etSchedule = findViewById(R.id.etSchedule);
        ddSemester = findViewById(R.id.ddSemester);
        ddDepartment = findViewById(R.id.ddDepartment);
        btnCreate = findViewById(R.id.btnCreate);
        progressOverlay = findViewById(R.id.progressOverlay);

        String[] semesters = {"Semester 1","Semester 2","Semester 3","Semester 4",
                "Semester 5","Semester 6","Semester 7","Semester 8"};
        String[] departments = {"Computer Science","Information Technology","Electronics",
                "Mechanical","Civil","Chemical","Mathematics","Physics"};

        ddSemester.setAdapter(new ArrayAdapter<>(this, R.layout.dropdown_item, semesters));
        ddDepartment.setAdapter(new ArrayAdapter<>(this, R.layout.dropdown_item, departments));

        btnCreate.setOnClickListener(v -> createClass());
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void createClass() {
        String name = getText(etClassName);
        String subject = getText(etSubject);
        String room = getText(etRoom);
        String schedule = getText(etSchedule);
        String semester = ddSemester.getText().toString().trim();
        String department = ddDepartment.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(subject)) {
            Toast.makeText(this, "Class name and subject are required", Toast.LENGTH_SHORT).show();
            return;
        }

        progressOverlay.setVisibility(View.VISIBLE);
        btnCreate.setEnabled(false);

        String classId = UUID.randomUUID().toString();
        ClassModel classModel = new ClassModel(classId, name, subject, sessionManager.getUserId());
        classModel.setRoom(room);
        classModel.setSchedule(schedule);
        classModel.setSemester(semester);
        classModel.setDepartment(department);
        classModel.setTeacherName(sessionManager.getUserName());
        classModel.setStudentIds(new ArrayList<>());

        firebaseManager.getDb()
                .collection(FirebaseManager.COLLECTION_USERS)
                .whereEqualTo("role", "student")
                .get()
                .addOnSuccessListener(studentDocs -> {

                    ArrayList<String> studentIds = new ArrayList<>();

                    for (com.google.firebase.firestore.QueryDocumentSnapshot doc : studentDocs) {
                        studentIds.add(doc.getId());
                    }

                    classModel.setStudentIds(studentIds);

                    firebaseManager.getDb()
                            .collection(FirebaseManager.COLLECTION_CLASSES)
                            .document(classId)
                            .set(classModel)
                            .addOnSuccessListener(v -> {
                                progressOverlay.setVisibility(View.GONE);
                                Toast.makeText(this,
                                        "Class created successfully!",
                                        Toast.LENGTH_SHORT).show();
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                progressOverlay.setVisibility(View.GONE);
                                btnCreate.setEnabled(true);
                                Toast.makeText(this,
                                        "Error: " + e.getMessage(),
                                        Toast.LENGTH_SHORT).show();
                            });

                })
                .addOnFailureListener(e -> {
                    progressOverlay.setVisibility(View.GONE);
                    btnCreate.setEnabled(true);
                    Toast.makeText(this,
                            "Error loading students: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }

    private String getText(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}
