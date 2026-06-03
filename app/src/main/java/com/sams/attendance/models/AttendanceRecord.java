package com.sams.attendance.models;

public class AttendanceRecord {
    private String recordId;
    private String classId;
    private String className;
    private String studentId;
    private String studentName;
    private String date; // Format: "yyyy-MM-dd"
    private String status; // "present", "absent", "late"
    private String markedBy; // teacherId
    private long timestamp;
    private String deviceId; // For anti-proxy detection
    private double latitude;
    private double longitude;
    private String qrSessionId; // For QR attendance

    public AttendanceRecord() {} // Required for Firestore

    public AttendanceRecord(String classId, String studentId, String date, String status) {
        this.classId = classId;
        this.studentId = studentId;
        this.date = date;
        this.status = status;
        this.timestamp = System.currentTimeMillis();
    }

    public String getRecordId() { return recordId; }
    public void setRecordId(String recordId) { this.recordId = recordId; }

    public String getClassId() { return classId; }
    public void setClassId(String classId) { this.classId = classId; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMarkedBy() { return markedBy; }
    public void setMarkedBy(String markedBy) { this.markedBy = markedBy; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getQrSessionId() { return qrSessionId; }
    public void setQrSessionId(String qrSessionId) { this.qrSessionId = qrSessionId; }

    public boolean isPresent() { return "present".equals(status); }
    public boolean isAbsent() { return "absent".equals(status); }
    public boolean isLate() { return "late".equals(status); }
}
