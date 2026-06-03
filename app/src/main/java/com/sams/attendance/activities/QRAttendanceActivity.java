package com.sams.attendance.activities;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.provider.Settings;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanIntentResult;
import com.journeyapps.barcodescanner.ScanOptions;
import com.sams.attendance.R;
import com.sams.attendance.utils.Constants;
import com.sams.attendance.utils.FirebaseManager;
import com.sams.attendance.utils.SessionManager;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import androidx.activity.result.ActivityResultLauncher;

public class QRAttendanceActivity extends AppCompatActivity {

    private ImageView ivQRCode;
    private TextView tvTimer, tvClassInfo, tvScannedCount, tvSessionId;
    private MaterialButton btnGenerate, btnScan, btnRefresh;
    private View layoutTeacher, layoutStudent;

    private String classId;
    private String currentSessionId;
    private long sessionExpiry;
    private CountDownTimer countDownTimer;
    private int scannedCount = 0;

    private FirebaseManager firebaseManager;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_attendance);

        classId = getIntent().getStringExtra(Constants.KEY_CLASS_ID);
        firebaseManager = FirebaseManager.getInstance();
        sessionManager = SessionManager.getInstance(this);

        initViews();

        // Show appropriate UI based on role
        if (sessionManager.isTeacher() || sessionManager.isAdmin()) {
            layoutTeacher.setVisibility(View.VISIBLE);
            layoutStudent.setVisibility(View.GONE);
            generateQRCode();
        } else {
            layoutTeacher.setVisibility(View.GONE);
            layoutStudent.setVisibility(View.VISIBLE);
        }
    }

    private void initViews() {
        ivQRCode = findViewById(R.id.ivQRCode);
        tvTimer = findViewById(R.id.tvTimer);
        tvClassInfo = findViewById(R.id.tvClassInfo);
        tvScannedCount = findViewById(R.id.tvScannedCount);
        tvSessionId = findViewById(R.id.tvSessionId);
        btnGenerate = findViewById(R.id.btnGenerate);
        btnScan = findViewById(R.id.btnScan);
        btnRefresh = findViewById(R.id.btnRefresh);
        layoutTeacher = findViewById(R.id.layoutTeacher);
        layoutStudent = findViewById(R.id.layoutStudent);

        btnGenerate.setOnClickListener(v -> generateQRCode());
        btnRefresh.setOnClickListener(v -> generateQRCode());
        btnScan.setOnClickListener(v -> startQRScan());
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void generateQRCode() {
        if (countDownTimer != null) countDownTimer.cancel();

        currentSessionId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        sessionExpiry = System.currentTimeMillis() + Constants.QR_EXPIRY_MS;
        String today = new SimpleDateFormat(Constants.DATE_FORMAT, Locale.getDefault()).format(new Date());

        // Store QR session in Firestore
        Map<String, Object> session = new HashMap<>();
        session.put("sessionId", currentSessionId);
        session.put("classId", classId);
        session.put("date", today);
        session.put("teacherId", sessionManager.getUserId());
        session.put("expiry", sessionExpiry);
        session.put("active", true);

        firebaseManager.getDb()
                .collection(FirebaseManager.COLLECTION_QR_SESSIONS)
                .document(currentSessionId)
                .set(session);

        // Generate QR bitmap
        JSONObject qrData = new JSONObject();
        try {
            qrData.put("sessionId", currentSessionId);
            qrData.put("classId", classId);
            qrData.put("expiry", sessionExpiry);
        } catch (Exception ignored) {}

        Bitmap qrBitmap = generateQRBitmap(qrData.toString(), 600);
        if (qrBitmap != null) {
            ivQRCode.setImageBitmap(qrBitmap);
            tvSessionId.setText("Session: " + currentSessionId);
        }

        // Start countdown timer
        startCountdown();
    }

    private Bitmap generateQRBitmap(String content, int size) {
        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(content, BarcodeFormat.QR_CODE, size, size);
            int w = matrix.getWidth();
            int h = matrix.getHeight();
            int[] pixels = new int[w * h];
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    pixels[y * w + x] = matrix.get(x, y) ? 0xFF1A1A2E : 0xFFFFFFFF;
                }
            }
            Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            bmp.setPixels(pixels, 0, w, 0, 0, w, h);
            return bmp;
        } catch (WriterException e) {
            return null;
        }
    }

    private void startCountdown() {
        countDownTimer = new CountDownTimer(Constants.QR_EXPIRY_MS, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long seconds = millisUntilFinished / 1000;
                long mins = seconds / 60;
                long secs = seconds % 60;
                tvTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", mins, secs));
                if (seconds < 60) {
                    tvTimer.setTextColor(getColor(R.color.status_poor));
                }
            }

            @Override
            public void onFinish() {
                tvTimer.setText("EXPIRED");
                ivQRCode.setImageResource(R.drawable.ic_qr_expired);
                // Deactivate session
                if (currentSessionId != null) {
                    firebaseManager.getDb()
                            .collection(FirebaseManager.COLLECTION_QR_SESSIONS)
                            .document(currentSessionId)
                            .update("active", false);
                }
            }
        };
        countDownTimer.start();
    }

    // For Student: Scan QR
    private final ActivityResultLauncher<ScanOptions> qrLauncher =
            registerForActivityResult(new ScanContract(), this::handleQRResult);

    private void startQRScan() {
        ScanOptions options = new ScanOptions();
        options.setDesiredBarcodeFormats(ScanOptions.QR_CODE);
        options.setPrompt("Scan attendance QR code");
        options.setCameraId(0);
        options.setBeepEnabled(true);
        options.setBarcodeImageEnabled(false);
        qrLauncher.launch(options);
    }

    private void handleQRResult(ScanIntentResult result) {
        if (result.getContents() == null) return;

        try {
            JSONObject data = new JSONObject(result.getContents());
            String sessionId = data.getString("sessionId");
            long expiry = data.getLong("expiry");
            String scannedClassId = data.getString("classId");

            // Verify not expired
            if (System.currentTimeMillis() > expiry) {
                Toast.makeText(this, "QR Code has expired!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Mark attendance
            String studentId = sessionManager.getUserId();
            String today = new SimpleDateFormat(Constants.DATE_FORMAT, Locale.getDefault()).format(new Date());
            String deviceId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
            String recordId = scannedClassId + "_" + studentId + "_" + today;

            // Check for duplicate device (anti-proxy)
            firebaseManager.getDb()
                    .collection(FirebaseManager.COLLECTION_ATTENDANCE)
                    .whereEqualTo("classId", scannedClassId)
                    .whereEqualTo("date", today)
                    .whereEqualTo("deviceId", deviceId)
                    .get()
                    .addOnSuccessListener(docs -> {
                        if (!docs.isEmpty() && !docs.getDocuments().get(0).getId().equals(recordId)) {
                            Toast.makeText(this, "⚠️ Proxy attendance detected!", Toast.LENGTH_LONG).show();
                            return;
                        }

                        Map<String, Object> record = new HashMap<>();
                        record.put("recordId", recordId);
                        record.put("classId", scannedClassId);
                        record.put("studentId", studentId);
                        record.put("studentName", sessionManager.getUserName());
                        record.put("date", today);
                        record.put("status", "present");
                        record.put("markedBy", "QR_SYSTEM");
                        record.put("deviceId", deviceId);
                        record.put("qrSessionId", sessionId);
                        record.put("timestamp", System.currentTimeMillis());

                        firebaseManager.getDb()
                                .collection(FirebaseManager.COLLECTION_ATTENDANCE)
                                .document(recordId)
                                .set(record)
                                .addOnSuccessListener(v -> {
                                    Toast.makeText(this, "✅ Attendance marked!", Toast.LENGTH_SHORT).show();
                                    finish();
                                });
                    });
        } catch (Exception e) {
            Toast.makeText(this, "Invalid QR code", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) countDownTimer.cancel();
    }
}
