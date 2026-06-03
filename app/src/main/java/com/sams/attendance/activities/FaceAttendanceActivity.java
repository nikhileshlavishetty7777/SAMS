package com.sams.attendance.activities;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Size;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.tasks.Task;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.face.Face;
import com.google.mlkit.vision.face.FaceDetection;
import com.google.mlkit.vision.face.FaceDetector;
import com.google.mlkit.vision.face.FaceDetectorOptions;
import com.sams.attendance.R;
import com.sams.attendance.utils.Constants;
import com.sams.attendance.utils.FirebaseManager;
import com.sams.attendance.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FaceAttendanceActivity extends AppCompatActivity {

    private PreviewView previewView;
    private TextView tvStatus, tvFaceCount, tvInstruction;
    private View overlaySuccess;

    private String classId;
    private ExecutorService cameraExecutor;
    private FaceDetector faceDetector;
    private boolean attendanceMarked = false;

    private FirebaseManager firebaseManager;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_face_attendance);

        classId = getIntent().getStringExtra(Constants.KEY_CLASS_ID);
        firebaseManager = FirebaseManager.getInstance();
        sessionManager = SessionManager.getInstance(this);

        initViews();
        setupFaceDetector();

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA}, Constants.REQUEST_CAMERA);
        }
    }

    private void initViews() {
        previewView = findViewById(R.id.previewView);
        tvStatus = findViewById(R.id.tvStatus);
        tvFaceCount = findViewById(R.id.tvFaceCount);
        tvInstruction = findViewById(R.id.tvInstruction);
        overlaySuccess = findViewById(R.id.overlaySuccess);
        cameraExecutor = Executors.newSingleThreadExecutor();

        tvInstruction.setText("Position your face within the frame");
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void setupFaceDetector() {
        FaceDetectorOptions options = new FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
                .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
                .setMinFaceSize(0.15f)
                .enableTracking()
                .build();
        faceDetector = FaceDetection.getClient(options);
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();

                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());

                ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                        .setTargetResolution(new Size(640, 480))
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build();

                imageAnalysis.setAnalyzer(cameraExecutor, this::analyzeImage);

                CameraSelector cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA;

                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageAnalysis);

            } catch (ExecutionException | InterruptedException e) {
                Toast.makeText(this, "Camera error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    @androidx.camera.core.ExperimentalGetImage
    private void analyzeImage(ImageProxy imageProxy) {
        if (attendanceMarked || imageProxy.getImage() == null) {
            imageProxy.close();
            return;
        }

        InputImage image = InputImage.fromMediaImage(
                imageProxy.getImage(),
                imageProxy.getImageInfo().getRotationDegrees()
        );

        faceDetector.process(image)
                .addOnSuccessListener(faces -> {
                    updateFaceUI(faces);
                    if (faces.size() == 1) {
                        Face face = faces.get(0);
                        // Check if face is clear enough (eyes open probability)
                        Float leftEyeProb = face.getLeftEyeOpenProbability();
                        Float rightEyeProb = face.getRightEyeOpenProbability();
                        if (leftEyeProb != null && rightEyeProb != null
                                && leftEyeProb > 0.5f && rightEyeProb > 0.5f) {
                            // Face is good, mark attendance
                            markFaceAttendance();
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    runOnUiThread(() -> tvStatus.setText("Detection failed"));
                })
                .addOnCompleteListener(task -> imageProxy.close());
    }

    private void updateFaceUI(List<Face> faces) {
        runOnUiThread(() -> {
            tvFaceCount.setText("Faces detected: " + faces.size());
            if (faces.isEmpty()) {
                tvStatus.setText("No face detected");
                tvStatus.setTextColor(getColor(R.color.status_poor));
            } else if (faces.size() == 1) {
                tvStatus.setText("Face detected ✓");
                tvStatus.setTextColor(getColor(R.color.status_excellent));
                tvInstruction.setText("Hold still...");
            } else {
                tvStatus.setText("Multiple faces detected");
                tvStatus.setTextColor(getColor(R.color.status_average));
                tvInstruction.setText("Only one student at a time");
            }
        });
    }

    private synchronized void markFaceAttendance() {
        if (attendanceMarked) return;
        attendanceMarked = true;

        String studentId = sessionManager.getUserId();
        String today = new SimpleDateFormat(Constants.DATE_FORMAT, Locale.getDefault()).format(new Date());
        String deviceId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        String recordId = classId + "_" + studentId + "_" + today;

        Map<String, Object> record = new HashMap<>();
        record.put("recordId", recordId);
        record.put("classId", classId);
        record.put("studentId", studentId);
        record.put("studentName", sessionManager.getUserName());
        record.put("date", today);
        record.put("status", "present");
        record.put("markedBy", "FACE_SYSTEM");
        record.put("deviceId", deviceId);
        record.put("timestamp", System.currentTimeMillis());

        firebaseManager.getDb()
                .collection(FirebaseManager.COLLECTION_ATTENDANCE)
                .document(recordId)
                .set(record)
                .addOnSuccessListener(v -> {
                    runOnUiThread(() -> {
                        overlaySuccess.setVisibility(View.VISIBLE);
                        tvStatus.setText("✅ Attendance Marked!");
                        com.sams.attendance.utils.AnimationUtils.scaleIn(overlaySuccess, 400);
                        // Auto-close after 2s
                        previewView.postDelayed(() -> finish(), 2000);
                    });
                });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                            @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == Constants.REQUEST_CAMERA &&
                grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            Toast.makeText(this, "Camera permission required", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cameraExecutor.shutdown();
    }
}
