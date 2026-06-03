package com.sams.attendance.models;

import java.util.List;

public class ClassModel {
    private String classId;
    private String className;
    private String subject;
    private String teacherId;
    private String teacherName;
    private String semester;
    private String department;
    private List<String> studentIds;
    private long createdAt;
    private String schedule; // e.g., "Mon, Wed, Fri - 10:00 AM"
    private String room;

    public ClassModel() {} // Required for Firestore

    public ClassModel(String classId, String className, String subject, String teacherId) {
        this.classId = classId;
        this.className = className;
        this.subject = subject;
        this.teacherId = teacherId;
        this.createdAt = System.currentTimeMillis();
    }

    public String getClassId() { return classId; }
    public void setClassId(String classId) { this.classId = classId; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getTeacherId() { return teacherId; }
    public void setTeacherId(String teacherId) { this.teacherId = teacherId; }

    public String getTeacherName() { return teacherName; }
    public void setTeacherName(String teacherName) { this.teacherName = teacherName; }

    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public List<String> getStudentIds() { return studentIds; }
    public void setStudentIds(List<String> studentIds) { this.studentIds = studentIds; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public String getSchedule() { return schedule; }
    public void setSchedule(String schedule) { this.schedule = schedule; }

    public String getRoom() { return room; }
    public void setRoom(String room) { this.room = room; }
}
