package com.sams.attendance.models;

public class AttendanceSummary {
    private String studentId;
    private String studentName;
    private String classId;
    private String className;
    private int totalClasses;
    private int presentCount;
    private int absentCount;
    private int lateCount;
    private double percentage;

    public AttendanceSummary() {}

    public AttendanceSummary(String studentId, String classId) {
        this.studentId = studentId;
        this.classId = classId;
    }

    public void calculate() {
        if (totalClasses > 0) {
            percentage = ((double) presentCount / totalClasses) * 100.0;
        } else {
            percentage = 0;
        }
    }

    public boolean isLowAttendance() {
        return percentage < 75.0;
    }

    public String getAttendanceStatus() {
        if (percentage >= 90) return "Excellent";
        else if (percentage >= 75) return "Good";
        else if (percentage >= 60) return "Average";
        else return "Poor";
    }

    public int getAttendanceColor() {
        if (percentage >= 90) return 0xFF4CAF50;
        else if (percentage >= 75) return 0xFFFF9800;
        else return 0xFFF44336;
    }

    // Getters & Setters
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getClassId() { return classId; }
    public void setClassId(String classId) { this.classId = classId; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public int getTotalClasses() { return totalClasses; }
    public void setTotalClasses(int totalClasses) { this.totalClasses = totalClasses; }

    public int getPresentCount() { return presentCount; }
    public void setPresentCount(int presentCount) { this.presentCount = presentCount; }

    public int getAbsentCount() { return absentCount; }
    public void setAbsentCount(int absentCount) { this.absentCount = absentCount; }

    public int getLateCount() { return lateCount; }
    public void setLateCount(int lateCount) { this.lateCount = lateCount; }

    public double getPercentage() { return percentage; }
    public void setPercentage(double percentage) { this.percentage = percentage; }
}
