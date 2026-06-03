package com.sams.attendance.utils;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.sams.attendance.models.AttendanceRecord;
import com.sams.attendance.models.ClassModel;
import com.sams.attendance.models.User;

import java.util.List;
import java.util.Map;

/**
 * Repository pattern for all Firestore data access.
 * Centralises queries so Activities stay lean.
 */
public class AttendanceRepository {

    private static AttendanceRepository instance;
    private final FirebaseManager fm = FirebaseManager.getInstance();

    public static synchronized AttendanceRepository getInstance() {
        if (instance == null) instance = new AttendanceRepository();
        return instance;
    }

    // ── Users ────────────────────────────────────────────────────────────────

    public Task<DocumentSnapshot> getUser(String userId) {
        return fm.getDb().collection(FirebaseManager.COLLECTION_USERS)
                .document(userId).get();
    }

    public Task<QuerySnapshot> getUsersByRole(String role) {
        return fm.getDb().collection(FirebaseManager.COLLECTION_USERS)
                .whereEqualTo("role", role).get();
    }

    public Task<Void> saveUser(User user) {
        return fm.getDb().collection(FirebaseManager.COLLECTION_USERS)
                .document(user.getUserId()).set(user);
    }

    public Task<Void> updateUser(String userId, Map<String, Object> fields) {
        return fm.getDb().collection(FirebaseManager.COLLECTION_USERS)
                .document(userId).update(fields);
    }

    public Task<Void> deleteUser(String userId) {
        return fm.getDb().collection(FirebaseManager.COLLECTION_USERS)
                .document(userId).delete();
    }

    // ── Classes ──────────────────────────────────────────────────────────────

    public Task<QuerySnapshot> getClassesByTeacher(String teacherId) {
        return fm.getDb().collection(FirebaseManager.COLLECTION_CLASSES)
                .whereEqualTo("teacherId", teacherId).get();
    }

    public Task<QuerySnapshot> getAllClasses() {
        return fm.getDb().collection(FirebaseManager.COLLECTION_CLASSES).get();
    }

    public Task<DocumentSnapshot> getClass(String classId) {
        return fm.getDb().collection(FirebaseManager.COLLECTION_CLASSES)
                .document(classId).get();
    }

    public Task<Void> saveClass(ClassModel classModel) {
        return fm.getDb().collection(FirebaseManager.COLLECTION_CLASSES)
                .document(classModel.getClassId()).set(classModel);
    }

    public Task<Void> addStudentToClass(String classId, List<String> studentIds) {
        return fm.getDb().collection(FirebaseManager.COLLECTION_CLASSES)
                .document(classId).update("studentIds", studentIds);
    }

    // ── Attendance ───────────────────────────────────────────────────────────

    public Task<Void> saveAttendance(AttendanceRecord record) {
        String docId = record.getClassId() + "_" + record.getStudentId() + "_" + record.getDate();
        return fm.getDb().collection(FirebaseManager.COLLECTION_ATTENDANCE)
                .document(docId).set(record);
    }

    public Query getAttendanceByStudent(String studentId) {
        return fm.getDb().collection(FirebaseManager.COLLECTION_ATTENDANCE)
                .whereEqualTo("studentId", studentId)
                .orderBy("date", Query.Direction.DESCENDING);
    }

    public Query getAttendanceByClass(String classId) {
        return fm.getDb().collection(FirebaseManager.COLLECTION_ATTENDANCE)
                .whereEqualTo("classId", classId)
                .orderBy("date", Query.Direction.DESCENDING);
    }

    public Query getAttendanceByClassAndDate(String classId, String date) {
        return fm.getDb().collection(FirebaseManager.COLLECTION_ATTENDANCE)
                .whereEqualTo("classId", classId)
                .whereEqualTo("date", date);
    }

    public Query getAttendanceByStudentAndClass(String studentId, String classId) {
        return fm.getDb().collection(FirebaseManager.COLLECTION_ATTENDANCE)
                .whereEqualTo("studentId", studentId)
                .whereEqualTo("classId", classId)
                .orderBy("date", Query.Direction.DESCENDING);
    }

    public Task<Void> updateAttendanceStatus(String recordId, String newStatus) {
        return fm.getDb().collection(FirebaseManager.COLLECTION_ATTENDANCE)
                .document(recordId).update("status", newStatus);
    }

    // ── Device check (anti-proxy) ─────────────────────────────────────────────

    public Task<QuerySnapshot> checkDeviceAttendance(String classId, String date, String deviceId) {
        return fm.getDb().collection(FirebaseManager.COLLECTION_ATTENDANCE)
                .whereEqualTo("classId", classId)
                .whereEqualTo("date", date)
                .whereEqualTo("deviceId", deviceId)
                .get();
    }
}
